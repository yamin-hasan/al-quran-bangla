package com.alquran.bangla.apple.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alquran.bangla.apple.databinding.ActivityDuaBinding
import com.alquran.bangla.apple.databinding.ItemDuaBinding
import com.alquran.bangla.apple.utils.FontHelper

class DuaActivity : AppCompatActivity() {

    data class DuaItem(val title: String, val arabic: String, val meaning: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityDuaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FontHelper.applyBanglaFont(this, binding.root)
        binding.btnBack.setOnClickListener { finish() }

        val duas = listOf(
            DuaItem("ঘুমানোর দোয়া", "اللَّهُمَّ بِاسْمِكَ أَمُوتُ وَأَحْيَا", "হে আল্লাহ! আপনার নামে আমি মৃত্যুবরণ করছি এবং আপনার নামেই জীবিত হবো।"),
            DuaItem("ঘুম থেকে ওঠার দোয়া", "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ", "সকল প্রশংসা আল্লাহর জন্য, যিনি আমাদের মৃত্যু দেওয়ার পর আবার জীবিত করেছেন এবং তাঁর কাছেই ফিরে যেতে হবে।"),
            DuaItem("খাওয়ার শুরুর দোয়া", "بِسْمِ اللَّهِ وَعَلَى بَرَكَةِ اللَّهِ", "আল্লাহর নামে এবং আল্লাহর বরকতের সাথে শুরু করছি।"),
            DuaItem("দুনিয়া ও আখিরাতের কল্যাণের দোয়া", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "হে আমাদের রব! আমাদের দুনিয়াতে কল্যাণ দিন, আখিরাতেও কল্যাণ দিন এবং জাহান্নামের শাস্তি থেকে রক্ষা করুন।"),
            DuaItem("পিতা-মাতার জন্য দোয়া", "رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا", "হে আমার রব! তাদের উভয়ের প্রতি রহম করুন, যেভাবে তাঁরা আমাকে শৈশবে লালন-পালন করেছেন।")
        )

        binding.rvDuas.layoutManager = LinearLayoutManager(this)
        binding.rvDuas.adapter = object : RecyclerView.Adapter<DuaVH>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DuaVH {
                val b = ItemDuaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                FontHelper.applyBanglaFont(parent.context, b.root)
                return DuaVH(b)
            }
            override fun getItemCount() = duas.size
            override fun onBindViewHolder(holder: DuaVH, position: Int) {
                val d = duas[position]
                holder.b.tvDuaTitle.text = d.title
                holder.b.tvDuaArabic.text = d.arabic
                holder.b.tvDuaMeaning.text = d.meaning
            }
        }
    }

    class DuaVH(val b: ItemDuaBinding) : RecyclerView.ViewHolder(b.root)
}
