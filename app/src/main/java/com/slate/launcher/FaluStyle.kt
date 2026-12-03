package com.slate.launcher

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan

/**
 * LauncherFalu styling helpers for app names on the home screen.
 */
object FaluStyle {

    /** Social apps: package name → brand colour (slightly brightened to read well on black). */
    private val socialColors: Map<String, Int> = mapOf(
        "com.google.android.youtube" to Color.parseColor("#FF3B3B"),
        "com.facebook.katana"        to Color.parseColor("#3B8CFF"),
        "com.facebook.lite"          to Color.parseColor("#3B8CFF"),
        "com.facebook.orca"          to Color.parseColor("#4AA8FF"), // Messenger
        "com.instagram.android"      to Color.parseColor("#F25AA0"),
        "com.zhiliaoapp.musically"   to Color.parseColor("#2EF0E6"), // TikTok
        "com.ss.android.ugc.trill"   to Color.parseColor("#2EF0E6"), // TikTok (Asia)
        "org.telegram.messenger"     to Color.parseColor("#41B4F0"),
        "com.whatsapp"               to Color.parseColor("#34D97B"),
    )

    /**
     * Returns the label with ONLY its first letter in the app's brand colour.
     * Apps that aren't in [socialColors] get the label back unchanged.
     */
    fun brandInitial(label: String, packageName: String): CharSequence {
        val color = socialColors[packageName] ?: return label
        if (label.isEmpty()) return label
        return SpannableString(label).apply {
            setSpan(ForegroundColorSpan(color), 0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }
}
