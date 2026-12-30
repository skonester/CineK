package com.hhst.youtubelite.ui.tv

import android.view.KeyEvent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/** What a remote key does to the player, separate from Android so it can be unit tested. */
internal enum class RemoteKeyAction { PlayPause, Play, Pause, SeekBack, SeekForward, Next, Previous, ShowControls }

internal object PlayerRemoteKeys {
    /**
     * Media keys always act. The D-pad only acts while the full-screen controls are hidden;
     * once they show, it moves between the buttons like on any other screen.
     */
    fun action(keyCode: Int, fullscreen: Boolean, controlsVisible: Boolean): RemoteKeyAction? = when (keyCode) {
        KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> RemoteKeyAction.PlayPause
        KeyEvent.KEYCODE_MEDIA_PLAY -> RemoteKeyAction.Play
        KeyEvent.KEYCODE_MEDIA_PAUSE, KeyEvent.KEYCODE_MEDIA_STOP -> RemoteKeyAction.Pause
        KeyEvent.KEYCODE_MEDIA_REWIND, KeyEvent.KEYCODE_MEDIA_SKIP_BACKWARD -> RemoteKeyAction.SeekBack
        KeyEvent.KEYCODE_MEDIA_FAST_FORWARD, KeyEvent.KEYCODE_MEDIA_SKIP_FORWARD -> RemoteKeyAction.SeekForward
        KeyEvent.KEYCODE_MEDIA_NEXT -> RemoteKeyAction.Next
        KeyEvent.KEYCODE_MEDIA_PREVIOUS -> RemoteKeyAction.Previous
        else -> if (!fullscreen || controlsVisible) null else when (keyCode) {
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
            KeyEvent.KEYCODE_BUTTON_A, KeyEvent.KEYCODE_SPACE -> RemoteKeyAction.PlayPause
            KeyEvent.KEYCODE_DPAD_LEFT -> RemoteKeyAction.SeekBack
            KeyEvent.KEYCODE_DPAD_RIGHT -> RemoteKeyAction.SeekForward
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_MENU -> RemoteKeyAction.ShowControls
            else -> null
        }
    }
}

/** Counts remote presses on the visible player controls, so their auto-hide timer can restart. */
internal object RemoteKeyPulse {
    var count by mutableIntStateOf(0)
        private set

    fun beat() { count++ }
}
