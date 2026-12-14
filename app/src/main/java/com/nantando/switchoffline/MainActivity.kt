package com.nantando.switchoffline

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                NantandoApp()
            }
        }
    }
}

private data class GameBookmark(val uri: Uri, val name: String)

private enum class Screen(val label: String) {
    Library("Library"),
    Settings("Settings"),
}

@Composable
private fun NantandoApp() {
    val context = LocalContext.current
    val bookmarks = remember {
        mutableStateListOf<GameBookmark>().apply {
            addAll(readBookmarks(context))
        }
    }
    var screen = remember { androidx.compose.runtime.mutableStateOf(Screen.Library) }
    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null && bookmarks.none { it.uri == uri }) {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
            val name = context.contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(0)
                } else {
                    null
                }
            } ?: uri.lastPathSegment ?: "Selected document"
            bookmarks.add(GameBookmark(uri, name))
            writeBookmarks(context, bookmarks)
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                Screen.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = screen.value == destination,
                        onClick = { screen.value = destination },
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
                .padding(20.dp),
        ) {
            Text(
                text = "NANTANDO",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text("Offline game library", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(20.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Emulator core not installed", fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "This build manages document bookmarks only. Game validation " +
                            "and launching are unavailable until a compatible core is integrated.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Spacer(Modifier.height(20.dp))

            when (screen.value) {
                Screen.Library -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Your library", style = MaterialTheme.typography.titleLarge)
                        Button(onClick = { documentPicker.launch(arrayOf("*/*")) }) {
                            Text("Add file")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (bookmarks.isEmpty()) {
                        Text(
                            "No files added. Choose a document to save a local bookmark.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(bookmarks, key = { it.uri.toString() }) { bookmark ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 16.dp, top = 12.dp, bottom = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = bookmark.name,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 2,
                                        )
                                        TextButton(onClick = {
                                            bookmarks.remove(bookmark)
                                            writeBookmarks(context, bookmarks)
                                        }) {
                                            Text("Remove")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Screen.Settings -> {
                    Text("Settings", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    Text("Graphics and controller options become available when a real " +
                        "emulator core supports them.")
                    Spacer(Modifier.height(12.dp))
                    Text("No game files are uploaded or modified. Removing a bookmark does " +
                        "not delete its original document.")
                }
            }
        }
    }
}

private fun readBookmarks(context: Context): List<GameBookmark> {
    val stored = context.getSharedPreferences("library", Context.MODE_PRIVATE)
        .getString("bookmarks", "[]") ?: "[]"
    val json = JSONArray(stored)
    return List(json.length()) { index ->
        val item = json.getJSONObject(index)
        GameBookmark(Uri.parse(item.getString("uri")), item.getString("name"))
    }
}

private fun writeBookmarks(context: Context, bookmarks: List<GameBookmark>) {
    val json = JSONArray()
    bookmarks.forEach { bookmark ->
        json.put(
            JSONObject()
                .put("uri", bookmark.uri.toString())
                .put("name", bookmark.name),
        )
    }
    context.getSharedPreferences("library", Context.MODE_PRIVATE)
        .edit()
        .putString("bookmarks", json.toString())
        .apply()
}
