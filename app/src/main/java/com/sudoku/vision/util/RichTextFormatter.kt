package com.sudoku.vision.util

import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import androidx.annotation.ColorInt

object RichTextFormatter {

    private val boldRegex = Regex("\\*\\*(.+?)\\*\\*")
    private val headingRegex = Regex("^#{1,3}\\s+")
    private val bulletRegex = Regex("^[-•]\\s+")

    fun format(
        raw: String,
        @ColorInt textColor: Int,
        @ColorInt accentColor: Int
    ): Spanned {
        val out = SpannableStringBuilder()

        raw.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .forEach { line ->
                when {
                    line.startsWith("#") -> {
                        appendLine(
                            out = out,
                            text = line.replace(headingRegex, ""),
                            textColor = accentColor,
                            accentColor = accentColor,
                            heading = true
                        )
                    }
                    line.startsWith("- ") || line.startsWith("• ") -> {
                        appendLine(
                            out = out,
                            text = "• ${line.replace(bulletRegex, "")}",
                            textColor = textColor,
                            accentColor = accentColor,
                            heading = false
                        )
                    }
                    else -> appendLine(out, line, textColor, accentColor, false)
                }
                out.append('\n')
            }

        return out
    }

    private fun appendLine(
        out: SpannableStringBuilder,
        text: String,
        @ColorInt textColor: Int,
        @ColorInt accentColor: Int,
        heading: Boolean
    ) {
        val clean = StringBuilder()
        val boldRanges = mutableListOf<Pair<Int, Int>>()
        var cursor = 0

        boldRegex.findAll(text).forEach { match ->
            clean.append(text.substring(cursor, match.range.first))
            val start = clean.length
            clean.append(match.groupValues[1])
            boldRanges += start to clean.length
            cursor = match.range.last + 1
        }
        clean.append(text.substring(cursor))

        val lineStart = out.length
        out.append(clean.toString())
        val lineEnd = out.length

        out.setSpan(
            ForegroundColorSpan(textColor),
            lineStart,
            lineEnd,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        if (heading) {
            out.setSpan(
                StyleSpan(Typeface.BOLD),
                lineStart,
                lineEnd,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            out.setSpan(
                RelativeSizeSpan(1.12f),
                lineStart,
                lineEnd,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        boldRanges.forEach { (start, end) ->
            out.setSpan(
                StyleSpan(Typeface.BOLD),
                lineStart + start,
                lineStart + end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            out.setSpan(
                ForegroundColorSpan(accentColor),
                lineStart + start,
                lineStart + end,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
    }
}
