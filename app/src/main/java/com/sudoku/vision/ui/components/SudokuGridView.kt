package com.sudoku.vision.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.sudoku.vision.data.model.SudokuGrid

class SudokuGridView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var grid: SudokuGrid = SudokuGrid.empty()
    private var solvedGrid: SudokuGrid? = null
    private var highlightRow = -1
    private var highlightCol = -1
    private var selectedRow = -1
    private var selectedCol = -1

    var onCellTap: ((Int, Int) -> Unit)? = null

    private val borderPaint = Paint().apply {
        color = Color.parseColor("#F5F7FA")
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }
    private val thinBorderPaint = Paint().apply {
        color = Color.parseColor("#2E3440")
        style = Paint.Style.STROKE
        strokeWidth = 1f
        isAntiAlias = true
    }
    private val textPaint = Paint().apply {
        color = Color.parseColor("#F5F7FA")
        textSize = 48f
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }
    private val aiTextPaint = Paint().apply {
        color = Color.parseColor("#4ADE80")
        textSize = 48f
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }
    private val highlightPaint = Paint().apply {
        color = Color.parseColor("#FFF59D")
        style = Paint.Style.FILL
    }
    private val selectedPaint = Paint().apply {
        color = Color.parseColor("#4C1D95")
        style = Paint.Style.FILL
    }
    private val bgPaint = Paint().apply {
        color = Color.parseColor("#1A1D24")
        style = Paint.Style.FILL
    }

    fun setGrid(g: SudokuGrid) {
        grid = g
        solvedGrid = null
        highlightRow = -1
        highlightCol = -1
        selectedRow = -1
        selectedCol = -1
        invalidate()
    }

    fun setSolvedGrid(solved: SudokuGrid) {
        solvedGrid = solved
        invalidate()
    }

    fun highlightCell(row: Int, col: Int) {
        highlightRow = row
        highlightCol = col
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val size = Math.min(width, height).toFloat()
        val cellSize = size / 9f

        // Background
        canvas.drawRect(0f, 0f, size, size, bgPaint)

        // Selected cell
        if (selectedRow in 0..8 && selectedCol in 0..8) {
            val left = selectedCol * cellSize
            val top = selectedRow * cellSize
            canvas.drawRect(left, top, left + cellSize, top + cellSize, selectedPaint)
        }

        // Highlight cell
        if (highlightRow in 0..8 && highlightCol in 0..8) {
            val left = highlightCol * cellSize
            val top = highlightRow * cellSize
            canvas.drawRect(left, top, left + cellSize, top + cellSize, highlightPaint)
        }

        // Draw numbers
        for (r in 0..8) {
            for (c in 0..8) {
                val value = grid.get(r, c)
                val isAi = solvedGrid != null && grid.get(r, c) == 0 && solvedGrid!!.get(r, c) != 0
                val displayValue = if (solvedGrid != null && grid.get(r, c) == 0) {
                    solvedGrid!!.get(r, c)
                } else {
                    value
                }
                if (displayValue != 0) {
                    val paint = if (isAi) aiTextPaint else textPaint
                    val x = c * cellSize + cellSize / 2f
                    val y = r * cellSize + cellSize / 2f + textPaint.textSize / 3f
                    canvas.drawText(displayValue.toString(), x, y, paint)
                }
            }
        }

        // Draw grid lines
        for (i in 0..9) {
            val pos = i * cellSize
            val paint = if (i % 3 == 0) borderPaint else thinBorderPaint
            canvas.drawLine(0f, pos, size, pos, paint)
            canvas.drawLine(pos, 0f, pos, size, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val size = Math.min(width, height).toFloat()
            if (size <= 0f) return super.onTouchEvent(event)
            val cellSize = size / 9f
            val c = (event.x / cellSize).toInt()
            val r = (event.y / cellSize).toInt()
            if (r in 0..8 && c in 0..8) {
                selectedRow = r
                selectedCol = c
                invalidate()
                onCellTap?.invoke(r, c)
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
