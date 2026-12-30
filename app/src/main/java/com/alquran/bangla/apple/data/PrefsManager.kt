package com.alquran.bangla.apple.data

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("alquran_bangla_prefs", Context.MODE_PRIVATE)

    var onboardingDone: Boolean
        get() = sp.getBoolean("onboarding_done", false)
        set(v) = sp.edit().putBoolean("onboarding_done", v).apply()

    var language: String
        get() = sp.getString("language", "bn") ?: "bn"
        set(v) = sp.edit().putString("language", v).apply()

    var areaNameBn: String
        get() = sp.getString("area_name_bn", "ঢাকা") ?: "ঢাকা"
        set(v) = sp.edit().putString("area_name_bn", v).apply()

    var areaNameEn: String
        get() = sp.getString("area_name_en", "Dhaka") ?: "Dhaka"
        set(v) = sp.edit().putString("area_name_en", v).apply()

    var latitude: Double
        get() = java.lang.Double.longBitsToDouble(sp.getLong("lat", java.lang.Double.doubleToRawLongBits(23.8103)))
        set(v) = sp.edit().putLong("lat", java.lang.Double.doubleToRawLongBits(v)).apply()

    var longitude: Double
        get() = java.lang.Double.longBitsToDouble(sp.getLong("lon", java.lang.Double.doubleToRawLongBits(90.4125)))
        set(v) = sp.edit().putLong("lon", java.lang.Double.doubleToRawLongBits(v)).apply()

    var madhab: String
        get() = sp.getString("madhab", "hanafi") ?: "hanafi"
        set(v) = sp.edit().putString("madhab", v).apply()

    var hijriOffset: Int
        get() = sp.getInt("hijri_offset", 0)
        set(v) = sp.edit().putInt("hijri_offset", v.coerceIn(-2, 2)).apply()

    var adhanMaster: Boolean
        get() = sp.getBoolean("adhan_master", true)
        set(v) = sp.edit().putBoolean("adhan_master", v).apply()

    fun isPrayerAdhanEnabled(key: String): Boolean =
        adhanMaster && sp.getBoolean("adhan_$key", true)

    fun setPrayerAdhanEnabled(key: String, enabled: Boolean) {
        sp.edit().putBoolean("adhan_$key", enabled).apply()
    }

    var arabicScript: String
        get() = sp.getString("arabic_script", "indopak") ?: "indopak"
        set(v) = sp.edit().putString("arabic_script", v).apply()

    var readingTheme: String
        get() = sp.getString("reading_theme", "light") ?: "light"
        set(v) = sp.edit().putString("reading_theme", v).apply()

    var fontSizeOffset: Int
        get() = sp.getInt("font_size_offset", 4)
        set(v) = sp.edit().putInt("font_size_offset", v).apply()

    var showPronunciation: Boolean
        get() = sp.getBoolean("show_pronunciation", true)
        set(v) = sp.edit().putBoolean("show_pronunciation", v).apply()

    var translationKey: String
        get() = sp.getString("translation_key", "bn_muhi") ?: "bn_muhi"
        set(v) = sp.edit().putString("translation_key", v).apply()

    var keepScreenOn: Boolean
        get() = sp.getBoolean("keep_screen_on", true)
        set(v) = sp.edit().putBoolean("keep_screen_on", v).apply()

    var reciterFolder: String
        get() = sp.getString("reciter_folder", "Alafasy_64kbps") ?: "Alafasy_64kbps"
        set(v) = sp.edit().putString("reciter_folder", v).apply()

    var reciterTitle: String
        get() = sp.getString("reciter_title", "Mishari Rashid Al-Afasy") ?: "Mishari Rashid Al-Afasy"
        set(v) = sp.edit().putString("reciter_title", v).apply()

    var repeatCount: Int
        get() = sp.getInt("repeat_count", 1)
        set(v) = sp.edit().putInt("repeat_count", v).apply()

    var lastReadSurahId: Int
        get() = sp.getInt("last_read_surah", 1)
        set(v) = sp.edit().putInt("last_read_surah", v).apply()

    var lastReadVerseId: Int
        get() = sp.getInt("last_read_verse", 1)
        set(v) = sp.edit().putInt("last_read_verse", v).apply()

    var lastReadSurahName: String
        get() = sp.getString("last_read_surah_name", "আল ফাতিহা") ?: "আল ফাতিহা"
        set(v) = sp.edit().putString("last_read_surah_name", v).apply()

    var tasbihCount: Int
        get() = sp.getInt("tasbih_count", 0)
        set(v) = sp.edit().putInt("tasbih_count", v).apply()

    fun getBookmarkKeys(): Set<String> =
        sp.getStringSet("bookmarks_set", emptySet())?.toSet() ?: emptySet()

    fun isBookmarked(suraId: Int, verseId: Int): Boolean =
        getBookmarkKeys().contains("$suraId:$verseId")

    fun toggleBookmark(suraId: Int, verseId: Int): Boolean {
        val current = getBookmarkKeys().toMutableSet()
        val key = "$suraId:$verseId"
        val added = if (current.contains(key)) {
            current.remove(key)
            false
        } else {
            current.add(key)
            true
        }
        sp.edit().putStringSet("bookmarks_set", current).apply()
        return added
    }
}
