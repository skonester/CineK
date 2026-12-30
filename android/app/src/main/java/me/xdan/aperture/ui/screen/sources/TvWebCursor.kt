package me.xdan.aperture.ui.screen.sources

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View

internal fun isTelevision(context: Context): Boolean =
    context.getSystemService(UiModeManager::class.java)?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)

/**
 * A pointer for web players, moved with the remote's arrows. Provider pages put their controls
 * inside frames from other sites. A page's D-pad focus does not reliably enter those frames, but
 * hover and touch events do, so the pointer sends the events a mouse and a finger would.
 *
 * [surface] is the view showing the page: the WebView, or its full-screen video.
 */
internal class TvWebCursor(
    context: Context,
    private val surface: () -> View,
    private val onUsed: () -> Unit,
    private val onLeaveTop: () -> Unit
) : View(context) {
    private val density = resources.displayMetrics.density
    private val held = linkedSetOf<Int>()
    private var heldSince = 0L
    private var lastFrame = 0L
    private var pressed = false
    private var placed = false
    internal var pointerX = 0f
        private set
    internal var pointerY = 0f
        private set

    private val arrow = Path().apply {
        moveTo(0f, 0f); lineTo(0f, 22f); lineTo(5.2f, 17.4f); lineTo(8.6f, 25f)
        lineTo(12.4f, 23.3f); lineTo(9.1f, 15.9f); lineTo(16f, 15.6f); close()
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK; style = Paint.Style.STROKE; strokeWidth = 2f; strokeJoin = Paint.Join.ROUND
    }
    private val hide = Runnable { animate().alpha(0f).setDuration(200).start() }
    private val frame = object : Runnable {
        override fun run() {
            if (held.isEmpty()) return
            val now = SystemClock.uptimeMillis()
            // Slow at first for small buttons, then fast enough to cross the screen in about a second.
            val ramp = ((now - heldSince) / RampMs).coerceIn(0f, 1f)
            val speed = (SlowDpPerSecond + (FastDpPerSecond - SlowDpPerSecond) * ramp) * density
            val distance = speed * (now - lastFrame).coerceIn(0, 50) / 1000f
            lastFrame = now
            move(distance)
            postOnAnimation(this)
        }
    }

    init {
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        if (!placed) { pointerX = w / 2f; pointerY = h / 2f; placed = w > 0 && h > 0 }
        else { pointerX = pointerX.coerceIn(0f, maxX()); pointerY = pointerY.coerceIn(0f, maxY()) }
        reveal()
    }

    override fun onDraw(canvas: Canvas) {
        canvas.translate(pointerX, pointerY)
        canvas.scale(density, density)
        canvas.drawPath(arrow, outline)
        canvas.drawPath(arrow, fill)
    }

    /** Whether the pointer used [event]. Back, volume and everything else is left alone. */
    fun handle(event: KeyEvent): Boolean {
        val down = event.action == KeyEvent.ACTION_DOWN
        when (event.keyCode) {
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT -> {
                if (!down) { held -= event.keyCode; return true }
                if (event.keyCode == KeyEvent.KEYCODE_DPAD_UP && pointerY <= 0f && !surface().canScrollVertically(-1)) {
                    stop()
                    onLeaveTop()
                    return true
                }
                if (event.repeatCount > 0) return true
                onUsed()
                if (held.isEmpty()) {
                    heldSince = SystemClock.uptimeMillis()
                    lastFrame = heldSince
                    postOnAnimation(frame)
                }
                held += event.keyCode
                move(NudgeDp * density)
            }
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.KEYCODE_BUTTON_A -> {
                // A release without its press belongs to the button that opened this screen.
                if (down) { if (event.repeatCount == 0) pressed = true }
                else if (pressed) { pressed = false; onUsed(); reveal(); tap(pointerX, pointerY) }
            }
            // Web players toggle playback when their picture is clicked.
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY, KeyEvent.KEYCODE_MEDIA_PAUSE ->
                if (down && event.repeatCount == 0) { onUsed(); tap(width / 2f, height / 2f) }
            else -> return false
        }
        return true
    }

    /** Forgets held keys; their release may go to another window. */
    fun stop() {
        held.clear()
        pressed = false
        removeCallbacks(frame)
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        if (!hasWindowFocus) stop()
    }

    override fun onDetachedFromWindow() {
        stop()
        removeCallbacks(hide)
        super.onDetachedFromWindow()
    }

    private fun maxX() = (width - 1).coerceAtLeast(0).toFloat()
    private fun maxY() = (height - 1).coerceAtLeast(0).toFloat()

    private fun move(distance: Float) {
        var dx = 0f
        var dy = 0f
        held.forEach {
            when (it) {
                KeyEvent.KEYCODE_DPAD_LEFT -> dx -= distance
                KeyEvent.KEYCODE_DPAD_RIGHT -> dx += distance
                KeyEvent.KEYCODE_DPAD_UP -> dy -= distance
                KeyEvent.KEYCODE_DPAD_DOWN -> dy += distance
            }
        }
        val wantedY = pointerY + dy
        pointerX = (pointerX + dx).coerceIn(0f, maxX())
        pointerY = wantedY.coerceIn(0f, maxY())
        reveal()
        mouse(MotionEvent.ACTION_HOVER_MOVE)
        // Pushing past the top or bottom edge scrolls whatever is under the pointer.
        val overshoot = wantedY - pointerY
        if (overshoot != 0f) mouse(MotionEvent.ACTION_SCROLL, scroll = -overshoot / (ScrollStepDp * density))
    }

    private fun reveal() {
        animate().cancel()
        alpha = 1f
        removeCallbacks(hide)
        postDelayed(hide, IdleMs)
        invalidate()
    }

    private fun mouse(action: Int, scroll: Float = 0f) {
        val now = SystemClock.uptimeMillis()
        send(surface(), action, now, now, pointerX, pointerY, MotionEvent.TOOL_TYPE_MOUSE, InputDevice.SOURCE_MOUSE, scroll)
    }

    private fun tap(x: Float, y: Float) {
        val view = surface()
        val start = SystemClock.uptimeMillis()
        send(view, MotionEvent.ACTION_DOWN, start, start, x, y, MotionEvent.TOOL_TYPE_FINGER, InputDevice.SOURCE_TOUCHSCREEN)
        view.postDelayed({
            send(view, MotionEvent.ACTION_UP, start, SystemClock.uptimeMillis(), x, y,
                MotionEvent.TOOL_TYPE_FINGER, InputDevice.SOURCE_TOUCHSCREEN)
        }, TapMs)
    }

    private fun send(
        view: View, action: Int, downTime: Long, time: Long, x: Float, y: Float, tool: Int, source: Int, scroll: Float = 0f
    ) {
        val pointer = MotionEvent.PointerProperties().apply { id = 0; toolType = tool }
        val position = MotionEvent.PointerCoords().apply {
            this.x = x; this.y = y; pressure = 1f; size = 1f
            if (scroll != 0f) setAxisValue(MotionEvent.AXIS_VSCROLL, scroll)
        }
        val event = MotionEvent.obtain(downTime, time, action, 1, arrayOf(pointer), arrayOf(position), 0, 0, 1f, 1f, 0, 0, source, 0)
        if (source == InputDevice.SOURCE_MOUSE) view.dispatchGenericMotionEvent(event) else view.dispatchTouchEvent(event)
        event.recycle()
    }

    private companion object {
        const val NudgeDp = 6f
        const val SlowDpPerSecond = 160f
        const val FastDpPerSecond = 900f
        const val RampMs = 900f
        const val ScrollStepDp = 64f
        const val IdleMs = 4_000L
        const val TapMs = 50L
    }
}
