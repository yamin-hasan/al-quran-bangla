package com.alquran.bangla.apple

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.alquran.bangla.apple.data.PrefsManager

class QuranApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val prefs = PrefsManager(this)
        val lang = prefs.language
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang))
    }
}
