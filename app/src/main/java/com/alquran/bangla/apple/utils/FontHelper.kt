package com.alquran.bangla.apple.utils

import android.content.Context
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.alquran.bangla.apple.R

object FontHelper {
    private var banglaRegular: Typeface? = null
    private var banglaSemiBold: Typeface? = null

    fun getBanglaRegular(context: Context): Typeface {
        banglaRegular?.let { return it }
        return try {
            Typeface.createFromAsset(context.assets, "fonts/BalooDa2-Regular.ttf").also { banglaRegular = it }
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
    }

    fun getBanglaSemiBold(context: Context): Typeface {
        banglaSemiBold?.let { return it }
        return try {
            Typeface.createFromAsset(context.assets, "fonts/BalooDa2-SemiBold.ttf").also { banglaSemiBold = it }
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }
    }

    fun getArabicFont(context: Context, script: String): Typeface? {
        val resId = if (script == "uthmanic") R.font.arabic_uthmanic else R.font.arabic_indopak
        return try {
            ResourcesCompat.getFont(context, resId)
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
    }

    fun applyBanglaFont(context: Context, root: View) {
        if (root is TextView) {
            val isBold = root.typeface?.isBold == true
            root.typeface = if (isBold) getBanglaSemiBold(context) else getBanglaRegular(context)
        } else if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                applyBanglaFont(context, root.getChildAt(i))
            }
        }
    }

    fun toBanglaDigits(input: String, isBangla: Boolean): String {
        if (!isBangla) return input
        val en = charArrayOf('0', '1', '2', '3', '4', '5', '6', '7', '8', '9')
        val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = en.indexOf(ch)
            sb.append(if (idx >= 0) bn[idx] else ch)
        }
        return sb.toString()
    }
}
