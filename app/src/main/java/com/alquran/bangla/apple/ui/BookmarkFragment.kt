package com.alquran.bangla.apple.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alquran.bangla.apple.R
import com.alquran.bangla.apple.data.BookmarkEntry
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.data.QuranDatabaseHelper
import com.alquran.bangla.apple.databinding.FragmentBookmarkBinding
import com.alquran.bangla.apple.databinding.ItemBookmarkBinding
import com.alquran.bangla.apple.utils.FontHelper

class BookmarkFragment : Fragment() {

    private var _binding: FragmentBookmarkBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PrefsManager
    private lateinit var db: QuranDatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookmarkBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PrefsManager(requireContext())
        db = QuranDatabaseHelper.getInstance(requireContext())
        FontHelper.applyBanglaFont(requireContext(), binding.root)

        binding.rvBookmarks.layoutManager = LinearLayoutManager(requireContext())
        binding.cardBookmarkLastRead.setOnClickListener {
            startActivity(
                Intent(requireContext(), QuranReaderActivity::class.java)
                    .putExtra("sura_id", prefs.lastReadSurahId)
                    .putExtra("scroll_verse", prefs.lastReadVerseId)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        loadBookmarks()
    }

    private fun loadBookmarks() {
        val isBn = prefs.language == "bn"
        val verseStr = FontHelper.toBanglaDigits(prefs.lastReadVerseId.toString(), isBn)
        binding.tvBookmarkLastRead.text = "${prefs.lastReadSurahName} • ${getString(R.string.ayah_label)} $verseStr"

        val keys = prefs.getBookmarkKeys().sorted()
        val entries = keys.mapNotNull { key ->
            val parts = key.split(":")
            if (parts.size != 2) return@mapNotNull null
            val sId = parts[0].toIntOrNull() ?: return@mapNotNull null
            val vId = parts[1].toIntOrNull() ?: return@mapNotNull null
            val surah = db.getSurahById(sId)
            val verse = db.getVerse(sId, vId)
            val name = if (isBn) surah?.nameBn ?: "সূরা $sId" else surah?.nameEn ?: "Surah $sId"
            BookmarkEntry(sId, vId, name, verse?.arabicIndopak ?: "")
        }

        binding.tvEmptyBookmarks.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
        binding.rvBookmarks.adapter = object : RecyclerView.Adapter<BookmarkVH>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookmarkVH {
                val b = ItemBookmarkBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                FontHelper.applyBanglaFont(parent.context, b.root)
                return BookmarkVH(b)
            }
            override fun getItemCount() = entries.size
            override fun onBindViewHolder(holder: BookmarkVH, position: Int) {
                val item = entries[position]
                val vNum = FontHelper.toBanglaDigits(item.verseId.toString(), isBn)
                holder.b.tvBookmarkTitle.text = "${item.suraName} • ${getString(R.string.ayah_label)} $vNum"
                holder.b.tvBookmarkArabic.text = item.arabicSnippet
                holder.b.root.setOnClickListener {
                    startActivity(
                        Intent(requireContext(), QuranReaderActivity::class.java)
                            .putExtra("sura_id", item.suraId)
                            .putExtra("scroll_verse", item.verseId)
                    )
                }
                holder.b.btnRemoveBookmark.setOnClickListener {
                    prefs.toggleBookmark(item.suraId, item.verseId)
                    loadBookmarks()
                }
            }
        }
    }

    class BookmarkVH(val b: ItemBookmarkBinding) : RecyclerView.ViewHolder(b.root)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
