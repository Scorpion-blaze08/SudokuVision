package com.sudoku.vision

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import android.text.InputType
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Observer
import com.sudoku.vision.databinding.ActivityMainBinding
import com.sudoku.vision.ui.viewmodel.SudokuViewModel
import com.sudoku.vision.util.ImageUtils
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: SudokuViewModel by viewModels()

    private var photoFile: File? = null
    private var photoUri: Uri? = null

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUri != null) {
            handleImage(photoUri!!)
        } else {
            Toast.makeText(this, "Scatto annullato o fallito", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { handleImage(it) }
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Permesso fotocamera negato", Toast.LENGTH_SHORT).show()
        }
    }

    private val themePrefs by lazy { getSharedPreferences("theme_prefs", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        applySavedTheme()
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupButtons()
        observeViewModel()

        binding.sudokuGrid.onCellTap = { r, c -> showCellEditDialog(r, c) }
    }

    private fun setupButtons() {
        binding.btnTakePhoto.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
            ) {
                launchCamera()
            } else {
                requestCameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }
        binding.btnPickGallery.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
        binding.btnOcr.setOnClickListener {
            // Handled in handleImage
        }
        binding.btnSuggestMove.setOnClickListener {
            viewModel.suggestMove()
        }
        binding.btnSolve.setOnClickListener {
            viewModel.solveSudoku()
        }
        binding.btnClear.setOnClickListener {
            viewModel.clearGrid()
            binding.txtMoveExplanation.text = ""
        }
        binding.btnTheme.setOnClickListener { toggleTheme() }
    }

    private fun launchCamera() {
        try {
            photoFile = ImageUtils.createImageFile(this)
            photoUri = FileProvider.getUriForFile(
                this, "${applicationContext.packageName}.fileprovider", photoFile!!
            )
            takePictureLauncher.launch(photoUri)
        } catch (e: Exception) {
            Toast.makeText(this, "Errore apertura fotocamera: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showCellEditDialog(row: Int, col: Int) {
        val current = viewModel.grid.value?.get(row, col) ?: 0
        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(if (current == 0) "" else current.toString())
            setSelection(text.length)
        }
        AlertDialog.Builder(this)
            .setTitle("Cella R${row + 1}, C${col + 1}")
            .setMessage("Inserisci un valore da 1 a 9 (0 per svuotare)")
            .setView(input)
            .setPositiveButton("OK") { _, _ ->
                val v = input.text.toString().trim().toIntOrNull() ?: 0
                if (v in 0..9) {
                    viewModel.updateCell(row, col, v)
                } else {
                    Toast.makeText(this, "Valore non valido", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun applySavedTheme() {
        val dark = themePrefs.getBoolean("dark", false)
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }

    private fun toggleTheme() {
        val dark = !themePrefs.getBoolean("dark", false)
        themePrefs.edit().putBoolean("dark", dark).apply()
        AppCompatDelegate.setDefaultNightMode(
            if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
        recreate()
    }

    private fun showPopup(message: String, isError: Boolean = false) {
        binding.popupText.text = message
        binding.popupContainer.setBackgroundColor(
            if (isError) android.graphics.Color.parseColor("#C62828") else android.graphics.Color.parseColor("#2E7D32")
        )
        binding.popupContainer.visibility = View.VISIBLE
        binding.popupContainer.animate().cancel()
        binding.popupContainer.alpha = 0f
        binding.popupContainer.scaleX = 0.8f
        binding.popupContainer.scaleY = 0.8f
        binding.popupContainer.animate()
            .alpha(1f).scaleX(1f).scaleY(1f)
            .setDuration(250).start()
        binding.popupContainer.removeCallbacks(hidePopupRunnable)
        binding.popupContainer.postDelayed(hidePopupRunnable, if (isError) 4000L else 3000L)
    }

    private val hidePopupRunnable = Runnable {
        binding.popupContainer.animate()
            .alpha(0f).scaleX(0.8f).scaleY(0.8f)
            .setDuration(200)
            .withEndAction { binding.popupContainer.visibility = View.GONE }
            .start()
    }

    private fun handleImage(uri: Uri) {
        showPopup("Immagine caricata. Premi 'Analizza Sudoku'.", false)
        binding.btnOcr.setOnClickListener {
            val base64 = ImageUtils.uriToBase64(this, uri)
            val mime = ImageUtils.getMimeType(this, uri)
            viewModel.ocrImage(base64, mime)
        }
        binding.btnOcr.isEnabled = true
    }

    private fun observeViewModel() {
        viewModel.grid.observe(this, Observer { grid ->
            binding.sudokuGrid.setGrid(grid)
        })
        viewModel.solvedGrid.observe(this, Observer { solved ->
            if (solved != null) {
                binding.sudokuGrid.setSolvedGrid(solved)
            }
        })
        viewModel.move.observe(this, Observer { move ->
            if (move != null) {
                binding.sudokuGrid.highlightCell(move.row, move.col)
                binding.txtMoveExplanation.text =
                    "Mossa suggerita: Riga ${move.row + 1}, Colonna ${move.col + 1}, Valore ${move.valore}\n\n${move.spiegazione}"
            }
        })
        viewModel.loading.observe(this, Observer { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnSuggestMove.isEnabled = !loading
            binding.btnSolve.isEnabled = !loading
            binding.btnOcr.isEnabled = !loading
        })
        viewModel.error.observe(this, Observer { err ->
            err?.let {
                showPopup("Errore: $it", true)
                viewModel.clearError()
            }
        })
        viewModel.statusMessage.observe(this, Observer { msg ->
            msg?.let {
                showPopup(it, false)
                viewModel.clearStatus()
            }
        })
    }
}
