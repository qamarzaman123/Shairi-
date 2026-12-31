package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Shayari
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MughalCardBackdrop(
    accentColor: Color,
    isFinale: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cornerLen = (minOf(w, h) * 0.12f).coerceIn(22f, 54f)
        val inset = 14f
        val strokeAlpha = if (isFinale) 0.45f else 0.18f
        val lineColor = accentColor.copy(alpha = strokeAlpha)
        val stroke = Stroke(width = if (isFinale) 2.2f else 1.5f)

        // Four Mughal corner L-brackets with delicate diamond tips
        // Top-left
        drawPath(
            Path().apply {
                moveTo(inset, inset + cornerLen)
                lineTo(inset, inset)
                lineTo(inset + cornerLen, inset)
            },
            color = lineColor,
            style = stroke
        )
        // Top-right
        drawPath(
            Path().apply {
                moveTo(w - inset - cornerLen, inset)
                lineTo(w - inset, inset)
                lineTo(w - inset, inset + cornerLen)
            },
            color = lineColor,
            style = stroke
        )
        // Bottom-left
        drawPath(
            Path().apply {
                moveTo(inset, h - inset - cornerLen)
                lineTo(inset, h - inset)
                lineTo(inset + cornerLen, h - inset)
            },
            color = lineColor,
            style = stroke
        )
        // Bottom-right
        drawPath(
            Path().apply {
                moveTo(w - inset - cornerLen, h - inset)
                lineTo(w - inset, h - inset)
                lineTo(w - inset, h - inset - cornerLen)
            },
            color = lineColor,
            style = stroke
        )

        // Subtle watermark 8-pointed Mughal star in center-top or behind finale
        if (isFinale) {
            val center = Offset(w / 2f, h / 2f)
            val outerR = minOf(w, h) * 0.34f
            val innerR = outerR * 0.68f
            val starPath = Path()
            val points = 16
            for (i in 0 until points) {
                val r = if (i % 2 == 0) outerR else innerR
                val angle = Math.toRadians((i * 360.0 / points) - 90.0)
                val x = center.x + (r * cos(angle)).toFloat()
                val y = center.y + (r * sin(angle)).toFloat()
                if (i == 0) starPath.moveTo(x, y) else starPath.lineTo(x, y)
            }
            starPath.close()
            drawPath(
                path = starPath,
                color = accentColor.copy(alpha = 0.08f)
            )
            drawPath(
                path = starPath,
                color = accentColor.copy(alpha = 0.22f),
                style = Stroke(width = 1.6f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JumpToShayariDialog(
    currentId: Int,
    onDismiss: () -> Unit,
    onJumpToId: (Int) -> Unit
) {
    var inputText by remember(currentId) { mutableStateOf(currentId.toString()) }
    val parsed = inputText.trim().toIntOrNull()
    val isValid = parsed != null && parsed in 1..Shayari.TOTAL_SHAYARI_COUNT

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "شعر نمبر پر جائیں",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "1 سے ${Shayari.TOTAL_SHAYARI_COUNT} کے درمیان کوئی بھی نمبر درج کریں:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { value ->
                        if (value.length <= 4 && value.all { it.isDigit() }) {
                            inputText = value
                        }
                    },
                    singleLine = true,
                    label = { Text("شعر نمبر (1 - 2000)") },
                    isError = inputText.isNotEmpty() && !isValid,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            if (isValid && parsed != null) {
                                onJumpToId(parsed)
                                onDismiss()
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jump_number_input")
                )

                Text(
                    text = "فوری انتخاب:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val milestones = listOf(
                        1 to "#1 آغاز",
                        500 to "#500",
                        1000 to "#1000",
                        1500 to "#1500",
                        2000 to "#2000 قمر زمان"
                    )
                    milestones.forEach { (id, label) ->
                        AssistChip(
                            onClick = {
                                onJumpToId(id)
                                onDismiss()
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            modifier = Modifier.testTag("jump_chip_$id")
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (parsed != null) {
                        onJumpToId(parsed)
                        onDismiss()
                    }
                },
                enabled = isValid,
                modifier = Modifier.testTag("jump_confirm_button")
            ) {
                Text("کھولیں")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("jump_cancel_button")
                ) {
                    Text("منسوخ")
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    )
}
