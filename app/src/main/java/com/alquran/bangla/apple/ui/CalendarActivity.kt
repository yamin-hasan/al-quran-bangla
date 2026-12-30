package com.alquran.bangla.apple.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alquran.bangla.apple.R
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.databinding.ActivityCalendarBinding
import com.alquran.bangla.apple.databinding.ItemCalendarDayBinding
import com.alquran.bangla.apple.utils.FontHelper
import com.alquran.bangla.apple.utils.PrayerTimeHelper
import java.text.SimpleDateFormat
import java.util.*

class CalendarActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityCalendarBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FontHelper.applyBanglaFont(this, binding.root)
        binding.btnBack.setOnClickListener { finish() }

        val prefs = PrefsManager(this)
        val isBn = prefs.language == "bn"
        val sdf = SimpleDateFormat("dd MMM yyyy (EEE)", Locale.ENGLISH)

        val rows = mutableListOf<Pair<String, String>>()
        val cal = Calendar.getInstance()
        for (i in 0 until 30) {
            val d = cal.time
            val pt = PrayerTimeHelper.calculate(prefs.latitude, prefs.longitude, prefs.madhab, d)
            val dateStr = FontHelper.toBanglaDigits(sdf.format(d), isBn)
            val times = "${getString(R.string.prayer_sahri)}: ${PrayerTimeHelper.formatTime(pt.sahriEnd, isBn)} | " +
                "${getString(R.string.prayer_fajr)}: ${PrayerTimeHelper.formatTime(pt.fajr, isBn)} | " +
                "${getString(R.string.prayer_maghrib)}: ${PrayerTimeHelper.formatTime(pt.maghrib, isBn)}"
            rows.add(dateStr to times)
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        binding.rvCalendar.layoutManager = LinearLayoutManager(this)
        binding.rvCalendar.adapter = object : RecyclerView.Adapter<CalVH>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalVH {
                val b = ItemCalendarDayBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                FontHelper.applyBanglaFont(parent.context, b.root)
                return CalVH(b)
            }
            override fun getItemCount() = rows.size
            override fun onBindViewHolder(holder: CalVH, position: Int) {
                holder.b.tvCalDate.text = rows[position].first
                holder.b.tvCalTimes.text = rows[position].second
            }
        }
    }

    class CalVH(val b: ItemCalendarDayBinding) : RecyclerView.ViewHolder(b.root)
}
