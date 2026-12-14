package com.example.island

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager

object IslandController {
    private val handler = Handler(Looper.getMainLooper())
    private var island: IslandView? = null
    private var manager: WindowManager? = null
    private var params: WindowManager.LayoutParams? = null

    fun show(
        context: Context,
        appName: String,
        sender: String,
        message: String,
        packageName: String,
        icon: Drawable?
    ) {
        if (!Settings.canDrawOverlays(context) || !IslandPrefs.active(context)) return
        handler.post {
            val ctx = context.applicationContext
            val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            manager = wm
            var view = island

            if (view == null) {
                view = IslandView(ctx)
                val width = dp(ctx, IslandPrefs.width(ctx))
                val height = dp(ctx, IslandPrefs.height(ctx))
                val p = WindowManager.LayoutParams(
                    width,
                    height,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                    PixelFormat.TRANSLUCENT
                ).apply {
                    gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                    val id = ctx.resources.getIdentifier("status_bar_height", "dimen", "android")
                    val top = if (id > 0) ctx.resources.getDimensionPixelSize(id) else dp(ctx, 24)
                    y = top + dp(ctx, 5)
                }
                try {
                    wm.addView(view, p)
                    island = view
                    params = p
                    view.onMove = { dx, dy ->
                        p.x -= dx
                        p.y += dy
                        try { wm.updateViewLayout(view, p) } catch (_: Exception) {}
                    }
                    view.onHide = { hide(ctx) }
                } catch (_: Exception) {
                    island = null
                    return@post
                }
            }

            view?.showNotification(
                appName, sender, message,
                IslandPrefs.mode(ctx),
                dp(ctx, IslandPrefs.width(ctx)),
                dp(ctx, IslandPrefs.height(ctx)),
                IslandPrefs.duration(ctx) * 1000L,
                IslandPrefs.animation(ctx)
            )
        }
    }

    fun hide(context: Context) {
        handler.post {
            island?.let {
                try { manager?.removeView(it) } catch (_: Exception) {}
            }
            island = null
            params = null
        }
    }

    private fun dp(context: Context, value: Int): Int =
        (value * context.resources.displayMetrics.density).toInt()
}
