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

    private enum class CheckState { CORRECT, WRONG, CONFLICT, INCOMPLETE }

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
            generate(binding.spinnerDifficulty.selectedItemPosition)
        }
        binding.btnCheck.setOnClickListener {
            when {
                !SudokuSolver.isGridValid(currentGrid) -> {
                    showCheckFlag(CheckState.CONFLICT)
                    binding.txtGeneratorStatus.text = getString(R.string.generator_status_conflict)
                }
                currentGrid.isFull() && currentGrid == solution -> {
                    showCheckFlag(CheckState.CORRECT)
                    binding.txtGeneratorStatus.text = getString(R.string.generator_status_correct)
                }
                currentGrid.isFull() -> {
                    showCheckFlag(CheckState.WRONG)
                    binding.txtGeneratorStatus.text = getString(R.string.generator_status_wrong)
                }
                else -> {
                    showCheckFlag(CheckState.INCOMPLETE)
                    binding.txtGeneratorStatus.text = getString(R.string.generator_status_incomplete)
                }
            }
        }
        binding.btnSolution.setOnClickListener {
            binding.generatorGrid.setSolvedGrid(solution)
            binding.txtGeneratorStatus.text = "Soluzione mostrata."
            hideCheckFlag()
        }
        binding.btnReset.setOnClickListener {
            currentGrid = puzzle
            binding.generatorGrid.setGrid(puzzle)
            binding.txtGeneratorStatus.text = ""
            hideCheckFlag()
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
                hideCheckFlag()
            }
        }.start()
    }

    private fun showCheckFlag(state: CheckState) {
        val labelRes = when (state) {
            CheckState.CORRECT -> R.string.generator_check_correct
            CheckState.WRONG -> R.string.generator_check_wrong
            CheckState.CONFLICT -> R.string.generator_check_conflict
            CheckState.INCOMPLETE -> R.string.generator_check_incomplete
        }
        val backgroundRes = when (state) {
            CheckState.CORRECT -> R.color.success_bg
            CheckState.WRONG, CheckState.CONFLICT -> R.color.error_bg
            CheckState.INCOMPLETE -> R.color.surface_variant
        }
        val strokeRes = when (state) {
            CheckState.CORRECT -> R.color.success
            CheckState.WRONG, CheckState.CONFLICT -> R.color.error
            CheckState.INCOMPLETE -> R.color.stroke
        }
        val textRes = when (state) {
            CheckState.CORRECT -> R.color.success
            CheckState.WRONG, CheckState.CONFLICT -> R.color.error
            CheckState.INCOMPLETE -> R.color.text_secondary
        }

        val density = resources.displayMetrics.density
        binding.checkFlag.apply {
            text = getString(labelRes)
            setTextColor(ContextCompat.getColor(this@GeneratorActivity, textRes))
            background = GradientDrawable().apply {
                cornerRadius = 10f * density
                setColor(ContextCompat.getColor(this@GeneratorActivity, backgroundRes))
                setStroke(
                    (1f * density).toInt(),
                    ContextCompat.getColor(this@GeneratorActivity, strokeRes)
                )
            }
            visibility = View.VISIBLE
        }
    }

    private fun hideCheckFlag() {
        binding.checkFlag.visibility = View.GONE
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