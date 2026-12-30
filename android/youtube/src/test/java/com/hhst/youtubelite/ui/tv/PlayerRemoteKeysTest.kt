package com.hhst.youtubelite.ui.tv

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlayerRemoteKeysTest {
    @Test fun dpadControlsPlaybackOnlyWhileFullscreenControlsAreHidden() {
        assertEquals(RemoteKeyAction.PlayPause, PlayerRemoteKeys.action(KeyEvent.KEYCODE_DPAD_CENTER, true, false))
        assertEquals(RemoteKeyAction.SeekBack, PlayerRemoteKeys.action(KeyEvent.KEYCODE_DPAD_LEFT, true, false))
        assertEquals(RemoteKeyAction.SeekForward, PlayerRemoteKeys.action(KeyEvent.KEYCODE_DPAD_RIGHT, true, false))
        assertEquals(RemoteKeyAction.ShowControls, PlayerRemoteKeys.action(KeyEvent.KEYCODE_DPAD_DOWN, true, false))
        assertNull(PlayerRemoteKeys.action(KeyEvent.KEYCODE_DPAD_CENTER, true, true))
        assertNull(PlayerRemoteKeys.action(KeyEvent.KEYCODE_DPAD_LEFT, false, false))
        assertNull(PlayerRemoteKeys.action(KeyEvent.KEYCODE_BACK, true, false))
    }

    @Test fun mediaKeysWorkEverywhere() {
        assertEquals(RemoteKeyAction.PlayPause, PlayerRemoteKeys.action(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, false, true))
        assertEquals(RemoteKeyAction.SeekForward, PlayerRemoteKeys.action(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD, true, true))
        assertEquals(RemoteKeyAction.Next, PlayerRemoteKeys.action(KeyEvent.KEYCODE_MEDIA_NEXT, false, false))
    }
}
