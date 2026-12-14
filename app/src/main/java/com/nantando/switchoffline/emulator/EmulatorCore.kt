package com.nantando.switchoffline.emulator

import android.net.Uri

enum class EmulatorState {
    UNAVAILABLE,
    STOPPED,
    INITIALIZED,
    LOADING,
    RUNNING,
    PAUSED,
    ERROR,
}

enum class GraphicsApi {
    VULKAN,
    OPENGL_ES,
}

enum class GraphicsProfile {
    LOW,
    BALANCED,
    COMPATIBILITY,
}

data class GraphicsConfiguration(
    val profile: GraphicsProfile,
    val resolutionScale: Float = 1f,
)

data class CompatibilityReport(
    val compatible: Boolean,
    val message: String,
    val supportedGraphicsApis: Set<GraphicsApi> = emptySet(),
    val supportedGameExtensions: Set<String> = emptySet(),
)

data class ControllerMapping(
    val buttons: Map<String, String>,
    val analogAxes: Map<String, String>,
)

interface GraphicsRenderer {
    fun supportedApis(): Set<GraphicsApi>
    fun configure(configuration: GraphicsConfiguration): CoreResult<Unit>
}

interface ControllerBackend {
    fun connectedControllers(): List<String>
    fun configure(mapping: ControllerMapping): CoreResult<Unit>
}

sealed interface CoreResult<out T> {
    data class Success<T>(val value: T) : CoreResult<T>
    data class Failure(val message: String) : CoreResult<Nothing>
}

interface EmulatorCore {
    val state: EmulatorState

    fun initialize(): CoreResult<Unit>
    fun compatibility(): CompatibilityReport
    fun loadGame(document: Uri): CoreResult<Unit>
    fun start(): CoreResult<Unit>
    fun pause(): CoreResult<Unit>
    fun resume(): CoreResult<Unit>
    fun stop(): CoreResult<Unit>
    fun saveState(): CoreResult<Unit>
    fun loadState(): CoreResult<Unit>
    fun configureGraphics(configuration: GraphicsConfiguration): CoreResult<Unit>
    fun configureController(mapping: ControllerMapping): CoreResult<Unit>
}

class JniEmulatorCore : EmulatorCore {
    override val state: EmulatorState = EmulatorState.UNAVAILABLE

    private val availabilityMessage: String = NativeCoreBridge.status()

    override fun initialize() = unavailable()

    override fun compatibility() = CompatibilityReport(
        compatible = false,
        message = availabilityMessage,
    )

    override fun loadGame(document: Uri) = unavailable()
    override fun start() = unavailable()
    override fun pause() = unavailable()
    override fun resume() = unavailable()
    override fun stop() = unavailable()
    override fun saveState() = unavailable()
    override fun loadState() = unavailable()
    override fun configureGraphics(configuration: GraphicsConfiguration) = unavailable()
    override fun configureController(mapping: ControllerMapping) = unavailable()

    private fun unavailable() = CoreResult.Failure(availabilityMessage)
}

internal object NativeCoreBridge {
    private val libraryLoaded = try {
        System.loadLibrary("nantando_core")
        true
    } catch (_: UnsatisfiedLinkError) {
        false
    }

    fun status(): String =
        if (libraryLoaded) {
            nativeCoreStatus()
        } else {
            "unavailable:native bridge library is not present for this device ABI"
        }

    private external fun nativeCoreStatus(): String
}
