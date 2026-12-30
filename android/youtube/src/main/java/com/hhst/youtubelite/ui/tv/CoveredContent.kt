package com.hhst.youtubelite.ui.tv

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalInputModeManager

/**
 * Content that something else can cover while it stays composed, such as the watch page behind
 * the full-screen player. While [covered], a remote cannot move focus onto its controls:
 * clickable controls only take focus outside touch mode, so they are told touch is in use.
 */
@Composable
internal fun CoveredContent(covered: Boolean, content: @Composable () -> Unit) {
    val actual = LocalInputModeManager.current
    val focus = LocalFocusManager.current
    LaunchedEffect(covered) { if (covered) focus.clearFocus(force = true) }
    CompositionLocalProvider(LocalInputModeManager provides if (covered) TouchOnly else actual, content = content)
}

private object TouchOnly : InputModeManager {
    override val inputMode = InputMode.Touch
    override fun requestInputMode(inputMode: InputMode) = false
}
