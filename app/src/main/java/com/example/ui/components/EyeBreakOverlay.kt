package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EyeBreakOverlay(
    remainingSeconds: Int,
    onParentUnlock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val mm = (remainingSeconds / 60).coerceAtLeast(0)
    val ss = (remainingSeconds % 60).coerceAtLeast(0)
    val formatted = "%02d:%02d".format(mm, ss)

    var showGate by remember { mutableStateOf(false) }
    val gateA = remember { (6..9).random() }
    val gateB = remember { (6..9).random() }
    var answerInput by remember { mutableStateOf("") }
    var wrongGate by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .testTag("eye_break_overlay"),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = colors.surface,
            border = BorderStroke(2.5.dp, colors.tertiary),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(24.dp),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.tertiaryContainer,
                    modifier = Modifier.size(84.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Visibility,
                            contentDescription = "Nghỉ mắt",
                            tint = colors.tertiary,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }

                Text(
                    text = "Giờ nghỉ mắt 5 phút!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.primaryContainer,
                ) {
                    Text(
                        text = formatted,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp),
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    BreakTipRow("💧", "Uống một ngụm nước mát nhé")
                    BreakTipRow("🚻", "Đi vệ sinh nếu bé cần nha")
                    BreakTipRow("🌳", "Nhìn ra xa 20 giây cho sáng mắt")
                    BreakTipRow("🙆", "Vươn vai thư giãn cùng bạn Rô-bốt!")
                }

                Spacer(Modifier.height(4.dp))

                TextButton(
                    onClick = {
                        answerInput = ""
                        wrongGate = false
                        showGate = true
                    },
                    modifier = Modifier.testTag("eye_break_parent_unlock"),
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(
                        text = "  Bố mẹ mở khóa",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }

    if (showGate) {
        AlertDialog(
            onDismissRequest = { showGate = false },
            title = { Text("Xác nhận bố mẹ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Giải phép tính để mở khóa sớm: $gateA × $gateB = ?")
                    OutlinedTextField(
                        value = answerInput,
                        onValueChange = {
                            answerInput = it.filter { ch -> ch.isDigit() }
                            wrongGate = false
                        },
                        singleLine = true,
                        isError = wrongGate,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Kết quả") },
                    )
                    if (wrongGate) {
                        Text(
                            text = "Chưa đúng, bố mẹ thử lại nhé!",
                            color = colors.error,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (answerInput.toIntOrNull() == gateA * gateB) {
                            showGate = false
                            onParentUnlock()
                        } else {
                            wrongGate = true
                        }
                    },
                ) {
                    Text("Mở khóa")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGate = false }) {
                    Text("Đóng")
                }
            },
        )
    }
}

@Composable
private fun BreakTipRow(emoji: String, text: String) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(text = emoji, fontSize = 22.sp)
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface,
            )
        }
    }
}
