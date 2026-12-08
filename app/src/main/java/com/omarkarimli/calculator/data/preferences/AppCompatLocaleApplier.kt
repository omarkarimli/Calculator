package com.omarkarimli.calculator.data.preferences

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.omarkarimli.calculator.domain.model.AppLanguage
import com.omarkarimli.calculator.domain.repository.LocaleApplier
import javax.inject.Inject

/** Uses the per-app language API (backported by AppCompat to API 24). */
class AppCompatLocaleApplier @Inject constructor() : LocaleApplier {
    override fun apply(language: AppLanguage) {
        val locales = if (language == AppLanguage.SYSTEM) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(language.tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
