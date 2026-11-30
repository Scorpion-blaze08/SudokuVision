package com.sudoku.vision

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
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
import androidx.lifecycle.lifecycleScope
import com.sudoku.vision.databinding.ActivityMainBinding
import com.sudoku.vision.data.api.GeminiRepository
import com.sudoku.vision.ui.viewmodel.SudokuViewModel
import com.sudoku.vision.util.RichTextFormatter
import kotlinx.coroutines.launch
import com.sudoku.vision.util.ImageUtils
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: SudokuViewModel by viewModels()
    private val repo by lazy { GeminiRepository(this) }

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

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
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
            binding.btnExplain.visibility = View.GONE
        }
        binding.btnExplain.setOnClickListener { explainCurrentSudoku() }

        binding.bottomNav.setSelected(0)
        binding.bottomNav.onSectionSelected = { index ->
            when (index) {
                1 -> { startActivity(Intent(this, LessonsActivity::class.java)); finish() }
                2 -> { startActivity(Intent(this, GeneratorActivity::class.java)); finish() }
            }
        }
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

    private fun showPopup(message: String, isError: Boolean = false) {
        binding.popupText.text = message
        binding.popupContainer.background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = 20f * resources.displayMetrics.density
            setColor(if (isError) android.graphics.Color.parseColor("#7F1D1D") else android.graphics.Color.parseColor("#14532D"))
            setStroke((1f * resources.displayMetrics.density).toInt(), android.graphics.Color.parseColor("#2E3440"))
        }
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

    private fun explainCurrentSudoku() {
        val prefs = getSharedPreferences("tutor_prefs", Context.MODE_PRIVATE)
        val original = prefs.getString("last_original", null)
        val solved = prefs.getString("last_solved", null)
        if (original == null || solved == null) {
            showPopup("Nessun Sudoku risolto da spiegare.", true)
            return
        }
        val progress = android.widget.ProgressBar(this)
        val loadingDialog = AlertDialog.Builder(this)
            .setTitle("Spiegazione in corso...")
            .setView(progress)
            .setCancelable(false)
            .create()
        loadingDialog.show()
        lifecycleScope.launch {
            val result = if (repo.hasApiKey()) repo.explainSolution(original, solved) else Result.failure(Exception("no key"))
            loadingDialog.dismiss()
            val text = result.getOrElse {
                "Senza API Key non posso generare la spiegazione. Ecco un consiglio: cerca naked singles e hidden singles."
            }
            showExplanationDialog(text)
        }
    }

    private fun showExplanationDialog(text: String) {
        val view = layoutInflater.inflate(R.layout.dialog_explanation, null)
        val dialog = android.app.Dialog(this).apply {
            setContentView(view)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        view.findViewById<android.widget.TextView>(R.id.txtDialogBody).text =
            RichTextFormatter.format(
                raw = text,
                textColor = ContextCompat.getColor(this, R.color.text_secondary),
                accentColor = ContextCompat.getColor(this, R.color.primary_light)
            )
        view.findViewById<android.widget.Button>(R.id.btnDialogClose).setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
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
                val original = viewModel.grid.value
                getSharedPreferences("tutor_prefs", Context.MODE_PRIVATE).edit()
                    .putString("last_original", original?.toJson())
                    .putString("last_solved", solved.toJson())
                    .apply()
                binding.btnExplain.visibility = View.VISIBLE
                showPopup("Sudoku risolto! Premi 'Spiegami' per la spiegazione.", false)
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
            binding.loadingOverlay.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnSuggestMove.isEnabled = !loading
            binding.btnSolve.isEnabled = !loading
            binding.btnOcr.isEnabled = !loading
            binding.btnTakePhoto.isEnabled = !loading
            binding.btnPickGallery.isEnabled = !loading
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
