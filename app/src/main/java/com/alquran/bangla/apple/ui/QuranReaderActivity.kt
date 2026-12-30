package com.alquran.bangla.apple.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alquran.bangla.apple.R
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.data.QuranDatabaseHelper
import com.alquran.bangla.apple.data.Surah
import com.alquran.bangla.apple.data.Verse
import com.alquran.bangla.apple.databinding.ActivityQuranReaderBinding
import com.alquran.bangla.apple.databinding.ItemAyahBinding
import com.alquran.bangla.apple.utils.AudioDownloadManager
import com.alquran.bangla.apple.utils.FontHelper
import kotlinx.coroutines.*

class QuranReaderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuranReaderBinding
    private lateinit var prefs: PrefsManager
    private lateinit var db: QuranDatabaseHelper
    private lateinit var layoutManager: LinearLayoutManager
    private lateinit var adapter: VerseAdapter

    private var surah: Surah? = null
    private var verses: List<Verse> = emptyList()
    private var mediaPlayer: MediaPlayer? = null
    private var playingIndex = -1
    private var currentRepeat = 0
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuranReaderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PrefsManager(this)
        db = QuranDatabaseHelper.getInstance(this)
        FontHelper.applyBanglaFont(this, binding.root)

        if (prefs.keepScreenOn) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        applyReadingTheme()

        val suraId = intent.getIntExtra("sura_id", 0)
        val paraId = intent.getIntExtra("para_id", 0)
        val scrollVerse = intent.getIntExtra("scroll_verse", 1)
        val isBn = prefs.language == "bn"

        if (suraId > 0) {
            surah = db.getSurahById(suraId)
            verses = db.getVersesBySurah(suraId)
            surah?.let { s ->
                binding.tvReaderTitle.text = if (isBn) s.nameBn else s.nameEn
                val cnt = FontHelper.toBanglaDigits(s.totalVerses.toString(), isBn)
                binding.tvReaderSubtitle.text = "${s.place} • $cnt ${getString(R.string.ayahs_label)}"
                prefs.lastReadSurahId = s.id
                prefs.lastReadSurahName = if (isBn) s.nameBn else s.nameEn
            }
        } else if (paraId > 0) {
            verses = db.getVersesByPara(paraId)
            binding.tvReaderTitle.text = "${getString(R.string.tab_para)} ${FontHelper.toBanglaDigits(paraId.toString(), isBn)}"
            binding.btnDownloadSurah.visibility = View.GONE
        }

        binding.tvReciterName.text = prefs.reciterTitle
        layoutManager = LinearLayoutManager(this)
        binding.rvVerses.layoutManager = layoutManager
        adapter = VerseAdapter(verses)
        binding.rvVerses.adapter = adapter

        if (scrollVerse > 1) {
            val idx = verses.indexOfFirst { it.verseId == scrollVerse }
            if (idx >= 0) binding.rvVerses.scrollToPosition(idx)
        }

        binding.btnBack.setOnClickListener { finish() }
        binding.btnDownloadSurah.setOnClickListener { startSurahDownload() }
        binding.btnPlayPause.setOnClickListener { togglePlayPause() }
        binding.btnNextAyah.setOnClickListener { if (playingIndex + 1 < verses.size) playAyahAt(playingIndex + 1) }
        binding.btnPrevAyah.setOnClickListener { if (playingIndex - 1 >= 0) playAyahAt(playingIndex - 1) }
        binding.btnRepeat.setOnClickListener {
            val nextRep = when (prefs.repeatCount) {
                1 -> 2
                2 -> 3
                else -> 1
            }
            prefs.repeatCount = nextRep
            Toast.makeText(this, "${getString(R.string.setting_repeat)}: ${nextRep}x", Toast.LENGTH_SHORT).show()
        }
    }

    private fun applyReadingTheme() {
        val bgRes = when (prefs.readingTheme) {
            "sepia" -> R.color.sepia_bg
            "dark" -> R.color.dark_bg
            else -> R.color.bg_screen
        }
        binding.readerRoot.setBackgroundColor(ContextCompat.getColor(this, bgRes))
    }

    private fun startSurahDownload() {
        val s = surah ?: return
        binding.downloadProgress.visibility = View.VISIBLE
        binding.downloadProgress.max = s.totalVerses
        scope.launch {
            val ok = AudioDownloadManager.downloadSurah(this@QuranReaderActivity, prefs.reciterFolder, s.id, s.totalVerses) { done, total ->
                binding.downloadProgress.progress = done
                binding.tvPlayingAyah.text = getString(R.string.downloading_surah, done, total)
            }
            binding.downloadProgress.visibility = View.GONE
            Toast.makeText(
                this@QuranReaderActivity,
                getString(if (ok) R.string.download_complete else R.string.download_failed),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp != null && mp.isPlaying) {
            mp.pause()
            binding.btnPlayPause.setImageResource(R.drawable.ic_play)
        } else if (mp != null && playingIndex >= 0) {
            mp.start()
            binding.btnPlayPause.setImageResource(R.drawable.ic_pause)
        } else if (verses.isNotEmpty()) {
            playAyahAt(if (playingIndex >= 0) playingIndex else 0)
        }
    }

    private fun playAyahAt(index: Int) {
        if (index !in verses.indices) return
        val oldIndex = playingIndex
        playingIndex = index
        currentRepeat = 1
        if (oldIndex >= 0) adapter.notifyItemChanged(oldIndex)
        adapter.notifyItemChanged(playingIndex)
        binding.rvVerses.smoothScrollToPosition(playingIndex)

        val v = verses[index]
        val isBn = prefs.language == "bn"
        binding.tvPlayingAyah.text = "${getString(R.string.ayah_label)} ${FontHelper.toBanglaDigits(v.verseId.toString(), isBn)}"
        prefs.lastReadSurahId = v.suraId
        prefs.lastReadVerseId = v.verseId

        releasePlayer()
        val localFile = AudioDownloadManager.getAyahFile(this, prefs.reciterFolder, v.suraId, v.verseId)
        val source = if (localFile.exists() && localFile.length() > 100) {
            localFile.absolutePath
        } else {
            AudioDownloadManager.getAyahUrl(prefs.reciterFolder, v.suraId, v.verseId)
        }

        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(source)
                setOnPreparedListener {
                    it.start()
                    binding.btnPlayPause.setImageResource(R.drawable.ic_pause)
                }
                setOnCompletionListener {
                    if (currentRepeat < prefs.repeatCount) {
                        currentRepeat++
                        it.seekTo(0)
                        it.start()
                    } else if (playingIndex + 1 < verses.size) {
                        playAyahAt(playingIndex + 1)
                    } else {
                        binding.btnPlayPause.setImageResource(R.drawable.ic_play)
                    }
                }
                setOnErrorListener { _, _, _ ->
                    binding.btnPlayPause.setImageResource(R.drawable.ic_play)
                    Toast.makeText(this@QuranReaderActivity, getString(R.string.download_failed), Toast.LENGTH_SHORT).show()
                    true
                }
                prepareAsync()
            }
        } catch (_: Exception) {
            binding.btnPlayPause.setImageResource(R.drawable.ic_play)
        }
    }

    private fun releasePlayer() {
        mediaPlayer?.let {
            try { it.stop() } catch (_: Exception) {}
            it.release()
        }
        mediaPlayer = null
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
        releasePlayer()
    }

    inner class VerseAdapter(private val list: List<Verse>) : RecyclerView.Adapter<VerseAdapter.VH>() {

        inner class VH(val b: ItemAyahBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemAyahBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            FontHelper.applyBanglaFont(parent.context, b.root)
            return VH(b)
        }

        override fun getItemCount() = list.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val v = list[position]
            val isBn = prefs.language == "bn"
            val isPlaying = position == playingIndex

            val badge = FontHelper.toBanglaDigits("${v.suraId}:${v.verseId}", isBn)
            holder.b.tvAyahBadge.text = badge

            val arabicText = if (prefs.arabicScript == "uthmanic") v.arabicUthmanic else v.arabicIndopak
            holder.b.tvArabic.text = arabicText
            holder.b.tvArabic.typeface = FontHelper.getArabicFont(this@QuranReaderActivity, prefs.arabicScript)
            holder.b.tvArabic.textSize = (20 + prefs.fontSizeOffset).toFloat()

            holder.b.tvPronunciation.visibility = if (prefs.showPronunciation) View.VISIBLE else View.GONE
            holder.b.tvPronunciation.text = v.trans
            holder.b.tvPronunciation.textSize = (12 + prefs.fontSizeOffset / 2).toFloat()

            val transText = when {
                !isBn -> v.enSahih
                prefs.translationKey == "bn_hoque" -> v.bnHoque
                else -> v.bnMuhi
            }
            holder.b.tvTranslation.text = transText
            holder.b.tvTranslation.textSize = (13 + prefs.fontSizeOffset / 2).toFloat()

            // Theme + Active Ayah Highlight
            val theme = prefs.readingTheme
            if (isPlaying) {
                if (theme == "dark") {
                    holder.b.ayahCard.setBackgroundColor(ContextCompat.getColor(this@QuranReaderActivity, R.color.dark_highlight))
                } else {
                    holder.b.ayahCard.setBackgroundResource(R.drawable.bg_card_highlight)
                }
            } else {
                when (theme) {
                    "sepia" -> holder.b.ayahCard.setBackgroundColor(ContextCompat.getColor(this@QuranReaderActivity, R.color.sepia_card))
                    "dark" -> holder.b.ayahCard.setBackgroundColor(ContextCompat.getColor(this@QuranReaderActivity, R.color.dark_card))
                    else -> holder.b.ayahCard.setBackgroundResource(R.drawable.bg_card_apple)
                }
            }

            val textColor = when (theme) {
                "sepia" -> ContextCompat.getColor(this@QuranReaderActivity, R.color.sepia_text)
                "dark" -> ContextCompat.getColor(this@QuranReaderActivity, R.color.dark_text)
                else -> ContextCompat.getColor(this@QuranReaderActivity, R.color.text_primary)
            }
            holder.b.tvArabic.setTextColor(textColor)
            holder.b.tvTranslation.setTextColor(textColor)

            holder.b.btnAyahPlay.setImageResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
            holder.b.btnAyahPlay.setOnClickListener { playAyahAt(position) }

            val bookmarked = prefs.isBookmarked(v.suraId, v.verseId)
            holder.b.btnAyahBookmark.setImageResource(if (bookmarked) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark)
            holder.b.btnAyahBookmark.setOnClickListener {
                val added = prefs.toggleBookmark(v.suraId, v.verseId)
                holder.b.btnAyahBookmark.setImageResource(if (added) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark)
            }

            holder.b.btnAyahShare.setOnClickListener {
                val clip = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clip.setPrimaryClip(ClipData.newPlainText("Ayah", "$arabicText\n\n$transText"))
                Toast.makeText(this@QuranReaderActivity, getString(R.string.copied_ayah), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
