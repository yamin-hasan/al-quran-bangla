package com.alquran.bangla.apple.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.databinding.ActivityTasbihBinding
import com.alquran.bangla.apple.utils.FontHelper

class TasbihActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTasbihBinding
    private lateinit var prefs: PrefsManager
    private val dhikrs = listOf("সুবহানাল্লাহ", "আলহামদুলিল্লাহ", "আল্লাহু আকবার", "লা ইলাহা ইল্লাল্লাহ")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTasbihBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FontHelper.applyBanglaFont(this, binding.root)

        prefs = PrefsManager(this)
        updateCount()

        binding.btnBack.setOnClickListener { finish() }
        binding.tvTasbihCount.setOnClickListener {
            prefs.tasbihCount = prefs.tasbihCount + 1
            updateCount()
        }
        binding.btnResetTasbih.setOnClickListener {
            prefs.tasbihCount = 0
            updateCount()
        }
    }

    private fun updateCount() {
        val count = prefs.tasbihCount
        val isBn = prefs.language == "bn"
        binding.tvTasbihCount.text = FontHelper.toBanglaDigits(count.toString(), isBn)
        binding.tvDhikrLabel.text = dhikrs[(count / 33) % dhikrs.size]
    }
}
