package com.cselec3.pocketnote.ui.editor

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

// ─── Save ─────────────────────────────────────────────────────────────────────

fun annotatedStringToJson(annotated: AnnotatedString): String {
    val spans = JSONArray()

    annotated.spanStyles.forEach { range ->
        val obj = JSONObject()
        obj.put("start", range.start)
        obj.put("end",   range.end)
        if (range.item.fontWeight == FontWeight.Bold)
            obj.put("bold", true)
        if (range.item.fontStyle == FontStyle.Italic)
            obj.put("italic", true)
        if (range.item.textDecoration?.contains(TextDecoration.Underline) == true)
            obj.put("underline", true)
        if (range.item.fontSize != TextUnit.Unspecified)
            obj.put("fontSize", range.item.fontSize.value)
        spans.put(obj)
    }

    return JSONObject()
        .put("text",  annotated.text)
        .put("spans", spans)
        .toString()
}

// ─── Load ─────────────────────────────────────────────────────────────────────

fun jsonToAnnotatedString(stored: String): AnnotatedString {
    // Graceful fallback: if the stored value is not our JSON format (e.g. old
    // plain-text or markdown content), just return it as unstyled text.
    if (stored.isBlank() || !stored.trimStart().startsWith("{")) {
        return AnnotatedString(stored)
    }

    return try {
        val root  = JSONObject(stored)
        val text  = root.getString("text")
        val spans = root.getJSONArray("spans")
        val builder = AnnotatedString.Builder(text)

        for (i in 0 until spans.length()) {
            val obj   = spans.getJSONObject(i)
            val start = obj.getInt("start")
            val end   = obj.getInt("end")
            if (start >= end || end > text.length) continue

            val style = SpanStyle(
                fontWeight     = if (obj.optBoolean("bold"))      FontWeight.Bold     else null,
                fontStyle      = if (obj.optBoolean("italic"))    FontStyle.Italic    else null,
                textDecoration = if (obj.optBoolean("underline")) TextDecoration.Underline else null,
                fontSize       = if (obj.has("fontSize"))
                    obj.getDouble("fontSize").toFloat().sp
                else TextUnit.Unspecified
            )
            builder.addStyle(style, start, end)
        }

        builder.toAnnotatedString()
    } catch (e: Exception) {
        // Malformed JSON — treat as plain text
        AnnotatedString(stored)
    }
}