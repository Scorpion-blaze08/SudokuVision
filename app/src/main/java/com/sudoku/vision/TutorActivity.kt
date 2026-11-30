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
import androidx.lifecycle.lifecycleScope
import com.sudoku.vision.data.api.GeminiRepository
import kotlinx.coroutines.launch

class TutorActivity : AppCompatActivity() {

    private val repo by lazy { GeminiRepository(this) }

    private val lessons = listOf(
        "Cos'è un Sudoku e le regole base",
        "Naked Singles: cella con un solo candidato",
        "Hidden Singles: numero che può andare in una sola cella",
        "Eliminazione per riga, colonna e blocco",
        "Strategie avanzate: coppie e terne nude"
    )

    private val fallback = mapOf(
        "Cos'è un Sudoku e le regole base" to
            "Un Sudoku è una griglia 9x9 divisa in 9 blocchi 3x3. Ogni riga, colonna e blocco deve contenere i numeri da 1 a 9 senza ripetizioni. Le celle vuote vanno riempite rispettando queste regole.",
        "Naked Singles: cella con un solo candidato" to
            "Se una cella vuota ha un solo numero possibile (tutti gli altri sono già presenti nella sua riga, colonna o blocco), quel numero è obbligatorio. È la mossa più semplice.",
        "Hidden Singles: numero che può andare in una sola cella" to
            "Un numero può essere inserito in una cella se è l'unico posto in cui quel numero può andare nella sua riga, colonna o blocco, anche se la cella ha altri candidati.",
        "Eliminazione per riga, colonna e blocco" to
            "Quando un numero è presente in una riga/colonna/blocco, può essere eliminato come candidato dalle altre celle della stessa riga/colonna/blocco.",
        "Strategie avanzate: coppie e terne nude" to
            "Se due celle in una stessa unità hanno gli stessi due candidati, quei due numeri non possono apparire altrove nell'unità. Stessa logica per terne."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = ScrollView(this)
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "Tutor Sudoku (stile Duolingo)"
            textSize = 22f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(0, 0, 0, 24)
        }
        container.addView(title)

        val progress = ProgressBar(this).apply { visibility = View.GONE }
        container.addView(progress)

        lessons.forEach { lesson ->
            val btn = Button(this).apply {
                text = lesson
                setOnClickListener { openLesson(lesson, progress) }
            }
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16 }
            container.addView(btn, lp)
        }

        val back = Button(this).apply {
            text = "Indietro"
            setOnClickListener { finish() }
        }
        container.addView(back)

        root.addView(container)
        setContentView(root)
        root.setBackgroundColor(android.graphics.Color.parseColor("#121212"))
    }

    private fun openLesson(topic: String, progress: ProgressBar) {
        progress.visibility = View.VISIBLE
        lifecycleScope.launch {
            val result = if (repo.hasApiKey()) repo.explainTopic(topic) else Result.failure(Exception("no key"))
            progress.visibility = View.GONE
            val text = result.getOrElse { fallback[topic] ?: "Lezione non disponibile." }
            AlertDialog.Builder(this@TutorActivity)
                .setTitle(topic)
                .setMessage(text)
                .setPositiveButton("OK", null)
                .show()
        }
    }
}