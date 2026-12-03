package com.slate.launcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache

/**
 * LauncherFalu: each app's own icon, exactly as the app ships it.
 * Each icon is drawn once at the needed size and cached, so redraws stay cheap.
 */
object FaluIcons {

    private val cache = LruCache<String, Bitmap>(200)

    /** Returns a [sizePx]×[sizePx] icon for [packageName], or null if it can't be loaded. */
    fun get(context: Context, packageName: String, sizePx: Int): Drawable? {
        val key = "$packageName@$sizePx"
        val bitmap = cache.get(key) ?: build(context, packageName, sizePx)?.also { cache.put(key, it) }
        return bitmap?.let { BitmapDrawable(context.resources, it).apply { setBounds(0, 0, sizePx, sizePx) } }
    }

    /** Forget cached icons (e.g. after apps are installed or updated). */
    fun clear() = cache.evictAll()

    private fun build(context: Context, packageName: String, size: Int): Bitmap? {
        val icon = runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()
            ?: return null
        val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        icon.setBounds(0, 0, size, size)
        icon.draw(Canvas(out))
        return out
    }
}
