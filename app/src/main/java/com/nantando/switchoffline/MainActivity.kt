package com.nantando.switchoffline

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.nantando.switchoffline.device.DeviceCapabilities
import com.nantando.switchoffline.emulator.EmulatorCore
import com.nantando.switchoffline.emulator.GraphicsProfile
import com.nantando.switchoffline.emulator.JniEmulatorCore
import com.nantando.switchoffline.library.GameFileAssessment
import com.nantando.switchoffline.library.GameFileClassifier
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                NantandoApp()
            }
        }
    }
}

private data class GameBookmark(
    val uri: Uri,
    val name: String,
    val mimeType: String?,
    val favorite: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
    val lastAccessedAt: Long? = null,
    val coverUri: Uri? = null,
)

private enum class Screen(val label: String) {
    Library("Library"),
    Settings("Settings"),
    Controllers("Controllers"),
    CoreStatus("Core"),
}

@Composable
private fun NantandoApp() {
    val context = LocalContext.current
    val core = remember { JniEmulatorCore() }
    val capabilities = remember { DeviceCapabilities.detect(context) }
    var screen by remember { mutableStateOf(Screen.Library) }
    var searchText by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var pendingCoverUri by remember { mutableStateOf<Uri?>(null) }
    val initialLibrary = remember {
        try {
            readBookmarks(context) to null
        } catch (error: JSONException) {
            emptyList<GameBookmark>() to
                "Saved library metadata could not be read: ${error.message}"
        } catch (error: IllegalStateException) {
            emptyList<GameBookmark>() to error.message
        }
    }
    var errorMessage by remember { mutableStateOf(initialLibrary.second) }
    val bookmarks = remember {
        mutableStateListOf<GameBookmark>().apply { addAll(initialLibrary.first) }
    }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
                if (bookmarks.none { it.uri == uri }) {
                    val bookmark = GameBookmark(
                        uri = uri,
                        name = documentName(context, uri),
                        mimeType = context.contentResolver.getType(uri),
                    )
                    bookmarks.add(bookmark)
                    try {
                        persistBookmarks(context, bookmarks)
                    } catch (error: IllegalStateException) {
                        bookmarks.remove(bookmark)
                        throw error
                    }
                }
                errorMessage = null
            } catch (error: SecurityException) {
                errorMessage = "Nantando could not retain access to that document. Please select it again."
            } catch (error: IllegalStateException) {
                errorMessage = error.message
            }
        }
    }
    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        val targetUri = pendingCoverUri
        if (uri != null && targetUri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
                val index = bookmarks.indexOfFirst { it.uri == targetUri }
                if (index >= 0) {
                    val previous = bookmarks[index]
                    bookmarks[index] = bookmarks[index].copy(coverUri = uri)
                    try {
                        persistBookmarks(context, bookmarks)
                    } catch (error: IllegalStateException) {
                        bookmarks[index] = previous
                        throw error
                    }
                    errorMessage = previous.coverUri?.let { oldCover ->
                        releaseIfUnused(context, oldCover, bookmarks)
                    }
                }
            } catch (error: SecurityException) {
                errorMessage = "Nantando could not retain access to that cover image."
            } catch (error: IllegalStateException) {
                errorMessage = error.message
            }
        }
        pendingCoverUri = null
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = screen == destination,
                        onClick = { screen = destination },
                        icon = {},
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = "NANTANDO",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text("Offline game library", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                ),
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Emulator core unavailable", fontWeight = FontWeight.SemiBold)
                    Text(
                        "This build cannot validate or launch games. A filename extension is " +
                            "not proof that a file is valid or playable.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            errorMessage?.let { message ->
                Spacer(Modifier.height(8.dp))
                Text(message, color = MaterialTheme.colorScheme.error)
            }
            Spacer(Modifier.height(16.dp))

            when (screen) {
                Screen.Library -> LibraryScreen(
                    bookmarks = bookmarks,
                    searchText = searchText,
                    onSearchTextChange = { searchText = it },
                    favoritesOnly = favoritesOnly,
                    onFavoritesOnlyChange = { favoritesOnly = it },
                    onAddFile = { documentPicker.launch(arrayOf("*/*")) },
                    onChooseCover = { uri ->
                        pendingCoverUri = uri
                        coverPicker.launch(arrayOf("image/*"))
                    },
                    onToggleFavorite = { uri ->
                        try {
                            updateBookmark(context, bookmarks, uri) {
                                it.copy(favorite = !it.favorite)
                            }
                            errorMessage = null
                        } catch (error: IllegalStateException) {
                            errorMessage = error.message
                        }
                    },
                    onRemove = { uri ->
                        val index = bookmarks.indexOfFirst { it.uri == uri }
                        if (index >= 0) {
                            val removed = bookmarks.removeAt(index)
                            try {
                                persistBookmarks(context, bookmarks)
                                errorMessage = listOfNotNull(removed.uri, removed.coverUri)
                                    .distinct()
                                    .firstNotNullOfOrNull { releaseIfUnused(context, it, bookmarks) }
                            } catch (error: IllegalStateException) {
                                if (bookmarks.none { it.uri == removed.uri }) {
                                    bookmarks.add(index.coerceAtMost(bookmarks.size), removed)
                                }
                                errorMessage = error.message
                            }
                        }
                    },
                    onInspect = { uri ->
                        try {
                            updateBookmark(context, bookmarks, uri) {
                                it.copy(lastAccessedAt = System.currentTimeMillis())
                            }
                            errorMessage = null
                        } catch (error: IllegalStateException) {
                            errorMessage = error.message
                        }
                    },
                )

                Screen.Settings -> SettingsScreen(capabilities)
                Screen.Controllers -> ControllersScreen(capabilities)
                Screen.CoreStatus -> CoreStatusScreen(core, capabilities)
            }
        }
    }
}

