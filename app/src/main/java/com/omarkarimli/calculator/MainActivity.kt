package com.omarkarimli.calculator

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.omarkarimli.calculator.domain.model.AppLanguage
import com.omarkarimli.calculator.domain.model.ThemeMode
import com.omarkarimli.calculator.domain.repository.LocaleApplier
import com.omarkarimli.calculator.presentation.MainViewModel
import com.omarkarimli.calculator.presentation.navigation.AppNavHost
import com.omarkarimli.calculator.presentation.theme.CalculatorTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Single activity. Extends AppCompatActivity for the per-app language API on Android 7–12.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    @Inject lateinit var localeApplier: LocaleApplier

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val dark = when (prefs?.themeMode ?: ThemeMode.SYSTEM) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // System bar icons follow the app theme, not only the system one.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                )
                onDispose {}
            }
            // Keep the platform locale in step with the stored choice (e.g. after a backup restore).
            LaunchedEffect(prefs?.language) {
                val language = prefs?.language ?: return@LaunchedEffect
                val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
                val wanted = if (language == AppLanguage.SYSTEM) "" else language.tag
                if (!current.startsWith(wanted) || (wanted.isEmpty() && current.isNotEmpty())) {
                    localeApplier.apply(language)
                }
            }
            CalculatorTheme(darkTheme = dark) {
                AppNavHost()
            }
        }
    }
}
