package com.orion.orionclaw.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Bitmap
import android.graphics.Path
import android.os.Build
import android.util.Log
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.suspendCancellableCoroutine
import java.lang.ref.WeakReference
import java.util.concurrent.Executor
import kotlin.coroutines.resume

/**
 * OrionClaw Accessibility Service
 * Provides device control capabilities: reading UI tree, performing taps/swipes/typing.
 * This is the core of the Playwright-mode device control.
 */
class OrionAccessibilityService : AccessibilityService() {

    companion object {
        private const val TAG = "OrionA11y"
        private var instance: WeakReference<OrionAccessibilityService>? = null

        fun getInstance(): OrionAccessibilityService? = instance?.get()
        fun isRunning(): Boolean = instance?.get() != null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = WeakReference(this)
        Log.i(TAG, "OrionClaw Accessibility Service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Events are not actively processed here.
        // Device control is done on-demand via getInstance() calls from Tools.
    }

    /**
     * Get the root AccessibilityNodeInfo of the active window.
     */
    fun getRootNode(): AccessibilityNodeInfo? = rootInActiveWindow

    /**
     * Perform a tap at the given screen coordinates.
     */
    fun performTap(x: Float, y: Float, callback: GestureResultCallback? = null): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 100))
            .build()
        return dispatchGesture(gesture, callback, null)
    }

    /**
     * Perform a swipe from (startX, startY) to (endX, endY).
     */
    fun performSwipe(
        startX: Float, startY: Float,
        endX: Float, endY: Float,
        durationMs: Long = 300,
        callback: GestureResultCallback? = null
    ): Boolean {
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs))
            .build()
        return dispatchGesture(gesture, callback, null)
    }

    /**
     * Press the Back button.
     */
    fun pressBack(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)

    /**
     * Press the Home button.
     */
    fun pressHome(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)

    /**
     * Open the Recents/Overview screen.
     */
    fun pressRecents(): Boolean = performGlobalAction(GLOBAL_ACTION_RECENTS)

    /**
     * Take a screenshot using AccessibilityService.takeScreenshot() (API 30+).
     * Returns null if not supported or failed.
     */
    suspend fun takeScreenshotAsync(): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null

        return suspendCancellableCoroutine { cont ->
            val executor = Executor { it.run() }
            takeScreenshot(
                Display.DEFAULT_DISPLAY,
                executor,
                object : TakeScreenshotCallback {
                    override fun onSuccess(result: ScreenshotResult) {
                        val bitmap = Bitmap.wrapHardwareBuffer(
                            result.hardwareBuffer, result.colorSpace
                        )
                        result.hardwareBuffer.close()
                        if (cont.isActive) cont.resume(bitmap)
                    }

                    override fun onFailure(errorCode: Int) {
                        Log.w(TAG, "Screenshot failed with error code: $errorCode")
                        if (cont.isActive) cont.resume(null)
                    }
                }
            )
        }
    }

    override fun onInterrupt() {
        Log.w(TAG, "OrionClaw Accessibility Service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        Log.i(TAG, "OrionClaw Accessibility Service destroyed")
    }
}
