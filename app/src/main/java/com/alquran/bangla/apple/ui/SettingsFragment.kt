package com.alquran.bangla.apple.ui

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import com.alquran.bangla.apple.R
import com.alquran.bangla.apple.alarm.AdhanAlarmScheduler
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.data.QuranDatabaseHelper
import com.alquran.bangla.apple.databinding.FragmentSettingsBinding
import com.alquran.bangla.apple.utils.AudioDownloadManager
import com.alquran.bangla.apple.utils.FontHelper

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PrefsManager
    private lateinit var db: QuranDatabaseHelper

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PrefsManager(requireContext())
        db = QuranDatabaseHelper.getInstance(requireContext())
        FontHelper.applyBanglaFont(requireContext(), binding.root)

        bindValues()
        setupListeners()
    }

    private fun bindValues() {
        val isBn = prefs.language == "bn"
        val white = ContextCompat.getColor(requireContext(), R.color.white)
        val gray = ContextCompat.getColor(requireContext(), R.color.text_secondary)

        if (isBn) {
            binding.btnLangBn.setBackgroundResource(R.drawable.bg_pill_emerald)
            binding.btnLangBn.setTextColor(white)
            binding.btnLangEn.background = null
            binding.btnLangEn.setTextColor(gray)
        } else {
            binding.btnLangEn.setBackgroundResource(R.drawable.bg_pill_emerald)
            binding.btnLangEn.setTextColor(white)
            binding.btnLangBn.background = null
            binding.btnLangBn.setTextColor(gray)
        }

        binding.tvCurrentArea.text = if (isBn) prefs.areaNameBn else prefs.areaNameEn
        binding.tvMadhabValue.text = getString(if (prefs.madhab == "shafi") R.string.madhab_shafi else R.string.madhab_hanafi)
        binding.tvHijriOffset.text = FontHelper.toBanglaDigits(prefs.hijriOffset.toString(), isBn)

        binding.swAdhanMaster.isChecked = prefs.adhanMaster
        binding.swAdhanFajr.isChecked = prefs.isPrayerAdhanEnabled("fajr")
        binding.swAdhanZuhr.isChecked = prefs.isPrayerAdhanEnabled("zuhr")
        binding.swAdhanAsr.isChecked = prefs.isPrayerAdhanEnabled("asr")
        binding.swAdhanMaghrib.isChecked = prefs.isPrayerAdhanEnabled("maghrib")
        binding.swAdhanIsha.isChecked = prefs.isPrayerAdhanEnabled("isha")

        binding.tvScriptValue.text = getString(if (prefs.arabicScript == "uthmanic") R.string.script_uthmanic else R.string.script_indopak)
        binding.tvThemeValue.text = when (prefs.readingTheme) {
            "sepia" -> getString(R.string.theme_sepia)
            "dark" -> getString(R.string.theme_dark)
            else -> getString(R.string.theme_light)
        }
        binding.seekFontSize.progress = prefs.fontSizeOffset
        binding.swPronunciation.isChecked = prefs.showPronunciation
        binding.tvTranslationValue.text = getString(if (prefs.translationKey == "bn_hoque") R.string.trans_hoque else R.string.trans_muhi)
        binding.swKeepScreenOn.isChecked = prefs.keepScreenOn

        binding.tvReciterValue.text = prefs.reciterTitle
        val mb = AudioDownloadManager.getDownloadedSizeBytes(requireContext()) / (1024.0 * 1024.0)
        binding.tvAudioSize.text = String.format("%.1f MB • %s", mb, getString(R.string.clear_audio))
    }

    private fun setupListeners() {
        binding.btnLangBn.setOnClickListener { switchLanguage("bn") }
        binding.btnLangEn.setOnClickListener { switchLanguage("en") }

        binding.rowChangeArea.setOnClickListener {
            startActivity(Intent(requireContext(), OnboardingActivity::class.java).putExtra("force_setup", true))
        }

        binding.rowMadhab.setOnClickListener {
            prefs.madhab = if (prefs.madhab == "hanafi") "shafi" else "hanafi"
            AdhanAlarmScheduler.scheduleAll(requireContext())
            bindValues()
        }

        binding.btnHijriMinus.setOnClickListener {
            prefs.hijriOffset = prefs.hijriOffset - 1
            bindValues()
        }
        binding.btnHijriPlus.setOnClickListener {
            prefs.hijriOffset = prefs.hijriOffset + 1
            bindValues()
        }

        binding.swAdhanMaster.setOnCheckedChangeListener { _, checked ->
            prefs.adhanMaster = checked
            AdhanAlarmScheduler.scheduleAll(requireContext())
        }
        binding.swAdhanFajr.setOnCheckedChangeListener { _, c -> prefs.setPrayerAdhanEnabled("fajr", c); AdhanAlarmScheduler.scheduleAll(requireContext()) }
        binding.swAdhanZuhr.setOnCheckedChangeListener { _, c -> prefs.setPrayerAdhanEnabled("zuhr", c); AdhanAlarmScheduler.scheduleAll(requireContext()) }
        binding.swAdhanAsr.setOnCheckedChangeListener { _, c -> prefs.setPrayerAdhanEnabled("asr", c); AdhanAlarmScheduler.scheduleAll(requireContext()) }
        binding.swAdhanMaghrib.setOnCheckedChangeListener { _, c -> prefs.setPrayerAdhanEnabled("maghrib", c); AdhanAlarmScheduler.scheduleAll(requireContext()) }
        binding.swAdhanIsha.setOnCheckedChangeListener { _, c -> prefs.setPrayerAdhanEnabled("isha", c); AdhanAlarmScheduler.scheduleAll(requireContext()) }

        binding.rowArabicScript.setOnClickListener {
            prefs.arabicScript = if (prefs.arabicScript == "indopak") "uthmanic" else "indopak"
            bindValues()
        }

        binding.rowTheme.setOnClickListener {
            prefs.readingTheme = when (prefs.readingTheme) {
                "light" -> "sepia"
                "sepia" -> "dark"
                else -> "light"
            }
            bindValues()
        }

        binding.seekFontSize.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) prefs.fontSizeOffset = progress
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        binding.swPronunciation.setOnCheckedChangeListener { _, c -> prefs.showPronunciation = c }
        binding.rowTranslation.setOnClickListener {
            prefs.translationKey = if (prefs.translationKey == "bn_muhi") "bn_hoque" else "bn_muhi"
            bindValues()
        }
        binding.swKeepScreenOn.setOnCheckedChangeListener { _, c -> prefs.keepScreenOn = c }

        binding.rowReciter.setOnClickListener {
            val reciters = db.getReciters()
            val titles = reciters.map { it.title }.toTypedArray()
            AlertDialog.Builder(requireContext())
                .setTitle(R.string.setting_reciter)
                .setItems(titles) { _, which ->
                    val r = reciters[which]
                    prefs.reciterFolder = r.folder
                    prefs.reciterTitle = r.title
                    bindValues()
                }.show()
        }

        binding.rowClearAudio.setOnClickListener {
            AudioDownloadManager.clearAllAudio(requireContext())
            Toast.makeText(requireContext(), getString(R.string.audio_cleared), Toast.LENGTH_SHORT).show()
            bindValues()
        }
    }

    private fun switchLanguage(lang: String) {
        if (prefs.language == lang) return
        prefs.language = lang
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(lang))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
