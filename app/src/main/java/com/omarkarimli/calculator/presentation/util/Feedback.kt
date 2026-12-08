package com.omarkarimli.calculator.presentation.util

import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/** Key press feedback that honours the haptics and sound preferences. */
@Stable
class KeyFeedback(private val view: View, private val haptics: Boolean, private val sound: Boolean) {
    fun click() {
        if (haptics) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if (sound) view.playSoundEffect(SoundEffectConstants.CLICK)
    }

    fun longPress() {
        if (haptics) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
}

@Composable
fun rememberKeyFeedback(haptics: Boolean, sound: Boolean): KeyFeedback {
    val view = LocalView.current
    return remember(view, haptics, sound) { KeyFeedback(view, haptics, sound) }
}
