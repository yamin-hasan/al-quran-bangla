package com.alquran.bangla.apple.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alquran.bangla.apple.R
import com.alquran.bangla.apple.data.Para
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.data.QuranDatabaseHelper
import com.alquran.bangla.apple.data.Surah
import com.alquran.bangla.apple.databinding.FragmentQuranBinding
import com.alquran.bangla.apple.databinding.ItemParaBinding
import com.alquran.bangla.apple.databinding.ItemSurahBinding
import com.alquran.bangla.apple.utils.AudioDownloadManager
import com.alquran.bangla.apple.utils.FontHelper

class QuranFragment : Fragment() {

    private var _binding: FragmentQuranBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: QuranDatabaseHelper
    private lateinit var prefs: PrefsManager
    private var showingSurah = true

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentQuranBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = QuranDatabaseHelper.getInstance(requireContext())
        prefs = PrefsManager(requireContext())
        FontHelper.applyBanglaFont(requireContext(), binding.root)

        binding.rvQuranList.layoutManager = LinearLayoutManager(requireContext())

        binding.btnTabSurah.setOnClickListener {
            showingSurah = true
            updateTabVisuals()
            loadList(binding.etSearch.text.toString())
        }
        binding.btnTabPara.setOnClickListener {
            showingSurah = false
            updateTabVisuals()
            loadList("")
        }
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (showingSurah) loadList(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        updateTabVisuals()
        loadList("")
    }

    override fun onResume() {
        super.onResume()
        loadList(binding.etSearch.text.toString())
    }

    private fun updateTabVisuals() {
        val white = ContextCompat.getColor(requireContext(), R.color.white)
        val gray = ContextCompat.getColor(requireContext(), R.color.text_secondary)
        if (showingSurah) {
            binding.btnTabSurah.setBackgroundResource(R.drawable.bg_pill_emerald)
            binding.btnTabSurah.setTextColor(white)
            binding.btnTabPara.background = null
            binding.btnTabPara.setTextColor(gray)
        } else {
            binding.btnTabPara.setBackgroundResource(R.drawable.bg_pill_emerald)
            binding.btnTabPara.setTextColor(white)
            binding.btnTabSurah.background = null
            binding.btnTabSurah.setTextColor(gray)
        }
    }

    private fun loadList(query: String) {
        val isBn = prefs.language == "bn"
        if (showingSurah) {
            val surahs = db.getSurahs(query)
            binding.rvQuranList.adapter = SurahAdapter(surahs, isBn) { surah ->
                startActivity(Intent(requireContext(), QuranReaderActivity::class.java).putExtra("sura_id", surah.id))
            }
        } else {
            val paras = db.getParas()
            binding.rvQuranList.adapter = ParaAdapter(paras, isBn) { para ->
                startActivity(Intent(requireContext(), QuranReaderActivity::class.java).putExtra("para_id", para.id))
            }
        }
    }

    inner class SurahAdapter(
        private val items: List<Surah>,
        private val isBn: Boolean,
        private val onClick: (Surah) -> Unit
    ) : RecyclerView.Adapter<SurahAdapter.VH>() {

        inner class VH(val b: ItemSurahBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemSurahBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            FontHelper.applyBanglaFont(parent.context, b.root)
            return VH(b)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val s = items[position]
            holder.b.tvSurahNum.text = FontHelper.toBanglaDigits(s.id.toString(), isBn)
            holder.b.tvSurahName.text = if (isBn) s.nameBn else s.nameEn
            val countStr = FontHelper.toBanglaDigits(s.totalVerses.toString(), isBn)
            holder.b.tvSurahMeta.text = "${s.place} • $countStr ${getString(R.string.ayahs_label)}"
            holder.b.tvSurahArabic.text = s.nameAr
            holder.b.tvSurahArabic.typeface = FontHelper.getArabicFont(requireContext(), prefs.arabicScript)

            val downloaded = AudioDownloadManager.isSurahDownloaded(requireContext(), prefs.reciterFolder, s.id, s.totalVerses)
            holder.b.ivDownloaded.visibility = if (downloaded) View.VISIBLE else View.GONE
            holder.b.root.setOnClickListener { onClick(s) }
        }
    }

    inner class ParaAdapter(
        private val items: List<Para>,
        private val isBn: Boolean,
        private val onClick: (Para) -> Unit
    ) : RecyclerView.Adapter<ParaAdapter.VH>() {

        inner class VH(val b: ItemParaBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemParaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            FontHelper.applyBanglaFont(parent.context, b.root)
            return VH(b)
        }

        override fun getItemCount() = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val p = items[position]
            holder.b.tvParaNum.text = FontHelper.toBanglaDigits(p.id.toString(), isBn)
            holder.b.tvParaName.text = if (isBn) p.nameBn else p.nameEn
            holder.b.tvParaArabic.text = p.nameAr
            holder.b.root.setOnClickListener { onClick(p) }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
