package br.com.denisecastro.safebus.feature.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class PhoneVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val formatted = StringBuilder()

        val offsets = IntArray(text.length + 1)

        text.forEachIndexed { index, char ->

            when (index) {
                0 -> formatted.append("(")
                2 -> formatted.append(") ")
                3 -> formatted.append(" ")
                7 -> formatted.append("-")
            }

            offsets[index] = formatted.length
            formatted.append(char)
        }

        offsets[text.length] = formatted.length

        val offsetMapping = object : OffsetMapping {

            override fun originalToTransformed(
                offset: Int
            ): Int {
                return offsets[offset]
            }

            override fun transformedToOriginal(
                offset: Int
            ): Int {
                return formatted
                    .take(offset)
                    .count { it.isDigit() }
                    .coerceAtMost(text.length)
            }
        }

        return TransformedText(
            text = AnnotatedString(formatted.toString()),
            offsetMapping = offsetMapping
        )
    }
}
