package com.alquran.bangla.apple.utils

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object AudioDownloadManager {

    fun getAyahFile(context: Context, reciterFolder: String, suraId: Int, verseId: Int): File {
        val s = String.format("%03d", suraId)
        val v = String.format("%03d", verseId)
        val dir = File(context.filesDir, "audio/$reciterFolder/$s")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, "$s$v.mp3")
    }

    fun getAyahUrl(reciterFolder: String, suraId: Int, verseId: Int): String {
        val s = String.format("%03d", suraId)
        val v = String.format("%03d", verseId)
        return "https://everyayah.com/data/$reciterFolder/$s$v.mp3"
    }

    fun isSurahDownloaded(context: Context, reciterFolder: String, suraId: Int, totalVerses: Int): Boolean {
        if (totalVerses <= 0) return false
        val first = getAyahFile(context, reciterFolder, suraId, 1)
        val last = getAyahFile(context, reciterFolder, suraId, totalVerses)
        return first.exists() && first.length() > 100 && last.exists() && last.length() > 100
    }

    suspend fun downloadSurah(
        context: Context,
        reciterFolder: String,
        suraId: Int,
        totalVerses: Int,
        onProgress: (Int, Int) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            for (v in 1..totalVerses) {
                val outFile = getAyahFile(context, reciterFolder, suraId, v)
                if (!outFile.exists() || outFile.length() < 100) {
                    val url = URL(getAyahUrl(reciterFolder, suraId, v))
                    val conn = url.openConnection() as HttpURLConnection
                    conn.connectTimeout = 10000
                    conn.readTimeout = 15000
                    conn.connect()
                    if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                        conn.disconnect()
                        return@withContext false
                    }
                    conn.inputStream.use { input ->
                        FileOutputStream(outFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    conn.disconnect()
                }
                withContext(Dispatchers.Main) { onProgress(v, totalVerses) }
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getDownloadedSizeBytes(context: Context): Long {
        val root = File(context.filesDir, "audio")
        if (!root.exists()) return 0L
        return root.walkTopDown().filter { it.isFile }.map { it.length() }.sum()
    }

    fun clearAllAudio(context: Context) {
        File(context.filesDir, "audio").deleteRecursively()
    }
}
