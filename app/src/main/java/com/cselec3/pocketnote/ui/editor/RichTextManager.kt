package com.cselec3.pocketnote.ui.editor

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp

// ─── Active style state (drives toolbar highlight) ────────────────────────────

data class ActiveStyles(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val headingLevel: Int? = null   // 1, 2, or 3; null = body text
)

fun getActiveStyles(value: TextFieldValue): ActiveStyles {
    val annotated = value.annotatedString
    if (annotated.text.isEmpty()) return ActiveStyles()

    // For a collapsed cursor inspect the character just before it;
    // for a selection check spans that fully cover it.
    val spans = if (value.selection.collapsed) {
        val checkPos = (value.selection.start - 1).coerceAtLeast(0)
        annotated.spanStyles.filter { it.start <= checkPos && it.end > checkPos }
    } else {
        val sel = value.selection
        annotated.spanStyles.filter { it.start <= sel.min && it.end >= sel.max }
    }

    return ActiveStyles(
        bold      = spans.any { it.item.fontWeight == FontWeight.Bold },
        italic    = spans.any { it.item.fontStyle  == FontStyle.Italic },
        underline = spans.any {
            it.item.textDecoration?.contains(TextDecoration.Underline) == true
        },
        headingLevel = when {
            spans.any { it.item.fontSize == 28.sp } -> 1
            spans.any { it.item.fontSize == 22.sp } -> 2
            spans.any { it.item.fontSize == 18.sp } -> 3
            else -> null
        }
    )
}

// ─── Span helpers ─────────────────────────────────────────────────────────────

/**
 * Returns true when every character position in [start, end) is covered by at
 * least one span that satisfies [check].
 */
private fun isStyleCoveringRange(
    annotated: AnnotatedString,
    start: Int,
    end: Int,
    check: (SpanStyle) -> Boolean
): Boolean {
    if (start >= end) return false
    val matching = annotated.spanStyles
        .filter { it.start < end && it.end > start && check(it.item) }
        .sortedBy { it.start }

    var covered = start
    for (span in matching) {
        if (span.start > covered) return false
        covered = maxOf(covered, span.end)
        if (covered >= end) return true
    }
    return covered >= end
}

/**
 * Rebuild the AnnotatedString removing any spans that match [check] in
 * [start, end), then optionally inserting [newStyle] for that range.
 * Spans outside the range are kept intact.
 */
private fun rebuildSpans(
    annotated: AnnotatedString,
    start: Int,
    end: Int,
    check: (SpanStyle) -> Boolean,
    newStyle: SpanStyle? = null
): AnnotatedString {
    val builder = AnnotatedString.Builder(annotated.text)

    for (span in annotated.spanStyles) {
        if (!check(span.item)) {
            builder.addStyle(span.item, span.start, span.end)
        } else {
            // Keep the portion before the range
            if (span.start < start) {
                builder.addStyle(span.item, span.start, minOf(span.end, start))
            }
            // Keep the portion after the range
            if (span.end > end) {
                builder.addStyle(span.item, maxOf(span.start, end), span.end)
            }
            // The [start, end) portion of this span is dropped
        }
    }

    if (newStyle != null) builder.addStyle(newStyle, start, end)

    return builder.toAnnotatedString()
}

// ─── Inline style toggle (Bold / Italic / Underline) ─────────────────────────

fun toggleInlineStyle(
    value: TextFieldValue,
    style: SpanStyle,
    check: (SpanStyle) -> Boolean
): TextFieldValue {
    val start = value.selection.min
    val end   = value.selection.max
    if (start == end) return value

    val isActive = isStyleCoveringRange(value.annotatedString, start, end, check)
    val newAnnotated = rebuildSpans(
        value.annotatedString, start, end, check,
        newStyle = if (isActive) null else style
    )
    return value.copy(annotatedString = newAnnotated)
}

// ─── Heading toggle (H1 / H2 / H3) ──────────────────────────────────────────

private val headingSizes = listOf(28.sp, 22.sp, 18.sp)

private val headingCheck: (SpanStyle) -> Boolean = { span ->
    headingSizes.any { span.fontSize == it }
}

fun toggleHeading(value: TextFieldValue, level: Int): TextFieldValue {
    val text = value.annotatedString.text
    val cursor = value.selection.start.coerceIn(0, text.length)

    val lineStart = text.lastIndexOf('\n', cursor - 1).let { if (it == -1) 0 else it + 1 }
    val lineEnd   = text.indexOf('\n', cursor).let { if (it == -1) text.length else it }
    if (lineStart >= lineEnd) return value

    val targetSize = headingSizes.getOrNull(level - 1) ?: return value
    val isAlready  = isStyleCoveringRange(
        value.annotatedString, lineStart, lineEnd
    ) { it.fontSize == targetSize }

    val newAnnotated = rebuildSpans(
        value.annotatedString, lineStart, lineEnd,
        check    = headingCheck,
        newStyle = if (isAlready) null
        else SpanStyle(fontSize = targetSize, fontWeight = FontWeight.Bold)
    )
    return value.copy(annotatedString = newAnnotated)
}

