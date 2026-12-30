package me.xdan.aperture.ui.screen.sources

import android.app.Activity
import android.os.Looper
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import me.xdan.aperture.data.sources.ProviderWebTarget
import me.xdan.aperture.data.sources.SourceSite
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowChoreographer
import java.time.Duration
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w960dp-h540dp-television-xhdpi")
class TvWebCursorTest {
    private data class Sent(val action: Int, val source: Int, val x: Float, val y: Float, val scroll: Float)

    /** Stands in for the full-screen video, and records what a page would receive. */
    private class Page(activity: Activity) : View(activity) {
        val events = mutableListOf<Sent>()
        private fun record(event: MotionEvent): Boolean {
            events += Sent(event.actionMasked, event.source, event.x, event.y, event.getAxisValue(MotionEvent.AXIS_VSCROLL))
            return true
        }
        override fun dispatchTouchEvent(event: MotionEvent) = record(event)
        override fun dispatchGenericMotionEvent(event: MotionEvent) = record(event)
    }

    private val target = ProviderWebTarget(SourceSite.VIDSRC, "https://vidsrc.to/embed/movie/10331", "Archive Film")
    private lateinit var player: ProviderWebView
    private lateinit var cursor: TvWebCursor
    private lateinit var page: Page
    private var used = 0
    private var left = 0

    @Before fun setup() {
        // Frames follow the clock; otherwise a held key asks for the next frame forever.
        ShadowChoreographer.setPaused(true)
        ShadowChoreographer.setFrameDelay(Duration.ofMillis(16))
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        player = ProviderWebView(activity, target, {}, {}, television = true, onPointerUsed = { used++ }, onLeaveTop = { left++ })
        activity.setContentView(player, ViewGroup.LayoutParams(1920, 1080))
        page = Page(activity)
        requireNotNull(player.web.webChromeClient).onShowCustomView(page, WebChromeClient.CustomViewCallback { })
        advance(64) // Lays the player out.
        cursor = requireNotNull(player.cursor)
    }

    @After fun cleanup() = player.release()

    private fun key(code: Int, action: Int, repeat: Int = 0) = player.dispatchKeyEvent(KeyEvent(0, 0, action, code, repeat))
    /** Steps frame by frame, as a real display would. */
    private fun advance(ms: Long) = repeat((ms / 16).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(16, TimeUnit.MILLISECONDS)
    }
    private fun hold(code: Int, ms: Long) {
        key(code, KeyEvent.ACTION_DOWN)
        advance(ms)
        key(code, KeyEvent.ACTION_UP)
    }

    @Test fun arrowsMoveThePointerAndHoverSoPlayersShowTheirControls() {
        val x = cursor.pointerX
        key(KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.ACTION_DOWN)
        val nudged = cursor.pointerX
        assertTrue(nudged > x)
        advance(500)
        assertTrue(cursor.pointerX > nudged + 50)
        key(KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.ACTION_UP)
        val stopped = cursor.pointerX
        advance(500)
        assertEquals(stopped, cursor.pointerX, 0f)
        val hover = page.events.last()
        assertEquals(MotionEvent.ACTION_HOVER_MOVE, hover.action)
        assertEquals(InputDevice.SOURCE_MOUSE, hover.source)
        assertEquals(stopped, hover.x, 0f)
        assertTrue(used > 0)
    }

    @Test fun okTapsAtThePointerOnlyAfterItsOwnPress() {
        key(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.ACTION_UP) // Left over from the button that opened the player.
        advance(200)
        assertTrue(page.events.isEmpty())
        key(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.ACTION_DOWN)
        key(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.ACTION_DOWN, repeat = 1)
        key(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.ACTION_UP)
        advance(200)
        assertEquals(listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP), page.events.map { it.action })
        page.events.forEach {
            assertEquals(InputDevice.SOURCE_TOUCHSCREEN, it.source)
            assertEquals(cursor.pointerX, it.x, 0f)
            assertEquals(cursor.pointerY, it.y, 0f)
        }
    }

    @Test fun playPauseTapsThePictureWhereverThePointerIs() {
        hold(KeyEvent.KEYCODE_DPAD_LEFT, 600)
        page.events.clear()
        assertTrue(key(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.ACTION_DOWN))
        key(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.ACTION_UP)
        advance(200)
        assertEquals(listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP), page.events.map { it.action })
        assertEquals(cursor.width / 2f, page.events.first().x, 0f)
        assertNotEquals(cursor.pointerX, page.events.first().x, 1f)
    }

    @Test fun edgesScrollThePageAndUpAtTheTopReachesTheButtons() {
        hold(KeyEvent.KEYCODE_DPAD_DOWN, 3_000)
        assertEquals(cursor.height - 1f, cursor.pointerY, 0f)
        assertTrue(page.events.any { it.action == MotionEvent.ACTION_SCROLL && it.scroll < 0 })
        hold(KeyEvent.KEYCODE_DPAD_UP, 3_000)
        assertEquals(0f, cursor.pointerY, 0f)
        assertEquals(0, left)
        key(KeyEvent.KEYCODE_DPAD_UP, KeyEvent.ACTION_DOWN)
        assertEquals(1, left)
    }

    @Test fun backAndVolumeAreNotTakenAndPhonesGetNoPointer() {
        assertFalse(cursor.handle(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)))
        assertFalse(cursor.handle(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_VOLUME_UP)))
        assertFalse(player.web.settings.mediaPlaybackRequiresUserGesture)
        val phone = ProviderWebView(player.context, target, {}, {})
        assertNull(phone.cursor)
        assertTrue(phone.web.settings.mediaPlaybackRequiresUserGesture)
        phone.release()
    }
}