@Composable
private fun ColumnScope.LibraryScreen(
    bookmarks: List<GameBookmark>,
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    favoritesOnly: Boolean,
    onFavoritesOnlyChange: (Boolean) -> Unit,
    onAddFile: () -> Unit,
    onChooseCover: (Uri) -> Unit,
    onToggleFavorite: (Uri) -> Unit,
    onRemove: (Uri) -> Unit,
    onInspect: (Uri) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Your library", style = MaterialTheme.typography.titleLarge)
        Button(onClick = onAddFile) { Text("Add file") }
    }
    Spacer(Modifier.height(8.dp))
    TextField(
        value = searchText,
        onValueChange = onSearchTextChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text("Search library") },
    )
    Spacer(Modifier.height(8.dp))
    FilterChip(
        selected = favoritesOnly,
        onClick = { onFavoritesOnlyChange(!favoritesOnly) },
        label = { Text("Favorites only") },
    )

    val filteredBookmarks = bookmarks
        .filter { it.name.contains(searchText, ignoreCase = true) }
        .filter { !favoritesOnly || it.favorite }
        .sortedWith(compareByDescending<GameBookmark> { it.favorite }.thenBy { it.name.lowercase() })
    val recentlyAccessed = filteredBookmarks
        .filter { it.lastAccessedAt != null }
        .sortedByDescending { it.lastAccessedAt }
        .take(3)

    if (filteredBookmarks.isEmpty()) {
        Spacer(Modifier.height(12.dp))
        Text(
            if (bookmarks.isEmpty()) {
                "No files added. Select local documents to create library bookmarks."
            } else {
                "No library entries match this search."
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    } else {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (recentlyAccessed.isNotEmpty()) {
                item {
                    Text("Recently accessed", style = MaterialTheme.typography.titleMedium)
                }
                items(recentlyAccessed, key = { "recent:${it.uri}" }) { bookmark ->
                    Text(
                        bookmark.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onInspect(bookmark.uri) }
                            .padding(vertical = 4.dp),
                        maxLines = 1,
                    )
                }
                item { Spacer(Modifier.height(4.dp)) }
            }

            items(filteredBookmarks, key = { it.uri.toString() }) { bookmark ->
                val assessment = GameFileClassifier.assess(bookmark.name)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onInspect(bookmark.uri) }
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CoverArtwork(bookmark.coverUri, bookmark.name)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 12.dp),
                            ) {
                                Text(
                                    bookmark.name,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                )
                                Text(
                                    if (assessment == GameFileAssessment.CANDIDATE_EXTENSION_UNVERIFIED) {
                                        "Candidate extension; content not validated"
                                    } else {
                                        "Unsupported or unrecognized file extension"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            TextButton(onClick = { onToggleFavorite(bookmark.uri) }) {
                                Text(if (bookmark.favorite) "Unfavorite" else "Favorite")
                            }
                            TextButton(onClick = { onChooseCover(bookmark.uri) }) {
                                Text(if (bookmark.coverUri == null) "Add cover" else "Change cover")
                            }
                            TextButton(onClick = { onRemove(bookmark.uri) }) {
                                Text("Remove")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoverArtwork(coverUri: Uri?, name: String) {
    Card(
        modifier = Modifier.size(width = 58.dp, height = 76.dp),
        shape = RoundedCornerShape(8.dp),
    ) {
        if (coverUri != null) {
            AsyncImage(
                model = coverUri,
                contentDescription = "Cover art for $name",
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("N", style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
}

@Composable
private fun SettingsScreen(capabilities: DeviceCapabilities) {
    Column {
        Text("Settings", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Text(
            "Graphics profiles are defined for future core integration, but none can be " +
                "applied until an emulator renderer is present.",
        )
        GraphicsProfile.entries.forEach { profile ->
            Text("${profile.name.lowercase().replaceFirstChar(Char::uppercase)} — unavailable")
        }
        Spacer(Modifier.height(12.dp))
        Text("Detected OpenGL ES: ${capabilities.openGlEsVersion}")
        Text(
            "Vulkan feature: " + (capabilities.vulkanVersion?.let { "0x${it.toString(16)}" }
                ?: "not reported by Android"),
        )
        Text("ARM64 runtime: ${if (capabilities.supportsArm64) "available" else "not available"}")
        Text(
            "Memory: ${formatBytes(capabilities.availableMemoryBytes)} available of " +
                formatBytes(capabilities.totalMemoryBytes),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Device API detection does not prove that a future emulator core or driver " +
                "supports these graphics features.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun ControllersScreen(capabilities: DeviceCapabilities) {
    Column {
        Text("Controllers", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Text("Detected Android gamepads")
        if (capabilities.gameControllers.isEmpty()) {
            Text("No Bluetooth or USB gamepad is currently detected.")
        } else {
            capabilities.gameControllers.forEach { name -> Text(name) }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Nantando does not yet forward touch or gamepad input to an emulator core. " +
                "Controller mapping is unavailable until a compatible backend is integrated.",
        )
    }
}

@Composable
private fun CoreStatusScreen(core: EmulatorCore, capabilities: DeviceCapabilities) {
    Column {
        Text("Core status", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(12.dp))
        Text("State: ${core.state.name.lowercase()}")
        Text(core.compatibility().message.removePrefix("unavailable:"))
        Spacer(Modifier.height(12.dp))
        Text("Supported ABIs: ${capabilities.supportedAbis.joinToString().ifBlank { "Unknown" }}")
        Text(
            "Vulkan hardware level: " +
                (capabilities.vulkanLevel?.let { "0x${it.toString(16)}" } ?: "not reported"),
        )
        Text("OpenGL ES: ${capabilities.openGlEsVersion}")
        Spacer(Modifier.height(12.dp))
        Text("Imported documents are bookmarks only; no file is treated as playable.")
    }
}

private fun updateBookmark(
    context: Context,
    bookmarks: MutableList<GameBookmark>,
    uri: Uri,
    transform: (GameBookmark) -> GameBookmark,
) {
    val index = bookmarks.indexOfFirst { it.uri == uri }
    if (index >= 0) {
        val previous = bookmarks[index]
        bookmarks[index] = transform(previous)
        try {
            persistBookmarks(context, bookmarks)
        } catch (error: IllegalStateException) {
            bookmarks[index] = previous
            throw error
        }
    }
}

private fun releaseIfUnused(
    context: Context,
    uri: Uri,
    bookmarks: List<GameBookmark>,
): String? {
    val stillReferenced = bookmarks.any { it.uri == uri || it.coverUri == uri }
    if (!stillReferenced) {
        try {
            context.contentResolver.releasePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        } catch (_: SecurityException) {
            return "Bookmark removed, but a document access grant could not be released."
        }
    }
    return null
}

private fun readBookmarks(context: Context): List<GameBookmark> {
    val stored = context.getSharedPreferences("library", Context.MODE_PRIVATE)
        .getString("bookmarks", "[]") ?: "[]"
    val json = JSONArray(stored)
    return List(json.length()) { index ->
        val item = json.getJSONObject(index)
        GameBookmark(
            uri = Uri.parse(item.getString("uri")),
            name = item.getString("name"),
            mimeType = item.optString("mimeType").takeIf { it.isNotBlank() },
            favorite = item.optBoolean("favorite", false),
            addedAt = item.optLong("addedAt", 0L),
            lastAccessedAt = item.optLong("lastAccessedAt", 0L).takeIf { it > 0L },
            coverUri = item.optString("coverUri")
                .takeIf { it.isNotBlank() }
                ?.let { Uri.parse(it) },
        )
    }
}

private fun persistBookmarks(context: Context, bookmarks: List<GameBookmark>) {
    val json = JSONArray()
    bookmarks.forEach { bookmark ->
        json.put(
            JSONObject()
                .put("uri", bookmark.uri.toString())
                .put("name", bookmark.name)
                .put("mimeType", bookmark.mimeType)
                .put("favorite", bookmark.favorite)
                .put("addedAt", bookmark.addedAt)
                .put("lastAccessedAt", bookmark.lastAccessedAt)
                .put("coverUri", bookmark.coverUri?.toString()),
        )
    }
    val saved = context.getSharedPreferences("library", Context.MODE_PRIVATE)
        .edit()
        .putString("bookmarks", json.toString())
        .commit()
    check(saved) { "Could not save library metadata." }
}

private fun documentName(context: Context, uri: Uri): String {
    return context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null,
    )?.use { cursor ->
        val nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && nameColumn >= 0) cursor.getString(nameColumn) else null
    } ?: uri.lastPathSegment ?: "Selected document"
}

private fun formatBytes(value: Long): String {
    val gibibytes = value / (1024.0 * 1024.0 * 1024.0)
    return "%.1f GiB".format(gibibytes)
}
