package com.sudoku.vision.util

import com.sudoku.vision.data.model.SudokuGrid

object SudokuSolver {

    fun solve(grid: SudokuGrid): SudokuGrid? {
        val g = grid.grid.map { it.toMutableList() }.toMutableList()
        return if (backtrack(g)) SudokuGrid(g.map { it.toList() }) else null
    }

    private fun backtrack(g: MutableList<MutableList<Int>>): Boolean {
        for (r in 0..8) {
            for (c in 0..8) {
                if (g[r][c] == 0) {
                    for (v in 1..9) {
                        if (isValid(g, r, c, v)) {
                            g[r][c] = v
                            if (backtrack(g)) return true
                            g[r][c] = 0
                        }
                    }
                    return false
                }
            }
        }
        return true
    }

    fun isValid(grid: List<List<Int>>, row: Int, col: Int, value: Int): Boolean {
        // Row
        for (c in 0..8) if (grid[row][c] == value) return false
        // Col
        for (r in 0..8) if (grid[r][col] == value) return false
        // Box
        val boxRow = (row / 3) * 3
        val boxCol = (col / 3) * 3
        for (r in boxRow until boxRow + 3) {
            for (c in boxCol until boxCol + 3) {
                if (grid[r][c] == value) return false
            }
        }
        return true
    }

    fun findNextMove(grid: SudokuGrid): Pair<Int, Int>? {
        // Find the cell with fewest candidates (naked singles)
        var bestCell: Pair<Int, Int>? = null
        var bestCount = 10
        for (r in 0..8) {
            for (c in 0..8) {
                if (grid.get(r, c) == 0) {
                    val candidates = (1..9).filter { isValid(grid.grid, r, c, it) }
                    if (candidates.size < bestCount) {
                        bestCount = candidates.size
                        bestCell = Pair(r, c)
                        if (bestCount == 1) return bestCell
                    }
                }
            }
        }
        return bestCell
    }

    fun candidates(grid: SudokuGrid, row: Int, col: Int): List<Int> {
        if (grid.get(row, col) != 0) return emptyList()
        return (1..9).filter { isValid(grid.grid, row, col, it) }
    }

    fun isGridValid(grid: SudokuGrid): Boolean {
        for (r in 0..8) {
            for (c in 0..8) {
                val v = grid.get(r, c)
                if (v != 0) {
                    val without = grid.set(r, c, 0)
                    if (!isValid(without.grid, r, c, v)) return false
                }
            }
        }
        return true
    }

    fun isMoveValid(grid: SudokuGrid, row: Int, col: Int, value: Int): Boolean {
        if (row !in 0..8 || col !in 0..8 || value !in 1..9) return false
        if (grid.get(row, col) != 0) return false
        return isValid(grid.grid, row, col, value)
    }

    fun isSolvable(grid: SudokuGrid): Boolean {
        val g = grid.grid.map { it.toMutableList() }.toMutableList()
        return backtrack(g)
    }
}
