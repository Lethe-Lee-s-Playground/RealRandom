package top.thunt.realrandom.ui

import android.content.Context
import android.content.res.Resources
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.LinearLayout.HORIZONTAL
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayout
import com.google.android.flexbox.JustifyContent
import top.thunt.realrandom.R
import kotlin.math.min


class DiceStripView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : FlexboxLayout(context, attrs) {

    private val diceViews = mutableListOf<ImageView>()

    init {
        // 关键设置：允许换行
        flexWrap = FlexWrap.WRAP
        // 设置主轴方向
        flexDirection = FlexDirection.ROW
        // 设置对齐方式（可选）
        justifyContent = JustifyContent.FLEX_START
    }

    fun setDice(values: List<Int>) {
        ensureDiceViews(values.size)

        // 隐藏多余的 View
        for (i in diceViews.indices) {
            diceViews[i].visibility = if (i < values.size) View.VISIBLE else View.GONE
        }

        values.forEachIndexed { index, value ->
            val iv = diceViews[index]
            iv.setImageResource(diceRes(value))

            iv.alpha = 0.5f
            iv.animate()
                .alpha(1f)
                .setDuration(150)
                .start()
        }
    }

    private fun ensureDiceViews(count: Int) {
        val shortSide = min(
            Resources.getSystem().displayMetrics.widthPixels,
            Resources.getSystem().displayMetrics.heightPixels
        )
        // 既然是 Flex 布局，我们可以根据屏幕宽度自动计算骰子大小
        // 假设每行 5 个，间距 8dp
        val marginPx = 8.dpToPx()
        val diceSize = (shortSide - (marginPx * 6)) / 6

        while (diceViews.size < count) {
            val iv = ImageView(context).apply {
                layoutParams = LayoutParams(diceSize, diceSize).apply {
                    // FlexboxLayout 的 LayoutParams 可以设置 margin
                    order = diceViews.size
                    rightMargin = marginPx
                    bottomMargin = marginPx
                }
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            addView(iv)
            diceViews.add(iv)
        }
    }

    private fun Int.dpToPx(): Int = (this * Resources.getSystem().displayMetrics.density).toInt()

    private fun diceRes(value: Int): Int = when (value) {
        1 -> R.drawable.dice_1
        2 -> R.drawable.dice_2
        3 -> R.drawable.dice_3
        4 -> R.drawable.dice_4
        5 -> R.drawable.dice_5
        6 -> R.drawable.dice_6
        else -> R.drawable.dice_1
    }
}

