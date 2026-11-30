package com.sudoku.vision.data.api

import android.content.Context
import android.content.SharedPreferences
import com.sudoku.vision.BuildConfig
import com.sudoku.vision.data.model.SudokuGrid
import com.sudoku.vision.util.SudokuSolver

class GeminiRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("sudoku_prefs", Context.MODE_PRIVATE)

    var apiKey: String
        get() = BuildConfig.GEMINI_API_KEY.takeIf { it.isNotBlank() }
            ?: (prefs.getString("api_key", "") ?: "")
        set(value) = prefs.edit().putString("api_key", value).apply()

    fun hasApiKey(): Boolean = apiKey.isNotBlank()

    private fun api(): GeminiApi {
        if (!hasApiKey()) throw IllegalStateException("API Key non impostata")
        return GeminiApi(apiKey)
    }

    suspend fun ocrImage(base64: String, mime: String = "image/jpeg") =
        api().ocrImage(base64, mime)

    suspend fun suggestMove(grid: SudokuGrid) = api().suggestMove(grid)

    fun solveLocal(grid: SudokuGrid): SudokuGrid? = SudokuSolver.solve(grid)

    suspend fun explainTopic(topic: String) = api().explainTopic(topic)
    suspend fun explainSolution(originalJson: String, solvedJson: String) =
        api().explainSolution(originalJson, solvedJson)
}
