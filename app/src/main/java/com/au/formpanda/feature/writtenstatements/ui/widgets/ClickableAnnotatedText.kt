package com.au.formpanda.feature.writtenstatements.ui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.sp
import com.au.formpanda.R

@Composable
fun ClickableAnnotatedText(
    annotatedString: AnnotatedString,
    onNavigateToWebView: (String) -> Unit
) {
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val context = LocalContext.current

    SelectionContainer {
        Text(
            text = annotatedString,
            color = colorResource(R.color.black),
            style = androidx.compose.ui.text.TextStyle(
                fontSize = dimensionResource(R.dimen._10ssp).value.sp
            ),
            onTextLayout = { textLayoutResult = it },
            modifier = Modifier
                .clickable { } // Required for text to be interactable
                .padding(dimensionResource(R.dimen._5sdp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        textLayoutResult?.let { layoutResult ->
                            val position = layoutResult.getOffsetForPosition(offset)

                            annotatedString.getStringAnnotations(
                                tag = context.getString(R.string.terms_condition),
                                start = position,
                                end = position
                            ).firstOrNull()?.let { annotation ->
                                onNavigateToWebView(annotation.item)
                            }

                            annotatedString.getStringAnnotations(
                                tag = context.getString(R.string.privacy_policy),
                                start = position,
                                end = position
                            ).firstOrNull()?.let { annotation ->
                                onNavigateToWebView(annotation.item)
                            }
                        }
                    }
                }
        )
    }
}