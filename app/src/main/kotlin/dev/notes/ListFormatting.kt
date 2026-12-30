package dev.notes

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

const val BULLET = '•'
const val CHECK_OFF = '☐'
const val CHECK_ON = '☑'
const val SUBTITLE_MARKER = '≡'
const val SUBTITLE_PREFIX = "$SUBTITLE_MARKER "

private fun isMarker(c: Char) = c == BULLET || c == CHECK_OFF || c == CHECK_ON || c == SUBTITLE_MARKER

/** True if the paragraph starting at [lineStart] begins with a list marker followed by a space. */
private fun hasMarker(text: String, lineStart: Int) =
    lineStart + 1 < text.length && isMarker(text[lineStart]) && text[lineStart + 1] == ' '

private fun TextFieldValue.replaced(start: Int, end: Int, with: String, cursor: Int) =
    TextFieldValue(text.replaceRange(start, end, with), TextRange(cursor))

/**
 * Turns typed shortcuts into list items. The first line is the title and is never converted.
 * "- " or "* " becomes a bullet, "-- " a checkbox; Enter continues a list and Enter on an empty item ends it.
 */
fun applyListRules(old: TextFieldValue, new: TextFieldValue): TextFieldValue {
    if (!old.selection.collapsed || !new.selection.collapsed) return new
    val t = new.text
    val cur = new.selection.start
    val delta = t.length - old.text.length

    if (delta == 1 && cur > 0 && t.removeRange(cur - 1, cur) == old.text) {
        val lineStart = t.lastIndexOf('\n', cur - 2) + 1
        if (lineStart == 0) return new
        when (t[cur - 1]) {
            ' ' -> {
                val marker = when (t.substring(lineStart, cur - 1)) {
                    "-", "*" -> BULLET
                    "--" -> CHECK_OFF
                    else -> return new
                }
                return new.replaced(lineStart, cur, "$marker ", lineStart + 2)
            }
            '\n' -> {
                if (!hasMarker(t, lineStart)) return new
                val prev = t.substring(lineStart, cur - 1)
                if (prev.length == 2) return new.replaced(lineStart, cur, "", lineStart)
                val next = if (prev[0] == BULLET) BULLET else CHECK_OFF
                return new.replaced(cur, cur, "$next ", cur + 2)
            }
        }
    } else if (delta == -1 && cur > 0) {
        // Backspacing a marker's space removes the lone marker too.
        val lineStart = t.lastIndexOf('\n', cur - 1) + 1
        val lineEnd = t.indexOf('\n', lineStart).let { if (it < 0) t.length else it }
        if (lineStart > 0 && lineEnd - lineStart == 1 && isMarker(t[lineStart])) return new.replaced(lineStart, lineEnd, "", lineStart)
    }
    return new
}

/** Flips the checkbox at the start of the paragraph beginning at [lineStart]; null if it isn't a checkbox. */
fun toggleCheckboxAt(text: String, lineStart: Int): String? {
    if (lineStart >= text.length) return null
    val flipped = when (text[lineStart]) { CHECK_OFF -> CHECK_ON; CHECK_ON -> CHECK_OFF; else -> return null }
    return text.replaceRange(lineStart, lineStart + 1, flipped.toString())
}

private const val TEXT_RAISE = 0.3f

fun noteTransformation(titleStyle: SpanStyle, titleLineHeight: TextUnit, markerColor: Color, doneColor: Color) = VisualTransformation { input ->
    val text = input.text
    val styled = buildAnnotatedString {
        append(input)
        val firstEnd = text.indexOf('\n').let { if (it < 0) text.length else it }
        addStyle(titleStyle, 0, firstEnd)
        // The title is larger than body text, so it needs its own line height or it gets cramped.
        addStyle(ParagraphStyle(lineHeight = titleLineHeight), 0, firstEnd)
        var start = firstEnd + 1
        while (start in 1..text.length) {
            val end = text.indexOf('\n', start).let { if (it < 0) text.length else it }
            if (hasMarker(text, start)) {
                when (text[start]) {
                    BULLET -> addStyle(SpanStyle(color = markerColor, fontWeight = FontWeight.Bold), start, start + 1)
                    SUBTITLE_MARKER -> addStyle(SpanStyle(fontWeight = FontWeight.Medium, fontSize = titleStyle.fontSize?.times(0.7f) ?: titleStyle.fontSize), start + 2, end)
                    else -> {
                        // 32sp glyph; the fixed line height keeps it from stretching the line.
                        addStyle(SpanStyle(color = markerColor, fontWeight = FontWeight.Bold, fontSize = 32.sp), start, start + 1)
                        addStyle(SpanStyle(baselineShift = BaselineShift(TEXT_RAISE)), start + 1, end)
                        if (text[start] == CHECK_ON) addStyle(SpanStyle(color = doneColor, textDecoration = TextDecoration.LineThrough), start + 2, end)
                    }
                }
            }
            start = end + 1
        }
    }
    TransformedText(styled, OffsetMapping.Identity)
}
