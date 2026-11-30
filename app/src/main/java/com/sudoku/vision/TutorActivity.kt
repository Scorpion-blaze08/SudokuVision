package com.sudoku.vision

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.Result
import androidx.lifecycle.lifecycleScope
import com.sudoku.vision.data.api.GeminiRepository
import kotlinx.coroutines.launch

class TutorActivity : AppCompatActivity() {

    private val repo by lazy { GeminiRepository(this) }
    private val prefs by lazy { getSharedPreferences("tutor_prefs", MODE_PRIVATE) }

    private val lessons = listOf(
        "Cos'è un Sudoku e le regole base",
        "Naked Singles: cella con un solo candidato",
        "Hidden Singles: numero in una sola cella",
        "Eliminazione per riga, colonna e blocco",
        "Strategie avanzate: coppie e terne nude",
        "X-Wing e Swordfish (avanzato)"
    )

    private val fallback = mapOf(
        "Cos'è un Sudoku e le regole base" to
            "Un Sudoku è una griglia 9x9 divisa in 9 blocchi 3x3. Ogni riga, colonna e blocco deve contenere i numeri da 1 a 9 senza ripetizioni.",
        "Naked Singles: cella con un solo candidato" to
            "Se una cella vuota ha un solo numero possibile, quel numero è obbligatorio. È la mossa più semplice.",
        "Hidden Singles: numero in una sola cella" to
            "Un numero può essere inserito in una cella se è l'unico posto in cui quel numero può andare nella sua riga, colonna o blocco.",
        "Eliminazione per riga, colonna e blocco" to
            "Quando un numero è presente in una riga/colonna/blocco, può essere eliminato come candidato dalle altre celle della stessa unità.",
        "Strategie avanzate: coppie e terne nude" to
            "Se due celle in una stessa unità hanno gli stessi due candidati, quei due numeri non possono apparire altrove nell'unità.",
        "X-Wing e Swordfish (avanzato)" to
            "Tecniche avanzate basate su pattern di candidati che si ripetono su righe e colonne, permettendo eliminazioni multiple."
    )

    private lateinit var container: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var progressText: TextView
    private lateinit var xpText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = ScrollView(this)
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "🎓 Tutor Sudoku"
            textSize = 24f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(0, 0, 0, 8)
        }
        container.addView(title)

        xpText = TextView(this).apply {
            text = "XP: ${prefs.getInt("xp", 0)}"
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#FFD54F"))
            setPadding(0, 0, 0, 8)
        }
        container.addView(xpText)

        progressText = TextView(this).apply {
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#BBBBBB"))
            setPadding(0, 0, 0, 8)
        }
        container.addView(progressText)

        val pBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = lessons.size
            progress = completedCount()
        }
        container.addView(pBar)
        progressBar = pBar

        val analyzeBtn = Button(this).apply {
            text = "📊 Analizza l'ultimo Sudoku risolto"
            setOnClickListener { analyzeLastSolved() }
        }
        container.addView(analyzeBtn, lp())

        val divider = View(this).apply {
            setBackgroundColor(android.graphics.Color.parseColor("#333333"))
        }
        container.addView(divider, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 2
        ).apply { topMargin = 16; bottomMargin = 16 })

        lessons.forEachIndexed { index, lesson ->
            val btn = Button(this).apply {
                text = lessonLabel(index, lesson)
                setOnClickListener { openLesson(index, lesson) }
            }
            container.addView(btn, lp())
        }

        val back = Button(this).apply {
            text = "Indietro"
            setOnClickListener { finish() }
        }
        container.addView(back, lp())

        root.addView(container)
        root.setBackgroundColor(android.graphics.Color.parseColor("#121212"))
        setContentView(root)

        updateProgress()

        if (intent.getBooleanExtra("analyze_last", false)) {
            analyzeLastSolved()
        }
    }

    private fun lp() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 12 }

    private fun completedSet(): Set<String> =
        prefs.getStringSet("completed", emptySet()) ?: emptySet()

    private fun completedCount() = completedSet().size

    private fun isUnlocked(index: Int): Boolean {
        if (index == 0) return true
        return completedSet().contains(lessons[index - 1])
    }

    private fun lessonLabel(index: Int, lesson: String): String {
        val completed = completedSet().contains(lesson)
        val locked = !isUnlocked(index)
        return when {
            locked -> "🔒 ${index + 1}. $lesson"
            completed -> "✅ ${index + 1}. $lesson"
            else -> "▶️ ${index + 1}. $lesson"
        }
    }

    private fun updateProgress() {
        progressText.text = "Progresso: ${completedCount()}/${lessons.size} lezioni"
        progressBar.progress = completedCount()
        xpText.text = "XP: ${prefs.getInt("xp", 0)}"
    }

    private fun openLesson(index: Int, topic: String) {
        if (!isUnlocked(index)) {
            AlertDialog.Builder(this)
                .setTitle("Lezione bloccata")
                .setMessage("Completa la lezione precedente per sbloccare questa.")
                .setPositiveButton("OK", null)
                .show()
            return
        }
        val progress = ProgressBar(this).apply { visibility = View.VISIBLE }
        // show loading dialog
        val loadingDialog = AlertDialog.Builder(this)
            .setTitle("Caricamento...")
            .setView(progress)
            .setCancelable(false)
            .create()
        loadingDialog.show()

        lifecycleScope.launch {
            val result = if (repo.hasApiKey()) repo.explainTopic(topic) else Result.failure(Exception("no key"))
            loadingDialog.dismiss()
            val text = result.getOrElse { fallback[topic] ?: "Lezione non disponibile." }
            AlertDialog.Builder(this@TutorActivity)
                .setTitle(topic)
                .setMessage(text)
                .setPositiveButton("Ho capito! (+10 XP)") { _, _ ->
                    if (!completedSet().contains(topic)) {
                        val newSet = completedSet().toMutableSet().apply { add(topic) }
                        prefs.edit()
                            .putStringSet("completed", newSet)
                            .putInt("xp", prefs.getInt("xp", 0) + 10)
                            .apply()
                        updateProgress()
                        // refresh button labels
                        recreate()
                    }
                }
                .setNegativeButton("Chiudi", null)
                .show()
        }
    }

    private fun analyzeLastSolved() {
        val original = prefs.getString("last_original", null)
        val solved = prefs.getString("last_solved", null)
        if (original == null || solved == null) {
            AlertDialog.Builder(this)
                .setTitle("Nessun Sudoku")
                .setMessage("Risolvi prima un Sudoku per analizzarlo.")
                .setPositiveButton("OK", null)
                .show()
            return
        }
        val progress = ProgressBar(this)
        val loadingDialog = AlertDialog.Builder(this)
            .setTitle("Analisi in corso...")
            .setView(progress)
            .setCancelable(false)
            .create()
        loadingDialog.show()

        lifecycleScope.launch {
            val result = if (repo.hasApiKey()) repo.explainSolution(original, solved) else Result.failure(Exception("no key"))
            loadingDialog.dismiss()
            val text = result.getOrElse {
                "Non è possibile analizzare senza API Key. Ecco un consiglio generico: cerca naked singles e hidden singles."
            }
            AlertDialog.Builder(this@TutorActivity)
                .setTitle("Analisi del tuo Sudoku")
                .setMessage(text)
                .setPositiveButton("OK", null)
                .show()
        }
    }
}