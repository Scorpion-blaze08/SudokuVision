package com.sudoku.vision

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.sudoku.vision.data.model.SudokuGrid
import com.sudoku.vision.ui.components.SudokuGridView
import com.sudoku.vision.util.SudokuSolver
import kotlin.random.Random

class GeneratorActivity : AppCompatActivity() {

    private lateinit var grid: SudokuGridView
    private var puzzle: SudokuGrid = SudokuGrid.empty()
    private var solution: SudokuGrid = SudokuGrid.empty()
    private var currentGrid: SudokuGrid = SudokuGrid.empty()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = ScrollView(this)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "🎲 Generatore Sudoku"
            textSize = 20f
            setTextColor(android.graphics.Color.WHITE)
        }
        header.addView(title, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))

        val spinner = Spinner(this)
        val adapter = android.widget.ArrayAdapter(
            this, android.R.layout.simple_spinner_item,
            listOf("Generatore", "Sudoku", "Lezioni")
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
        spinner.setSelection(0)
        var initial = true
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (initial) { initial = false; return }
                when (position) {
                    1 -> { startActivity(Intent(this@GeneratorActivity, MainActivity::class.java)); finish() }
                    2 -> { startActivity(Intent(this@GeneratorActivity, LessonsActivity::class.java)); finish() }
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        header.addView(spinner)
        container.addView(header, lp())

        val diffLabel = TextView(this).apply {
            text = "Difficoltà:"
            setTextColor(android.graphics.Color.WHITE)
        }
        container.addView(diffLabel)

        val diffSpinner = Spinner(this)
        val diffAdapter = android.widget.ArrayAdapter(
            this, android.R.layout.simple_spinner_item,
            listOf("Facile", "Medio", "Difficile")
        )
        diffAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        diffSpinner.adapter = diffAdapter
        container.addView(diffSpinner, lp())

        val btnNew = Button(this).apply { text = "Nuovo puzzle" }
        val btnCheck = Button(this).apply { text = "Controlla" }
        val btnSolve = Button(this).apply { text = "Soluzione" }
        val btnClear = Button(this).apply { text = "Pulisci" }
        container.addView(btnNew, lp())
        container.addView(btnCheck, lp())
        container.addView(btnSolve, lp())
        container.addView(btnClear, lp())

        grid = SudokuGridView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 900
            )
        }
        container.addView(grid)

        val status = TextView(this).apply {
            setTextColor(android.graphics.Color.WHITE)
            setPadding(0, 16, 0, 0)
        }
        container.addView(status)

        val back = Button(this).apply {
            text = "Indietro"
            setOnClickListener { finish() }
        }
        container.addView(back, lp())

        root.addView(container)
        root.setBackgroundColor(android.graphics.Color.parseColor("#121212"))
        setContentView(root)

        grid.onCellTap = { r, c -> editCell(r, c) }

        btnNew.setOnClickListener {
            val diff = diffSpinner.selectedItemPosition
            status.text = "Generazione in corso..."
            generate(diff, status)
        }
        btnCheck.setOnClickListener {
            if (!SudokuSolver.isGridValid(currentGrid)) {
                status.text = "Ci sono conflitti nella griglia."
            } else if (currentGrid.isFull() && currentGrid == solution) {
                status.text = "Completato! 🎉"
            } else {
                status.text = "Nessun errore. Continua così!"
            }
        }
        btnSolve.setOnClickListener {
            grid.setSolvedGrid(solution)
            status.text = "Soluzione mostrata."
        }
        btnClear.setOnClickListener {
            currentGrid = puzzle
            grid.setGrid(puzzle)
            status.text = ""
        }

        // initial
        generate(1, status)
    }

    private fun lp() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 12 }

    private fun editCell(r: Int, c: Int) {
        val cur = puzzle.get(r, c)
        if (cur != 0) return // don't edit givens
        val input = android.widget.EditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        AlertDialog.Builder(this)
            .setTitle("Cella R${r + 1}, C${c + 1}")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                val v = input.text.toString().trim().toIntOrNull() ?: 0
                if (v in 0..9) {
                    val newGrid = currentGrid.set(r, c, v)
                    currentGrid = newGrid
                    grid.setGrid(newGrid)
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun getCurrentGrid(): SudokuGrid {
        // Rebuild from view? SudokuGridView doesn't expose grid. Keep a field.
        return puzzle // fallback
    }

    private fun gridHasErrors(): Boolean {
        // basic check: no duplicate in rows/cols/boxes among non-zero
        // We don't have current grid; skip deep check
        return false
    }

    private fun generate(diff: Int, status: TextView) {
        val removeCount = when (diff) {
            0 -> 36
            1 -> 46
            2 -> 54
            else -> 46
        }
        Thread {
            val full = generateFull()
            val (puz, sol) = generatePuzzle(full, removeCount)
            runOnUiThread {
                puzzle = puz
                solution = sol
                currentGrid = puz
                grid.setGrid(puzzle)
                status.text = "Nuovo puzzle generato."
            }
        }.start()
    }

    private fun generateFull(): Array<IntArray> {
        val g = Array(9) { IntArray(9) }
        val nums = (1..9).toList()
        fun fill(pos: Int): Boolean {
            if (pos == 81) return true
            val r = pos / 9; val c = pos % 9
            for (v in nums.shuffled()) {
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
        val br = (r / 3) * 3; val bc = (c / 3) * 3
        for (i in br until br + 3) for (j in bc until bc + 3) if (g[i][j] == v) return false
        return true
    }

    private fun countSolutions(g: Array<IntArray>): Int {
        var count = 0
        fun rec(pos: Int) {
            if (count >= 2) return
            if (pos == 81) { count++; return }
            val r = pos / 9; val c = pos % 9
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
        val cells = (0 until 81).shuffled()
        var removed = 0
        for (idx in cells) {
            if (removed >= removeCount) break
            val r = idx / 9; val c = idx % 9
            val backup = puzzle[r][c]
            puzzle[r][c] = 0
            if (countSolutions(puzzle.map { it.copyOf() }.toTypedArray()) != 1) {
                puzzle[r][c] = backup
            } else {
                removed++
            }
        }
        val pGrid = SudokuGrid(puzzle.map { it.toList() })
        val sGrid = SudokuGrid(full.map { it.toList() })
        return pGrid to sGrid
    }
}