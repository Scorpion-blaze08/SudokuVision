package com.sudoku.vision

import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.sudoku.vision.data.lesson.LessonCatalog
import com.sudoku.vision.databinding.ActivityLessonsBinding
import com.sudoku.vision.databinding.ItemLessonBinding

class LessonsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLessonsBinding
    private val prefs by lazy { getSharedPreferences("tutor_prefs", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLessonsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.setSelected(1)
        binding.bottomNav.onSectionSelected = { index ->
            when (index) {
                0 -> { startActivity(Intent(this, MainActivity::class.java)); finish() }
                2 -> { startActivity(Intent(this, GeneratorActivity::class.java)); finish() }
            }
        }

        binding.progressLessons.max = LessonCatalog.lessons.size
    }

    override fun onResume() {
        super.onResume()
        renderLessons()
    }

    private fun dp(value: Float): Int = (value * resources.displayMetrics.density).toInt()

    private fun color(res: Int): Int = ContextCompat.getColor(this, res)

    private fun completedSet(): Set<String> =
        prefs.getStringSet("completed", emptySet()) ?: emptySet()

    private fun isUnlocked(index: Int): Boolean {
        if (index == 0) return true
        return completedSet().contains(LessonCatalog.lessons[index - 1].title)
    }

    private fun renderLessons() {
        val completed = completedSet()
        binding.txtXp.text = "XP: ${prefs.getInt("xp", 0)}"
        binding.txtProgress.text = "${completed.size}/${LessonCatalog.lessons.size} lezioni"
        binding.progressLessons.progress = completed.size

        binding.lessonContainer.removeAllViews()
        LessonCatalog.lessons.forEachIndexed { index, content ->
            val locked = !isUnlocked(index)
            val done = completed.contains(content.title)

            val item = ItemLessonBinding.inflate(layoutInflater, binding.lessonContainer, false)
            item.lessonNumber.text = String.format("%02d", index + 1)
            item.lessonTitle.text = content.title
            item.lessonMeta.text = if (locked) {
                getString(R.string.lesson_locked_msg)
            } else {
                getString(R.string.lesson_meta_template, content.durationMin, content.questions.size)
            }

            val statusRes = when {
                locked -> R.string.lesson_status_locked to R.color.error
                done -> R.string.lesson_status_done to R.color.success
                else -> R.string.lesson_status_todo to R.color.text_secondary
            }
            item.lessonStatus.text = getString(statusRes.first)
            item.lessonStatus.setTextColor(color(statusRes.second))
            item.lessonStatus.background = GradientDrawable().apply {
                cornerRadius = dp(10f).toFloat()
                setColor(color(R.color.surface_variant))
                setStroke(dp(1f), color(statusRes.second))
            }

            item.lessonNumber.background = GradientDrawable().apply {
                cornerRadius = dp(10f).toFloat()
                setColor(color(if (done) R.color.success_bg else R.color.primary_dark))
            }

            item.root.setOnClickListener {
                if (locked) {
                    Toast.makeText(
                        this,
                        getString(R.string.lesson_locked_msg),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    startActivity(
                        Intent(this, LessonActivity::class.java)
                            .putExtra(LessonActivity.EXTRA_LESSON_INDEX, index)
                    )
                }
            }

            binding.lessonContainer.addView(
                item.root,
                android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                    android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12f) }
            )
        }
    }
}
