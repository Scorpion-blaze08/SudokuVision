package com.sudoku.vision.data.model

data class SudokuGrid(
    val grid: List<List<Int>> = List(9) { List(9) { 0 } }
) {
    fun get(row: Int, col: Int): Int = grid[row][col]
    fun set(row: Int, col: Int, value: Int): SudokuGrid {
        val newGrid = grid.map { it.toMutableList() }.toMutableList()
        newGrid[row][col] = value
        return SudokuGrid(newGrid.map { it.toList() })
    }
    fun isEmpty(row: Int, col: Int): Boolean = grid[row][col] == 0
    fun isFull(): Boolean = grid.all { row -> row.all { it != 0 } }
    fun toJson(): String {
        val sb = StringBuilder()
        sb.append("{\"grid\":[")
        grid.forEachIndexed { i, row ->
            sb.append("[")
            row.forEachIndexed { j, v ->
                sb.append(v)
                if (j < row.size - 1) sb.append(",")
            }
            sb.append("]")
            if (i < grid.size - 1) sb.append(",")
        }
        sb.append("]}")
        return sb.toString()
    }
    companion object {
        fun fromJson(gridArray: List<List<Int>>): SudokuGrid {
            return SudokuGrid(gridArray.map { it.toList() })
        }
        fun empty(): SudokuGrid = SudokuGrid()
    }
}

data class Move(
    val row: Int,
    val col: Int,
    val valore: Int,
    val spiegazione: String
)

data class GeminiOcrResponse(
    val grid: List<List<Int>>
)

data class GeminiMoveResponse(
    val row: Int,
    val col: Int,
    val valore: Int,
    val spiegazione: String
)