// ─── Bullet list toggle ───────────────────────────────────────────────────────

fun toggleBullet(value: TextFieldValue): TextFieldValue {
    val text   = value.annotatedString.text
    val cursor = value.selection.start.coerceIn(0, text.length)

    val lineStart = text.lastIndexOf('\n', cursor - 1).let { if (it == -1) 0 else it + 1 }
    val lineEnd   = text.indexOf('\n', cursor).let { if (it == -1) text.length else it }
    val line      = text.substring(lineStart, lineEnd)

    val (newText, delta) = if (line.startsWith("• ")) {
        text.removeRange(lineStart, lineStart + 2) to -2
    } else {
        text.substring(0, lineStart) + "• " + text.substring(lineStart) to 2
    }

    val newAnnotated = shiftSpans(value.annotatedString, newText, lineStart, delta)
    return TextFieldValue(
        annotatedString = newAnnotated,
        selection = TextRange((cursor + delta).coerceAtLeast(lineStart))
    )
}

// ─── Numbered list ────────────────────────────────────────────────────────────

fun applyNumberedList(value: TextFieldValue): TextFieldValue {
    val text   = value.annotatedString.text
    val cursor = value.selection.start.coerceIn(0, text.length)

    val lineStart    = text.lastIndexOf('\n', cursor - 1).let { if (it == -1) 0 else it + 1 }
    val prevLineEnd  = (lineStart - 1).coerceAtLeast(0)
    val prevLineStart = text.lastIndexOf('\n', prevLineEnd - 1).coerceAtLeast(-1) + 1
    val prevLine     = text.substring(prevLineStart, prevLineEnd).trim()

    val nextNumber = Regex("""^(\d+)\.""").find(prevLine)
        ?.groupValues?.get(1)?.toIntOrNull()?.plus(1) ?: 1

    val prefix   = "$nextNumber. "
    val newText  = text.substring(0, lineStart) + prefix + text.substring(lineStart)
    val delta    = prefix.length

    val newAnnotated = shiftSpans(value.annotatedString, newText, lineStart, delta)
    return TextFieldValue(
        annotatedString = newAnnotated,
        selection = TextRange(cursor + delta)
    )
}

// ─── Span shifting (for text insertions/deletions at a point) ────────────────

private fun shiftSpans(
    original: AnnotatedString,
    newText: String,
    changeAt: Int,
    delta: Int
): AnnotatedString {
    val builder = AnnotatedString.Builder(newText)
    for (span in original.spanStyles) {
        val newStart = if (span.start < changeAt) span.start else (span.start + delta).coerceAtLeast(0)
        val newEnd   = if (span.end <= changeAt)  span.end  else (span.end   + delta).coerceAtLeast(0)
        if (newStart < newEnd && newEnd <= newText.length) {
            builder.addStyle(span.item, newStart, newEnd)
        }
    }
    return builder.toAnnotatedString()
}

// ─── Span preservation when the user types ───────────────────────────────────
//
// BasicTextField does not automatically carry AnnotatedString spans through
// user input — the onValueChange callback gives back plain text. This function
// diffs old vs new text and surgically shifts/extends spans so formatting
// survives normal typing, deletion, and paste.

fun mergeTypingChange(
    old: TextFieldValue,
    new: TextFieldValue
): TextFieldValue {
    val oldText = old.annotatedString.text
    val newText = new.annotatedString.text   // plain text from the IME

    // Only cursor/selection moved — keep all spans, update selection
    if (oldText == newText) {
        return TextFieldValue(
            annotatedString = old.annotatedString,
            selection       = new.selection,
            composition     = new.composition
        )
    }

    // Locate the edit: find how many chars are unchanged at the front and back
    var editStart = 0
    while (editStart < oldText.length &&
        editStart < newText.length &&
        oldText[editStart] == newText[editStart]) {
        editStart++
    }

    val delta      = newText.length - oldText.length
    val oldEditEnd = (editStart - delta).coerceAtLeast(editStart)
    val newEditEnd = (editStart + delta).coerceAtLeast(editStart)

    val builder = AnnotatedString.Builder(newText)

    for (span in old.annotatedString.spanStyles) {
        val newStart: Int
        val newEnd: Int

        when {
            span.end <= editStart -> {
                // Entirely before the edit — unchanged
                newStart = span.start
                newEnd   = span.end
            }
            span.start >= oldEditEnd -> {
                // Entirely after the edit — shift by delta
                newStart = span.start + delta
                newEnd   = span.end   + delta
            }
            else -> {
                // Overlaps the edit — extend the span to cover new content so
                // typing inside a formatted run keeps that formatting
                newStart = span.start
                newEnd   = maxOf(span.end + delta, newEditEnd)
            }
        }

        if (newStart < newEnd && newStart >= 0 && newEnd <= newText.length) {
            builder.addStyle(span.item, newStart, newEnd)
        }
    }

    return TextFieldValue(
        annotatedString = builder.toAnnotatedString(),
        selection       = new.selection,
        composition     = new.composition
    )
}