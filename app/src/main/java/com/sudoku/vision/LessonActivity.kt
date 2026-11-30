package com.sudoku.vision

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.sudoku.vision.data.api.GeminiRepository
import com.sudoku.vision.data.lesson.LessonAccent
import com.sudoku.vision.data.lesson.LessonBlock
import com.sudoku.vision.data.lesson.LessonCatalog
import com.sudoku.vision.data.lesson.LessonContent
import com.sudoku.vision.databinding.ActivityLessonBinding
import com.sudoku.vision.util.AiBlock
import com.sudoku.vision.util.AiBlockType
import com.sudoku.vision.util.AiExplanationParser
import kotlinx.coroutines.launch

class LessonActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_LESSON_INDEX = "com.sudoku.vision.extra.LESSON_INDEX"
    }

    private lateinit var binding: ActivityLessonBinding
    private val prefs by lazy { getSharedPreferences("tutor_prefs", Context.MODE_PRIVATE) }
    private val repo by lazy { GeminiRepository(this) }

    private lateinit var lesson: LessonContent
    private var lessonIndex = 0
    private var currentQuestion = 0
    private var correctCount = 0
    private var answered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        super.onCreate(savedInstanceState)

        binding = ActivityLessonBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lessonIndex = intent.getIntExtra(EXTRA_LESSON_INDEX, 0)
            .coerceIn(0, LessonCatalog.lessons.lastIndex)
        lesson = LessonCatalog.lessons[lessonIndex]

        binding.btnBack.setOnClickListener { finish() }
        binding.btnStartQuiz.setOnClickListener { startQuiz() }
        binding.btnAi.setOnClickListener { showAiDeepDive() }
        binding.btnNextQuiz.setOnClickListener {
            if (currentQuestion < lesson.questions.lastIndex) {
                currentQuestion++
                renderQuestion()
            } else {
                showResult()
            }
        }
        binding.btnRetry.setOnClickListener { startQuiz() }
        binding.btnReview.setOnClickListener { showExplanation() }
        binding.btnFinish.setOnClickListener { finish() }

        showExplanation()
    }

    private fun dp(value: Float): Int = (value * resources.displayMetrics.density).toInt()

    private fun color(res: Int): Int = ContextCompat.getColor(this, res)

    private fun accentColor(accent: LessonAccent): Int = color(
        when (accent) {
            LessonAccent.PRIMARY -> R.color.primary
            LessonAccent.SECONDARY -> R.color.secondary
            LessonAccent.ACCENT -> R.color.accent
            LessonAccent.SUCCESS -> R.color.success
            LessonAccent.WARNING -> R.color.warning
        }
    )

    private fun showExplanation() {
        binding.explanationPanel.visibility = View.VISIBLE
        binding.quizPanel.visibility = View.GONE
        binding.resultPanel.visibility = View.GONE

        binding.txtStep.text = "1 / 3"
        binding.progressLesson.progress = 1

        binding.txtLessonTitle.text = lesson.title
        binding.txtKicker.text = lesson.kicker
        binding.txtLessonHeading.text = lesson.title
        binding.txtLevel.text = lesson.level
        binding.txtDuration.text = "${lesson.durationMin} min"
        binding.txtObjective.text = lesson.objective

        binding.explanationContainer.removeAllViews()
        lesson.blocks.forEach { addBlock(it) }
    }

    private fun addBlock(block: LessonBlock) {
        when (block) {
            is LessonBlock.Section -> addSection(block)
            is LessonBlock.Example -> addCallout(
                label = block.title,
                body = block.body,
                labelColorRes = R.color.primary_light,
                strokeColorRes = R.color.primary
            )
            is LessonBlock.Tip -> addCallout(
                label = block.title,
                body = block.body,
                labelColorRes = R.color.success,
                strokeColorRes = R.color.success
            )
        }
    }

    private fun addSection(section: LessonBlock.Section) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardDrawable()
            setPadding(dp(16f), dp(16f), dp(16f), dp(16f))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val bar = View(this).apply {
            background = GradientDrawable().apply {
                cornerRadius = dp(2f).toFloat()
                setColor(accentColor(section.accent))
            }
            layoutParams = LinearLayout.LayoutParams(dp(4f), dp(20f)).apply {
                rightMargin = dp(10f)
            }
        }
        header.addView(bar)
        header.addView(TextView(this).apply {
            text = section.title
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(color(R.color.text_primary))
        })
        card.addView(header)

        card.addView(TextView(this).apply {
            text = section.body
            textSize = 13.5f
            setTextColor(color(R.color.text_secondary))
            setLineSpacing(dp(4f).toFloat(), 1f)
            setPadding(0, dp(8f), 0, 0)
        })

        section.bullets.forEach { bullet ->
            card.addView(TextView(this).apply {
                text = "•   $bullet"
                textSize = 13f
                setTextColor(color(R.color.text_secondary))
                setPadding(dp(8f), dp(4f), 0, 0)
            })
        }

        addToExplanation(card)
    }

    private fun addCallout(label: String, body: String, labelColorRes: Int, strokeColorRes: Int) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(16f).toFloat()
                setColor(color(R.color.surface_raised))
                setStroke(dp(1f), color(strokeColorRes))
            }
            setPadding(dp(16f), dp(14f), dp(16f), dp(14f))
        }

        card.addView(TextView(this).apply {
            text = label
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(color(labelColorRes))
        })
        card.addView(TextView(this).apply {
            text = body
            textSize = 13.5f
            setTextColor(color(R.color.text_primary))
            setLineSpacing(dp(4f).toFloat(), 1f)
            setPadding(0, dp(8f), 0, 0)
        })

        addToExplanation(card)
    }

    private fun addToExplanation(view: View) {
        binding.explanationContainer.addView(
            view,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12f) }
        )
    }

    private fun cardDrawable(): GradientDrawable = GradientDrawable().apply {
        cornerRadius = dp(16f).toFloat()
        setColor(color(R.color.surface))
        setStroke(dp(1f), color(R.color.stroke))
    }

    private fun showAiDeepDive() {
        binding.aiCard.visibility = View.VISIBLE
        binding.aiContentContainer.visibility = View.GONE
        binding.txtAi.visibility = View.VISIBLE

        if (!repo.hasApiKey()) {
            binding.aiProgress.visibility = View.GONE
            binding.txtAi.text = getString(R.string.lesson_ai_unavailable)
            return
        }

        binding.btnAi.isEnabled = false
        binding.aiProgress.visibility = View.VISIBLE
        binding.txtAi.text = getString(R.string.lesson_ai_loading)

        lifecycleScope.launch {
            val result = repo.explainTopic(lesson.title)
            binding.btnAi.isEnabled = true
            binding.aiProgress.visibility = View.GONE

            if (result.isFailure) {
                binding.txtAi.visibility = View.VISIBLE
                binding.txtAi.text = getString(R.string.lesson_ai_error)
                return@launch
            }

            val blocks = AiExplanationParser.parse(result.getOrThrow())
            if (blocks.isEmpty()) {
                binding.txtAi.visibility = View.VISIBLE
                binding.txtAi.text = getString(R.string.lesson_ai_error)
                return@launch
            }

            binding.txtAi.visibility = View.GONE
            renderAiBlocks(blocks)
        }
    }

    private fun renderAiBlocks(blocks: List<AiBlock>) {
        binding.aiContentContainer.removeAllViews()
        blocks.forEach { block ->
            when (block.type) {
                AiBlockType.HEADING -> addAiHeading(block.text)
                AiBlockType.PARAGRAPH -> addAiParagraph(block.text)
                AiBlockType.BULLET -> addAiBullet(block.text, null)
                AiBlockType.NUMBERED -> {
                    val number = block.text.substringBefore(". ")
                    val body = block.text.substringAfter(". ")
                    addAiBullet(body, number)
                }
            }
        }
        binding.aiContentContainer.visibility = View.VISIBLE
    }

    private fun addAiHeading(text: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(6f), 0, dp(2f))
        }
        row.addView(View(this).apply {
            background = GradientDrawable().apply {
                cornerRadius = dp(2f).toFloat()
                setColor(color(R.color.primary_light))
            }
            layoutParams = LinearLayout.LayoutParams(dp(4f), dp(18f)).apply {
                rightMargin = dp(8f)
            }
        })
        row.addView(TextView(this).apply {
            this.text = text
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(color(R.color.primary_light))
        })
        addAiView(row, 4f)
    }

    private fun addAiParagraph(text: String) {
        addAiView(TextView(this).apply {
            this.text = text
            textSize = 13.5f
            setTextColor(color(R.color.text_secondary))
            setLineSpacing(dp(4f).toFloat(), 1f)
            setPadding(0, 0, 0, dp(6f))
        }, 2f)
    }

    private fun addAiBullet(text: String, number: String?) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
            setPadding(0, dp(4f), 0, 0)
        }
        row.addView(TextView(this).apply {
            this.text = number?.let { "$it." } ?: "•"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(color(R.color.primary_light))
            layoutParams = LinearLayout.LayoutParams(dp(24f), LinearLayout.LayoutParams.WRAP_CONTENT)
        })
        row.addView(TextView(this).apply {
            this.text = text
            textSize = 13.5f
            setTextColor(color(R.color.text_primary))
            setLineSpacing(dp(3f).toFloat(), 1f)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        })
        addAiView(row, 2f)
    }

    private fun addAiView(view: View, bottomMarginDp: Float) {
        binding.aiContentContainer.addView(
            view,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(bottomMarginDp) }
        )
    }

    private fun startQuiz() {
        currentQuestion = 0
        correctCount = 0

        binding.explanationPanel.visibility = View.GONE
        binding.quizPanel.visibility = View.VISIBLE
        binding.resultPanel.visibility = View.GONE

        binding.txtStep.text = "2 / 3"
        binding.progressLesson.progress = 2

        renderQuestion()
    }

    private fun renderQuestion() {
        val question = lesson.questions[currentQuestion]
        answered = false

        binding.txtQuestionCounter.text =
            getString(R.string.lesson_question_counter, currentQuestion + 1, lesson.questions.size)
        binding.progressQuiz.max = lesson.questions.size
        binding.progressQuiz.progress = currentQuestion + 1
        binding.txtQuestion.text = question.prompt
        binding.feedbackCard.visibility = View.GONE
        binding.btnNextQuiz.visibility = View.GONE

        binding.answersContainer.removeAllViews()
        question.options.forEachIndexed { index, option ->
            val button = Button(this).apply {
                text = "${('A'.code + index).toChar()})  $option"
                isAllCaps = false
                textSize = 14f
                background = defaultOptionDrawable()
                setTextColor(color(R.color.text_primary))
                setOnClickListener { onAnswerSelected(index, question) }
            }
            binding.answersContainer.addView(
                button,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10f) }
            )
        }
    }

    private fun onAnswerSelected(index: Int, question: com.sudoku.vision.data.lesson.QuizQuestion) {
        if (answered) return
        answered = true

        val isCorrect = index == question.correctIndex
        if (isCorrect) correctCount++

        for (i in 0 until binding.answersContainer.childCount) {
            val button = binding.answersContainer.getChildAt(i) as Button
            button.isEnabled = false
            when {
                i == question.correctIndex -> {
                    button.background = optionDrawable(R.color.success_bg, R.color.success)
                    button.setTextColor(color(R.color.white))
                }
                i == index -> {
                    button.background = optionDrawable(R.color.error_bg, R.color.error)
                    button.setTextColor(color(R.color.white))
                }
                else -> {
                    button.background = defaultOptionDrawable()
                    button.setTextColor(color(R.color.text_secondary))
                }
            }
        }

        binding.feedbackCard.visibility = View.VISIBLE
        binding.feedbackCard.setBackgroundResource(
            if (isCorrect) R.drawable.bg_feedback_correct else R.drawable.bg_feedback_wrong
        )
        binding.txtFeedbackTitle.text = getString(
            if (isCorrect) R.string.lesson_feedback_correct else R.string.lesson_feedback_wrong
        )
        binding.txtFeedbackTitle.setTextColor(
            color(if (isCorrect) R.color.success else R.color.error)
        )
        binding.txtFeedbackBody.text = question.explanation

        binding.btnNextQuiz.visibility = View.VISIBLE
        binding.btnNextQuiz.text = getString(
            if (currentQuestion == lesson.questions.lastIndex) {
                R.string.lesson_see_result
            } else {
                R.string.lesson_next_question
            }
        )
    }

    private fun defaultOptionDrawable(): GradientDrawable =
        optionDrawable(R.color.surface_variant, R.color.stroke)

    private fun optionDrawable(fillRes: Int, strokeRes: Int): GradientDrawable =
        GradientDrawable().apply {
            cornerRadius = dp(14f).toFloat()
            setColor(color(fillRes))
            setStroke(dp(1f), color(strokeRes))
        }

    private fun showResult() {
        val total = lesson.questions.size
        val passingScore = (total + 1) / 2
        val passed = correctCount >= passingScore

        val completedKey = "completed"
        val completed = prefs.getStringSet(completedKey, emptySet()) ?: emptySet()
        val alreadyCompleted = completed.contains(lesson.title)
        var xpEarned = 0

        if (passed) {
            if (!alreadyCompleted) {
                xpEarned = 10 + correctCount * 5
                prefs.edit()
                    .putStringSet(completedKey, completed.toMutableSet().apply { add(lesson.title) })
                    .putInt("xp", prefs.getInt("xp", 0) + xpEarned)
                    .putInt("score_$lessonIndex", correctCount)
                    .apply()
            } else {
                prefs.edit()
                    .putInt(
                        "score_$lessonIndex",
                        maxOf(prefs.getInt("score_$lessonIndex", 0), correctCount)
                    )
                    .apply()
            }
        }

        binding.quizPanel.visibility = View.GONE
        binding.resultPanel.visibility = View.VISIBLE
        binding.txtStep.text = "3 / 3"
        binding.progressLesson.progress = 3

        binding.txtResultIcon.text = if (passed) "🎉" else "💪"
        binding.txtResultTitle.text = getString(
            if (passed) R.string.lesson_result_passed else R.string.lesson_result_failed
        )
        binding.txtResultScore.text =
            getString(R.string.lesson_result_score, correctCount, total)
        binding.txtResultXp.text = when {
            xpEarned > 0 -> getString(R.string.lesson_result_xp, xpEarned)
            passed -> getString(R.string.lesson_result_already)
            else -> getString(R.string.lesson_result_retry_hint)
        }
        binding.btnRetry.visibility = View.VISIBLE
    }
}
