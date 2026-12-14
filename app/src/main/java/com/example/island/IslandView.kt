package com.example.island

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.GestureDetector
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class IslandView(context: Context) : FrameLayout(context) {
    private val density = resources.displayMetrics.density
    private fun dp(v: Int) = (v * density).toInt()

    var onMove: ((Int, Int) -> Unit)? = null
    var onHide: (() -> Unit)? = null

    private val shell = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        background = GradientDrawable().apply {
            setColor(Color.BLACK)
            cornerRadius = dp(27).toFloat()
        }
        setPadding(dp(14), dp(9), dp(14), dp(9))
        elevation = dp(12).toFloat()
    }

    private val header = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    private val appIcon = ImageView(context).apply {
        layoutParams = LinearLayout.LayoutParams(dp(25), dp(25))
        scaleType = ImageView.ScaleType.FIT_CENTER
    }
    private val appName = TextView(context).apply {
        setTextColor(Color.WHITE)
        textSize = 12f
        maxLines = 1
        setPadding(dp(9), 0, 0, 0)
    }
    private val senderName = TextView(context).apply {
        setTextColor(Color.WHITE)
        textSize = 13f
        maxLines = 1
        setTypeface(typeface, android.graphics.Typeface.BOLD)
    }
    private val tickerFrame = FrameLayout(context).apply {
        clipChildren = true
        clipToPadding = true
    }
    private val tickerText = TextView(context).apply {
        setTextColor(Color.rgb(215, 215, 215))
        textSize = 12f
        maxLines = 1
        includeFontPadding = false
    }
    private var ticker: ValueAnimator? = null
    private var dismissRunnable: Runnable? = null
    private var currentDuration = 5000L
    private var animationsEnabled = true
    private var expandedWidth = dp(310)
    private var expandedHeight = dp(92)
    private var mode = "island"
    private val gesture = GestureDetector(context, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDoubleTap(e: MotionEvent): Boolean {
            // A double tap hides the current overlay; settings remain in the main app.
            onHide?.invoke()
            return true
        }
        override fun onLongPress(e: MotionEvent) {
            // Drag is handled by onTouch below.
        }
    })

    init {
        isClickable = true
        header.addView(appIcon)
        header.addView(appName, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        shell.addView(header)
        shell.addView(senderName)
        tickerFrame.addView(tickerText, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT
        ))
        shell.addView(tickerFrame, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(22)
        ))
        addView(shell, LayoutParams(dp(310), dp(92)))
        setOnTouchListener { _, event ->
            gesture.onTouchEvent(event)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    lastX = event.rawX.toInt()
                    lastY = event.rawY.toInt()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val x = event.rawX.toInt()
                    val y = event.rawY.toInt()
                    onMove?.invoke(x - lastX, y - lastY)
                    lastX = x
                    lastY = y
                    true
                }
                else -> true
            }
        }
    }

    private var lastX = 0
    private var lastY = 0

    fun showNotification(
        app: String,
        sender: String,
        message: String,
        displayMode: String,
        width: Int,
        height: Int,
        duration: Long,
        animate: Boolean
    ) {
        dismissRunnable?.let { removeCallbacks(it) }
        ticker?.cancel()
        mode = displayMode
        currentDuration = duration
        animationsEnabled = animate
        expandedWidth = width
        expandedHeight = height

        appName.text = app
        senderName.text = sender
        tickerText.text = message
        appIcon.setImageDrawable(resolveIcon(app))
        shell.background = GradientDrawable().apply {
            setColor(Color.BLACK)
            cornerRadius = if (mode == "card") dp(20).toFloat() else dp(27).toFloat()
        }

        val targetHeight = if (mode == "card") maxOf(height, dp(112)) else height
        val targetWidth = width
        val lp = shell.layoutParams
        if (!animationsEnabled) {
            lp.width = targetWidth
            lp.height = targetHeight
            shell.layoutParams = lp
            shell.alpha = 1f
            startTicker()
        } else {
            lp.width = dp(116)
            lp.height = dp(34)
            shell.layoutParams = lp
            shell.alpha = 0f
            shell.animate().alpha(1f).setDuration(150).withEndAction {
                animateSize(targetWidth, targetHeight) { startTicker() }
            }.start()
        }

        dismissRunnable = Runnable { onHide?.invoke() }
        postDelayed(dismissRunnable!!, currentDuration + 1800L)
    }

    private fun resolveIcon(app: String): Drawable? {
        return try {
            // Use a neutral notification icon if app package lookup is unavailable here.
            context.getDrawable(android.R.drawable.ic_dialog_info)
        } catch (_: Exception) { null }
    }

    private fun startTicker() {
        ticker?.cancel()
        tickerFrame.post {
            tickerText.translationX = -tickerText.width.toFloat()
            val end = tickerFrame.width.toFloat()
            val distance = (end + tickerText.width).coerceAtLeast(1f)
            ticker = ValueAnimator.ofFloat(-tickerText.width.toFloat(), end).apply {
                duration = (distance * 24).toLong().coerceIn(3500L, 14000L)
                repeatCount = ValueAnimator.INFINITE
                interpolator = LinearInterpolator()
                addUpdateListener { tickerText.translationX = it.animatedValue as Float }
                start()
            }
        }
    }

    private fun animateSize(width: Int, height: Int, end: () -> Unit) {
        val lp = shell.layoutParams
        val fromW = lp.width
        val fromH = lp.height
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 280
            addUpdateListener {
                val f = it.animatedValue as Float
                lp.width = (fromW + (width - fromW) * f).toInt()
                lp.height = (fromH + (height - fromH) * f).toInt()
                shell.layoutParams = lp
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) { end() }
            })
            start()
        }
    }
}
