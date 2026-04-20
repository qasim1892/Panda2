package com.au.formpanda.feature.writtenstatements.ui.widgets

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle

fun buildLinkAnnotatedString(
    textParts: List<String>, links: Map<String, String>, linkColor: Color = Color.Blue
): AnnotatedString {
    return buildAnnotatedString {
        textParts.forEachIndexed { index, text ->
            val annotation = links[text]
            if (annotation != null) {
                pushStringAnnotation(tag = text, annotation = annotation)
                withStyle(
                    style = SpanStyle(
                        color = linkColor, textDecoration = TextDecoration.Underline
                    )
                ) {
                    append(text)
                }
                pop()
            } else {
                append(text)
            }
            if (index != textParts.lastIndex) {
                append(" ")
            }
        }
    }
}


