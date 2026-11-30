package com.sudoku.vision.util

data class AiBlock(val type: AiBlockType, val text: String)

enum class AiBlockType { HEADING, PARAGRAPH, BULLET, NUMBERED }

object AiExplanationParser {

    private val headingRegex = Regex("^#{1,6}\\s+(.+)$")
    private val bulletRegex = Regex("^[-•*]\\s+(.+)$")
    private val numberedRegex = Regex("^(\\d+)[.)]\\s+(.+)$")
    private val ruleRegex = Regex("^(-{3,}|\\*{3,}|_{3,})$")
    private val boldRegex = Regex("\\*\\*(.+?)\\*\\*|__(.+?)__")
    private val codeRegex = Regex("`([^`]+)`")
    private val linkRegex = Regex("\\[([^\\]]+)\\]\\([^)]+\\)")
    private val italicRegex = Regex("\\*([^*]+)\\*")
    private val underscoreRegex = Regex("_([^_]+)_")

    fun parse(raw: String): List<AiBlock> {
        val normalized = raw
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .replace("\\n", "\n")
            .replace("\\t", "    ")

        val blocks = mutableListOf<AiBlock>()
        val paragraph = StringBuilder()

        fun flushParagraph() {
            val text = paragraph.toString().trim()
            if (text.isNotEmpty()) {
                blocks += AiBlock(AiBlockType.PARAGRAPH, text)
            }
            paragraph.clear()
        }

        normalized.lines().forEach { source ->
            val line = source.trim()

            if (line.isEmpty() || ruleRegex.matches(line)) {
                flushParagraph()
                return@forEach
            }

            headingRegex.matchEntire(line)?.let { match ->
                flushParagraph()
                blocks += AiBlock(AiBlockType.HEADING, clean(match.groupValues[1]))
                return@forEach
            }

            numberedRegex.matchEntire(line)?.let { match ->
                flushParagraph()
                blocks += AiBlock(
                    AiBlockType.NUMBERED,
                    "${match.groupValues[1]}. ${clean(match.groupValues[2])}"
                )
                return@forEach
            }

            bulletRegex.matchEntire(line)?.let { match ->
                flushParagraph()
                blocks += AiBlock(AiBlockType.BULLET, clean(match.groupValues[1]))
                return@forEach
            }

            val content = if (line.startsWith("> ")) line.removePrefix("> ") else line
            if (paragraph.isNotEmpty()) paragraph.append(' ')
            paragraph.append(clean(content))
        }

        flushParagraph()

        if (blocks.isEmpty() && normalized.isNotBlank()) {
            blocks += AiBlock(AiBlockType.PARAGRAPH, clean(normalized))
        }

        return blocks
    }

    private fun clean(input: String): String {
        var value = input.trim()

        value = boldRegex.replace(value) { match ->
            match.groupValues[1].ifEmpty { match.groupValues[2] }
        }
        value = codeRegex.replace(value) { it.groupValues[1] }
        value = linkRegex.replace(value) { it.groupValues[1] }
        value = italicRegex.replace(value) { it.groupValues[1] }
        value = underscoreRegex.replace(value) { it.groupValues[1] }

        value = value
            .replace("**", "")
            .replace("__", "")
            .replace("`", "")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")

        return value.trim()
    }
}
