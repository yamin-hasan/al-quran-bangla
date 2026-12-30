package com.alquran.bangla.apple.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.alquran.bangla.apple.R
import com.alquran.bangla.apple.alarm.AdhanAlarmScheduler
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.databinding.FragmentHomeBinding
import com.alquran.bangla.apple.databinding.ItemPrayerRowBinding
import com.alquran.bangla.apple.utils.DayPrayers
import com.alquran.bangla.apple.utils.FontHelper
import com.alquran.bangla.apple.utils.PrayerTimeHelper
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PrefsManager
    private var dayPrayers: DayPrayers? = null
    private val handler = Handler(Looper.getMainLooper())

    private val ticker = object : Runnable {
        override fun run() {
            updateCountdown()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        prefs = PrefsManager(requireContext())
        FontHelper.applyBanglaFont(requireContext(), binding.root)

        binding.btnQuickQibla.setOnClickListener { startActivity(Intent(requireContext(), QiblaActivity::class.java)) }
        binding.btnQuickTasbih.setOnClickListener { startActivity(Intent(requireContext(), TasbihActivity::class.java)) }
        binding.btnQuickDua.setOnClickListener { startActivity(Intent(requireContext(), DuaActivity::class.java)) }
        binding.btnQuickCalendar.setOnClickListener { startActivity(Intent(requireContext(), CalendarActivity::class.java)) }
        binding.tvLocationPill.setOnClickListener {
            startActivity(Intent(requireContext(), OnboardingActivity::class.java).putExtra("force_setup", true))
        }
        binding.cardLastRead.setOnClickListener {
            val intent = Intent(requireContext(), QuranReaderActivity::class.java).apply {
                putExtra("sura_id", prefs.lastReadSurahId)
                putExtra("scroll_verse", prefs.lastReadVerseId)
            }
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshUi()
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    private fun refreshUi() {
        val isBn = prefs.language == "bn"
        binding.tvLocationPill.text = if (isBn) prefs.areaNameBn else prefs.areaNameEn
        binding.tvHijriPill.text = PrayerTimeHelper.getOfflineHijriDate(prefs.hijriOffset, isBn)

        val pt = PrayerTimeHelper.calculate(prefs.latitude, prefs.longitude, prefs.madhab)
        dayPrayers = pt

        binding.tvSunrise.text = "${getString(R.string.sunrise)} ${PrayerTimeHelper.formatTime(pt.sunrise, isBn)}"
        binding.tvSunset.text = "${getString(R.string.sunset)} ${PrayerTimeHelper.formatTime(pt.sunset, isBn)}"

        val verseStr = FontHelper.toBanglaDigits(prefs.lastReadVerseId.toString(), isBn)
        binding.tvLastReadInfo.text = "${prefs.lastReadSurahName} • ${getString(R.string.ayah_label)} $verseStr"

        renderPrayerRows(pt, isBn)
        updateCountdown()
    }

    private fun renderPrayerRows(pt: DayPrayers, isBn: Boolean) {
        binding.prayerTimesContainer.removeAllViews()
        val now = System.currentTimeMillis()

        data class RowDef(val key: String?, val label: String, val time: Date)
        val rows = listOf(
            RowDef(null, getString(R.string.prayer_sahri), pt.sahriEnd),
            RowDef("fajr", getString(R.string.prayer_fajr), pt.fajr),
            RowDef(null, getString(R.string.prayer_ishraq), pt.ishraq),
            RowDef(null, getString(R.string.prayer_diprohor), pt.diprohor),
            RowDef("zuhr", getString(R.string.prayer_zuhr), pt.zuhr),
            RowDef("asr", getString(R.string.prayer_asr), pt.asr),
            RowDef("maghrib", getString(R.string.prayer_maghrib), pt.maghrib),
            RowDef("isha", getString(R.string.prayer_isha), pt.isha)
        )

        val nextIdx = rows.indexOfFirst { it.time.time > now }

        rows.forEachIndexed { idx, row ->
            val rb = ItemPrayerRowBinding.inflate(layoutInflater, binding.prayerTimesContainer, false)
            FontHelper.applyBanglaFont(requireContext(), rb.root)
            rb.tvPrayerName.text = row.label
            rb.tvPrayerTime.text = PrayerTimeHelper.formatTime(row.time, isBn)

            if (idx == nextIdx) {
                rb.rowRoot.setBackgroundResource(R.drawable.bg_pill_emerald)
                rb.tvPrayerName.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                rb.tvPrayerTime.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            }

            if (row.key != null) {
                val enabled = prefs.isPrayerAdhanEnabled(row.key)
                rb.ivBell.setImageResource(if (enabled) R.drawable.ic_bell else R.drawable.ic_bell_off)
                rb.ivBell.setOnClickListener {
                    val newState = !prefs.isPrayerAdhanEnabled(row.key)
                    prefs.setPrayerAdhanEnabled(row.key, newState)
                    rb.ivBell.setImageResource(if (newState) R.drawable.ic_bell else R.drawable.ic_bell_off)
                    AdhanAlarmScheduler.scheduleAll(requireContext())
                }
            } else {
                rb.ivBell.visibility = View.INVISIBLE
            }
            binding.prayerTimesContainer.addView(rb.root)
        }
    }

    private fun updateCountdown() {
        val pt = dayPrayers ?: return
        val isBn = prefs.language == "bn"
        val now = System.currentTimeMillis()
        val list = listOf(
            getString(R.string.prayer_fajr) to pt.fajr.time,
            getString(R.string.prayer_zuhr) to pt.zuhr.time,
            getString(R.string.prayer_asr) to pt.asr.time,
            getString(R.string.prayer_maghrib) to pt.maghrib.time,
            getString(R.string.prayer_isha) to pt.isha.time
        )
        val next = list.firstOrNull { it.second > now }
            ?: (getString(R.string.prayer_fajr) to (pt.fajr.time + 24 * 60 * 60 * 1000L))

        val diffSec = ((next.second - now) / 1000L).coerceAtLeast(0L)
        val h = diffSec / 3600
        val m = (diffSec % 3600) / 60
        val s = diffSec % 60
        val formatted = String.format("%02d:%02d:%02d", h, m, s)

        binding.tvNextPrayerLabel.text = getString(R.string.time_remaining, next.first)
        binding.tvCountdown.text = FontHelper.toBanglaDigits(formatted, isBn)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
