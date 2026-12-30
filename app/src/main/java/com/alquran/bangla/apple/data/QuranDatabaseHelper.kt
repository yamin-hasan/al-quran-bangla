package com.alquran.bangla.apple.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File
import java.io.FileOutputStream
import kotlin.math.*

class QuranDatabaseHelper(private val context: Context) {

    companion object {
        private const val DB_NAME = "quran_bd_lite.db"
        @Volatile private var instance: QuranDatabaseHelper? = null

        fun getInstance(context: Context): QuranDatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: QuranDatabaseHelper(context.applicationContext).also { instance = it }
            }
        }
    }

    private var db: SQLiteDatabase? = null

    private fun openDb(): SQLiteDatabase {
        db?.let { if (it.isOpen) return it }
        val dbFile: File = context.getDatabasePath(DB_NAME)
        if (!dbFile.exists()) {
            dbFile.parentFile?.mkdirs()
            context.assets.open("databases/$DB_NAME").use { input ->
                FileOutputStream(dbFile).use { output ->
                    val buffer = ByteArray(8192)
                    var len: Int
                    while (input.read(buffer).also { len = it } > 0) {
                        output.write(buffer, 0, len)
                    }
                    output.flush()
                }
            }
        }
        db = SQLiteDatabase.openDatabase(dbFile.path, null, SQLiteDatabase.OPEN_READONLY)
        return db!!
    }

    fun getSurahs(query: String = ""): List<Surah> {
        val list = mutableListOf<Surah>()
        val sql = if (query.isBlank()) {
            "SELECT id, name_bn, name_en, name_ar, meaning_bn, meaning_en, total_verses, ayat_bn, place FROM sura ORDER BY id"
        } else {
            "SELECT id, name_bn, name_en, name_ar, meaning_bn, meaning_en, total_verses, ayat_bn, place FROM sura WHERE name_bn LIKE ? OR name_en LIKE ? OR name_ar LIKE ? ORDER BY id"
        }
        val args = if (query.isBlank()) null else arrayOf("%$query%", "%$query%", "%$query%")
        openDb().rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Surah(
                        id = c.getInt(0),
                        nameBn = c.getString(1) ?: "",
                        nameEn = c.getString(2) ?: "",
                        nameAr = c.getString(3) ?: "",
                        meaningBn = c.getString(4) ?: "",
                        meaningEn = c.getString(5) ?: "",
                        totalVerses = c.getInt(6),
                        ayatBn = c.getString(7) ?: "",
                        place = c.getString(8) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun getSurahById(suraId: Int): Surah? {
        openDb().rawQuery(
            "SELECT id, name_bn, name_en, name_ar, meaning_bn, meaning_en, total_verses, ayat_bn, place FROM sura WHERE id = ?",
            arrayOf(suraId.toString())
        ).use { c ->
            if (c.moveToFirst()) {
                return Surah(
                    c.getInt(0), c.getString(1) ?: "", c.getString(2) ?: "",
                    c.getString(3) ?: "", c.getString(4) ?: "", c.getString(5) ?: "",
                    c.getInt(6), c.getString(7) ?: "", c.getString(8) ?: ""
                )
            }
        }
        return null
    }

    fun getParas(): List<Para> {
        val list = mutableListOf<Para>()
        openDb().rawQuery("SELECT id, name_ar, name_en, name_bn FROM para ORDER BY id", null).use { c ->
            while (c.moveToNext()) {
                list.add(Para(c.getInt(0), c.getString(1) ?: "", c.getString(2) ?: "", c.getString(3) ?: ""))
            }
        }
        return list
    }

    fun getVersesBySurah(suraId: Int): List<Verse> {
        val list = mutableListOf<Verse>()
        openDb().rawQuery(
            "SELECT id, sura_id, verse_id, para_id, arabic_indopak, arabic_uthmanic, trans, bn_muhi, bn_hoque, en_sahih FROM quran_verses WHERE sura_id = ? ORDER BY verse_id",
            arrayOf(suraId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Verse(
                        c.getInt(0), c.getInt(1), c.getInt(2), c.getInt(3),
                        c.getString(4) ?: "", c.getString(5) ?: "",
                        c.getString(6) ?: "", c.getString(7) ?: "",
                        c.getString(8) ?: "", c.getString(9) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun getVersesByPara(paraId: Int): List<Verse> {
        val list = mutableListOf<Verse>()
        openDb().rawQuery(
            "SELECT id, sura_id, verse_id, para_id, arabic_indopak, arabic_uthmanic, trans, bn_muhi, bn_hoque, en_sahih FROM quran_verses WHERE para_id = ? ORDER BY id",
            arrayOf(paraId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    Verse(
                        c.getInt(0), c.getInt(1), c.getInt(2), c.getInt(3),
                        c.getString(4) ?: "", c.getString(5) ?: "",
                        c.getString(6) ?: "", c.getString(7) ?: "",
                        c.getString(8) ?: "", c.getString(9) ?: ""
                    )
                )
            }
        }
        return list
    }

    fun getVerse(suraId: Int, verseId: Int): Verse? {
        openDb().rawQuery(
            "SELECT id, sura_id, verse_id, para_id, arabic_indopak, arabic_uthmanic, trans, bn_muhi, bn_hoque, en_sahih FROM quran_verses WHERE sura_id = ? AND verse_id = ?",
            arrayOf(suraId.toString(), verseId.toString())
        ).use { c ->
            if (c.moveToFirst()) {
                return Verse(
                    c.getInt(0), c.getInt(1), c.getInt(2), c.getInt(3),
                    c.getString(4) ?: "", c.getString(5) ?: "",
                    c.getString(6) ?: "", c.getString(7) ?: "",
                    c.getString(8) ?: "", c.getString(9) ?: ""
                )
            }
        }
        return null
    }

    fun getReciters(): List<Reciter> {
        val list = mutableListOf<Reciter>()
        openDb().rawQuery("SELECT id, key, title, folder, is_default FROM audio ORDER BY id", null).use { c ->
            while (c.moveToNext()) {
                list.add(Reciter(c.getInt(0), c.getString(1) ?: "", c.getString(2) ?: "", c.getString(3) ?: "", c.getInt(4) == 1))
            }
        }
        return list
    }

    fun getDivisions(): List<AreaItem> {
        val list = mutableListOf<AreaItem>()
        openDb().rawQuery("SELECT id, name, bn_name, lat, lon FROM divisions ORDER BY id", null).use { c ->
            while (c.moveToNext()) {
                list.add(AreaItem(c.getInt(0), 0, c.getString(1) ?: "", c.getString(2) ?: "", c.getDouble(3), c.getDouble(4)))
            }
        }
        return list
    }

    fun getDistricts(divisionId: Int): List<AreaItem> {
        val list = mutableListOf<AreaItem>()
        openDb().rawQuery(
            "SELECT id, division_id, name, bn_name, lat, lon FROM districts WHERE division_id = ? ORDER BY name",
            arrayOf(divisionId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                list.add(AreaItem(c.getInt(0), c.getInt(1), c.getString(2) ?: "", c.getString(3) ?: "", c.getDouble(4), c.getDouble(5)))
            }
        }
        return list
    }

    fun getUpazilas(districtId: Int): List<AreaItem> {
        val list = mutableListOf<AreaItem>()
        openDb().rawQuery(
            "SELECT id, district_id, name, bn_name, lat, lon FROM upazilas WHERE district_id = ? ORDER BY name",
            arrayOf(districtId.toString())
        ).use { c ->
            while (c.moveToNext()) {
                list.add(AreaItem(c.getInt(0), c.getInt(1), c.getString(2) ?: "", c.getString(3) ?: "", c.getDouble(4), c.getDouble(5)))
            }
        }
        return list
    }

    fun findNearestUpazila(lat: Double, lon: Double): Triple<AreaItem?, AreaItem?, AreaItem?> {
        var bestUpazila: AreaItem? = null
        var bestDist = Double.MAX_VALUE
        openDb().rawQuery("SELECT id, district_id, name, bn_name, lat, lon FROM upazilas", null).use { c ->
            while (c.moveToNext()) {
                val uLat = c.getDouble(4)
                val uLon = c.getDouble(5)
                if (uLat == 0.0 && uLon == 0.0) continue
                val d = haversine(lat, lon, uLat, uLon)
                if (d < bestDist) {
                    bestDist = d
                    bestUpazila = AreaItem(c.getInt(0), c.getInt(1), c.getString(2) ?: "", c.getString(3) ?: "", uLat, uLon)
                }
            }
        }
        val up = bestUpazila ?: return Triple(null, null, null)
        var distItem: AreaItem? = null
        openDb().rawQuery("SELECT id, division_id, name, bn_name, lat, lon FROM districts WHERE id = ?", arrayOf(up.parentId.toString())).use { c ->
            if (c.moveToFirst()) distItem = AreaItem(c.getInt(0), c.getInt(1), c.getString(2) ?: "", c.getString(3) ?: "", c.getDouble(4), c.getDouble(5))
        }
        var divItem: AreaItem? = null
        distItem?.let { d ->
            openDb().rawQuery("SELECT id, name, bn_name, lat, lon FROM divisions WHERE id = ?", arrayOf(d.parentId.toString())).use { c ->
                if (c.moveToFirst()) divItem = AreaItem(c.getInt(0), 0, c.getString(1) ?: "", c.getString(2) ?: "", c.getDouble(3), c.getDouble(4))
            }
        }
        return Triple(divItem, distItem, up)
    }

    private fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2.0)
        return 2 * r * asin(sqrt(a))
    }
}
