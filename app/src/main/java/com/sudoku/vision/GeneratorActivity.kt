package com.sudoku.vision

import android.app.AlertDialog
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.sudoku.vision.data.model.SudokuGrid
import com.sudoku.vision.databinding.ActivityGeneratorBinding
import com.sudoku.vision.util.SudokuSolver

class GeneratorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGeneratorBinding
    private var puzzle: SudokuGrid = SudokuGrid.empty()
    private var solution: SudokuGrid = SudokuGrid.empty()
    private var currentGrid: SudokuGrid = SudokuGrid.empty()

    private enum class PopupKind { SUCCESS, ERROR, INFO }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGeneratorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.setSelected(2)
        binding.bottomNav.onSectionSelected = { index ->
            when (index) {
                0 -> { startActivity(Intent(this, MainActivity::class.java)); finish() }
                1 -> { startActivity(Intent(this, LessonsActivity::class.java)); finish() }
            }
        }

        val adapter = android.widget.ArrayAdapter(
            this, android.R.layout.simple_spinner_item,
            listOf("Facile", "Medio", "Difficile")
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerDifficulty.adapter = adapter

        binding.generatorGrid.onCellTap = { r, c -> editCell(r, c) }

        binding.btnNew.setOnClickListener {
            binding.txtGeneratorStatus.text = "Generazione in corso..."
            hidePopup()
            generate(binding.spinnerDifficulty.selectedItemPosition)
        }
        binding.btnCheck.setOnClickListener {
            binding.txtGeneratorStatus.text = ""
            when {
                !SudokuSolver.isGridValid(currentGrid) -> {
                    showPopup(getString(R.string.generator_status_conflict), PopupKind.ERROR)
                }
                currentGrid.isFull() && currentGrid == solution -> {
                    showPopup(getString(R.string.generator_status_correct), PopupKind.SUCCESS)
                }
                currentGrid.isFull() -> {
                    showPopup(getString(R.string.generator_status_wrong), PopupKind.ERROR)
                }
                else -> {
                    showPopup(getString(R.string.generator_status_incomplete), PopupKind.INFO)
                }
            }
        }
        binding.btnSolution.setOnClickListener {
            binding.generatorGrid.setSolvedGrid(solution)
            currentGrid = solution
            binding.txtGeneratorStatus.text = "Soluzione mostrata."
            hidePopup()
        }
        binding.btnReset.setOnClickListener {
            currentGrid = puzzle
            binding.generatorGrid.setGrid(puzzle)
            binding.txtGeneratorStatus.text = ""
            hidePopup()
        }

        generate(1)
    }

    private fun editCell(r: Int, c: Int) {
        if (puzzle.get(r, c) != 0) return
        val input = android.widget.EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        AlertDialog.Builder(this)
            .setTitle("Cella R${r + 1}, C${c + 1}")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                val v = input.text.toString().trim().toIntOrNull() ?: 0
                if (v in 0..9) {
                    currentGrid = currentGrid.set(r, c, v)
                    binding.generatorGrid.setGrid(currentGrid)
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun generate(diff: Int) {
        val removeCount = when (diff) {
            0 -> 36
            1 -> 46
            else -> 54
        }
        Thread {
            val full = generateFull()
            val (puz, sol) = generatePuzzle(full, removeCount)
            runOnUiThread {
                puzzle = puz
                solution = sol
                currentGrid = puz
                binding.generatorGrid.setGrid(puzzle)
                binding.txtGeneratorStatus.text = "Nuovo puzzle generato."
                hidePopup()
            }
        }.start()
    }

    private fun showPopup(message: String, kind: PopupKind) {
        val backgroundRes = when (kind) {
            PopupKind.SUCCESS -> R.color.success_bg
            PopupKind.ERROR -> R.color.error_bg
            PopupKind.INFO -> R.color.surface_variant
        }
        val strokeRes = when (kind) {
            PopupKind.SUCCESS -> R.color.success
            PopupKind.ERROR -> R.color.error
            PopupKind.INFO -> R.color.stroke
        }
        val textRes = when (kind) {
            PopupKind.SUCCESS -> R.color.success
            PopupKind.ERROR -> R.color.error
            PopupKind.INFO -> R.color.text_secondary
        }

        val density = resources.displayMetrics.density
        binding.popupText.text = message
        binding.popupText.setTextColor(ContextCompat.getColor(this, textRes))
        binding.popupContainer.background = GradientDrawable().apply {
            cornerRadius = 20f * density
            setColor(ContextCompat.getColor(this@GeneratorActivity, backgroundRes))
            setStroke((1f * density).toInt(), ContextCompat.getColor(this@GeneratorActivity, strokeRes))
        }

        binding.popupContainer.visibility = View.VISIBLE
        binding.popupContainer.animate().cancel()
        binding.popupContainer.alpha = 0f
        binding.popupContainer.scaleX = 0.8f
        binding.popupContainer.scaleY = 0.8f
        binding.popupContainer.animate()
            .alpha(1f).scaleX(1f).scaleY(1f)
            .setDuration(250)
            .start()

        binding.popupContainer.removeCallbacks(hidePopupRunnable)
        binding.popupContainer.postDelayed(
            hidePopupRunnable,
            if (kind == PopupKind.ERROR) 4000L else 3000L
        )
    }

    private val hidePopupRunnable = Runnable {
        binding.popupContainer.animate()
            .alpha(0f).scaleX(0.8f).scaleY(0.8f)
            .setDuration(200)
            .withEndAction { binding.popupContainer.visibility = View.GONE }
            .start()
    }

    private fun hidePopup() {
        binding.popupContainer.removeCallbacks(hidePopupRunnable)
        binding.popupContainer.animate().cancel()
        binding.popupContainer.visibility = View.GONE
        binding.popupContainer.alpha = 0f
    }

    private fun generateFull(): Array<IntArray> {
        val g = Array(9) { IntArray(9) }
        fun fill(pos: Int): Boolean {
            if (pos == 81) return true
            val r = pos / 9
            val c = pos % 9
            for (v in (1..9).shuffled()) {
                if (valid(g, r, c, v)) {
                    g[r][c] = v
                    if (fill(pos + 1)) return true
                    g[r][c] = 0
                }
            }
            return false
        }
        fill(0)
        return g
    }

    private fun valid(g: Array<IntArray>, r: Int, c: Int, v: Int): Boolean {
        for (i in 0..8) if (g[r][i] == v || g[i][c] == v) return false
        val br = (r / 3) * 3
        val bc = (c / 3) * 3
        for (i in br until br + 3) for (j in bc until bc + 3) if (g[i][j] == v) return false
        return true
    }

    private fun countSolutions(g: Array<IntArray>): Int {
        var count = 0
        fun rec(pos: Int) {
            if (count >= 2) return
            if (pos == 81) { count++; return }
            val r = pos / 9
            val c = pos % 9
            if (g[r][c] != 0) { rec(pos + 1); return }
            for (v in 1..9) {
                if (valid(g, r, c, v)) {
                    g[r][c] = v
                    rec(pos + 1)
                    g[r][c] = 0
                    if (count >= 2) return
                }
            }
        }
        rec(0)
        return count
    }

    private fun generatePuzzle(full: Array<IntArray>, removeCount: Int): Pair<SudokuGrid, SudokuGrid> {
        val puzzle = Array(9) { full[it].copyOf() }
        var removed = 0
        for (idx in (0 until 81).shuffled()) {
            if (removed >= removeCount) break
            val r = idx / 9
            val c = idx % 9
            val backup = puzzle[r][c]
            puzzle[r][c] = 0
            if (countSolutions(puzzle.map { it.copyOf() }.toTypedArray()) != 1) {
                puzzle[r][c] = backup
            } else {
                removed++
            }
        }
        return SudokuGrid(puzzle.map { it.toList() }) to SudokuGrid(full.map { it.toList() })
    }
}