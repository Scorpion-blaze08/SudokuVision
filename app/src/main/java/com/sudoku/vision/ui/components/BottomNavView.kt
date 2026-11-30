package com.sudoku.vision.ui.components

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

class BottomNavView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private data class Item(val label: String, val icon: String)

    private val items = listOf(
        Item("Sudoku", "🧩"),
        Item("Lezioni", "🎓"),
        Item("Generatore", "🎲")
    )

    private val iconViews = mutableListOf<TextView>()
    private val labelViews = mutableListOf<TextView>()
    private val itemViews = mutableListOf<LinearLayout>()

    var onSectionSelected: ((Int) -> Unit)? = null
    private var selectedIndex = 0

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(12, 8, 12, 8)
        background = GradientDrawable().apply {
            cornerRadius = 32f * resources.displayMetrics.density
            setColor(Color.parseColor("#1A1D24"))
            setStroke((1.5f * resources.displayMetrics.density).toInt(), Color.parseColor("#2E3440"))
        }
        elevation = 12f

        items.forEachIndexed { index, item ->
            val itemLayout = LinearLayout(context).apply {
                orientation = VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
                setPadding(0, 8, 0, 8)
                setOnClickListener {
                    select(index)
                    onSectionSelected?.invoke(index)
                }
            }

            val icon = TextView(context).apply {
                text = item.icon
                textSize = 20f
                gravity = Gravity.CENTER
                width = (48 * resources.displayMetrics.density).toInt()
                height = (48 * resources.displayMetrics.density).toInt()
                gravity = Gravity.CENTER
            }
            val label = TextView(context).apply {
                text = item.label
                textSize = 11f
                gravity = Gravity.CENTER
            }

            itemLayout.addView(icon)
            itemLayout.addView(label)
            addView(itemLayout)

            iconViews.add(icon)
            labelViews.add(label)
            itemViews.add(itemLayout)
        }
        updateSelection()
    }

    fun setSelected(index: Int) {
        selectedIndex = index.coerceIn(0, items.lastIndex)
        updateSelection()
    }

    private fun select(index: Int) {
        selectedIndex = index
        updateSelection()
    }

    private fun updateSelection() {
        iconViews.forEachIndexed { i, icon ->
            val selected = i == selectedIndex
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(if (selected) Color.parseColor("#8B5CF6") else Color.TRANSPARENT)
            }
            icon.background = bg
            icon.setTextColor(if (selected) Color.WHITE else Color.parseColor("#A0A6B5"))
            labelViews[i].setTextColor(if (selected) Color.parseColor("#C4B5FD") else Color.parseColor("#A0A6B5"))
            itemViews[i].alpha = if (selected) 1f else 0.8f
        }
    }
}