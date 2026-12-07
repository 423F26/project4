package com.example.liftingapp.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.util.TypedValue
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.liftingapp.R
import com.example.liftingapp.data.Badge

/**
 * Badges as ribbons (0.16): a colored band, rounded on the left with a notched swallowtail on the
 * right, holding a white symbol and the badge's title. The iPhone app draws the same shape
 * (RibbonShape in LeaderboardView.swift).
 */
class RibbonDrawable(private val color: Int, private val notch: Float, private val radius: Float) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = this@RibbonDrawable.color }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat(); val t = b.top.toFloat(); val r = b.right.toFloat(); val btm = b.bottom.toFloat()
        val mid = (t + btm) / 2f
        val path = Path().apply {
            moveTo(l + radius, t)
            lineTo(r, t)
            lineTo(r - notch, mid)          // the swallowtail notch
            lineTo(r, btm)
            lineTo(l + radius, btm)
            quadTo(l, btm, l, btm - radius)
            lineTo(l, t + radius)
            quadTo(l, t, l + radius, t)
            close()
        }
        canvas.drawPath(path, paint)
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { paint.colorFilter = colorFilter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

private fun badgeIcon(symbol: String): Int = when (symbol) {
    "star" -> R.drawable.ic_badge_star
    "check" -> R.drawable.ic_badge_check
    "flag" -> R.drawable.ic_badge_flag
    "weight" -> R.drawable.ic_badge_weight
    "trophy" -> R.drawable.ic_badge_trophy
    else -> R.drawable.ic_badge_star
}

/** One badge as a ribbon view. */
fun ribbonView(context: Context, badge: Badge): LinearLayout {
    fun dp(v: Int) = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v.toFloat(), context.resources.displayMetrics).toInt()
    return LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = RibbonDrawable(badge.color.toInt(), notch = dp(9).toFloat(), radius = dp(6).toFloat())
        setPadding(dp(10), dp(6), dp(20), dp(6))
        contentDescription = "Badge: ${badge.title}"
        addView(ImageView(context).apply {
            setImageDrawable(ContextCompat.getDrawable(context, badgeIcon(badge.symbol)))
            layoutParams = LinearLayout.LayoutParams(dp(16), dp(16)).apply { marginEnd = dp(6) }
        })
        addView(TextView(context).apply {
            text = badge.title
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(0xFFFFFFFF.toInt())
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        })
    }
}
