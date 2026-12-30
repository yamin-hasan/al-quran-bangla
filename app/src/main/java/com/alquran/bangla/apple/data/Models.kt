package com.alquran.bangla.apple.data

data class Surah(
    val id: Int,
    val nameBn: String,
    val nameEn: String,
    val nameAr: String,
    val meaningBn: String,
    val meaningEn: String,
    val totalVerses: Int,
    val ayatBn: String,
    val place: String
)

data class Para(
    val id: Int,
    val nameAr: String,
    val nameEn: String,
    val nameBn: String
)

data class Verse(
    val id: Int,
    val suraId: Int,
    val verseId: Int,
    val paraId: Int,
    val arabicIndopak: String,
    val arabicUthmanic: String,
    val trans: String,
    val bnMuhi: String,
    val bnHoque: String,
    val enSahih: String
)

data class Reciter(
    val id: Int,
    val key: String,
    val title: String,
    val folder: String,
    val isDefault: Boolean
)

data class AreaItem(
    val id: Int,
    val parentId: Int,
    val nameEn: String,
    val nameBn: String,
    val lat: Double,
    val lon: Double
) {
    override fun toString(): String = nameBn.ifBlank { nameEn }
}

data class BookmarkEntry(
    val suraId: Int,
    val verseId: Int,
    val suraName: String,
    val arabicSnippet: String
)
