package com.sudoku.vision.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.sudoku.vision.data.api.GeminiRepository
import com.sudoku.vision.data.model.Move
import com.sudoku.vision.data.model.SudokuGrid
import com.sudoku.vision.util.SudokuSolver
import kotlinx.coroutines.launch

class SudokuViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = GeminiRepository(application)

    private val _grid = MutableLiveData(SudokuGrid.empty())
    val grid: LiveData<SudokuGrid> = _grid

    private val _originalGrid = MutableLiveData(SudokuGrid.empty())
    val originalGrid: LiveData<SudokuGrid> = _originalGrid

    private val _solvedGrid = MutableLiveData<SudokuGrid?>(null)
    val solvedGrid: LiveData<SudokuGrid?> = _solvedGrid

    private val _move = MutableLiveData<Move?>(null)
    val move: LiveData<Move?> = _move

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _statusMessage = MutableLiveData<String?>(null)
    val statusMessage: LiveData<String?> = _statusMessage

    val apiKey: String get() = repo.apiKey
    fun hasApiKey(): Boolean = repo.hasApiKey()
    fun saveApiKey(key: String) {
        repo.apiKey = key.trim()
        _statusMessage.value = "API Key salvata!"
    }

    fun setGrid(grid: SudokuGrid) {
        _grid.value = grid
        _originalGrid.value = grid
        _solvedGrid.value = null
        _move.value = null
    }

    fun updateCell(row: Int, col: Int, value: Int) {
        _grid.value = _grid.value?.set(row, col, value)
    }

    fun clearGrid() {
        _grid.value = SudokuGrid.empty()
        _originalGrid.value = SudokuGrid.empty()
        _solvedGrid.value = null
        _move.value = null
    }

    fun ocrImage(base64: String, mime: String = "image/jpeg") {
        if (!repo.hasApiKey()) {
            _error.value = "Inserisci prima la API Key"
            return
        }
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            val result = repo.ocrImage(base64, mime)
            _loading.value = false
            result.onSuccess { g ->
                setGrid(g)
                _statusMessage.value = if (SudokuSolver.isGridValid(g))
                    "Sudoku riconosciuto! Verifica e correggi se necessario."
                else
                    "Sudoku riconosciuto ma con possibili errori di riconoscimento. Verifica e correggi."
            }.onFailure { e ->
                _error.value = e.message ?: "Errore OCR"
            }
        }
    }

    fun suggestMove() {
        val g = _grid.value ?: return
        if (!repo.hasApiKey()) {
            _error.value = "Inserisci prima la API Key"
            return
        }
        _loading.value = true
        _error.value = null
        _move.value = null
        viewModelScope.launch {
            val result = repo.suggestMove(g)
            _loading.value = false
            result.onSuccess { m ->
                if (SudokuSolver.isMoveValid(g, m.row, m.col, m.valore)) {
                    _move.value = Move(m.row, m.col, m.valore, m.spiegazione)
                } else {
                    // Fallback to local solver if Gemini returned an illegal move
                    val cell = SudokuSolver.findNextMove(g)
                    if (cell != null) {
                        val (r, c) = cell
                        val cands = SudokuSolver.candidates(g, r, c)
                        if (cands.isNotEmpty()) {
                            _move.value = Move(r, c, cands[0], "Mossa suggerita dal solutore locale (fallback).")
                        } else {
                            _error.value = "Nessuna mossa valida disponibile"
                        }
                    } else {
                        _error.value = "Nessuna mossa valida disponibile"
                    }
                }
            }.onFailure { e ->
                val cell = SudokuSolver.findNextMove(g)
                if (cell != null) {
                    val (r, c) = cell
                    val cands = SudokuSolver.candidates(g, r, c)
                    if (cands.isNotEmpty()) {
                        _move.value = Move(r, c, cands[0], "Mossa suggerita dal solutore locale (fallback).")
                    } else {
                        _error.value = e.message ?: "Errore suggerimento"
                    }
                } else {
                    _error.value = e.message ?: "Errore suggerimento"
                }
            }
        }
    }

    fun solveSudoku() {
        val g = _grid.value ?: return
        if (!SudokuSolver.isGridValid(g)) {
            _error.value = "La griglia contiene conflitti; correggi prima di risolvere"
            return
        }
        _loading.value = true
        _error.value = null
        viewModelScope.launch {
            val solved = repo.solveLocal(g)
            _loading.value = false
            if (solved != null) {
                _solvedGrid.value = solved
                _statusMessage.value = "Sudoku risolto!"
            } else {
                _error.value = "Sudoku non risolvibile con le cifre attuali"
            }
        }
    }

    fun clearError() { _error.value = null }
    fun clearStatus() { _statusMessage.value = null }
    fun clearMove() { _move.value = null }
}
