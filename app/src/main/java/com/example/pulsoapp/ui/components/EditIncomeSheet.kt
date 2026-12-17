package com.example.pulsoapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulsoapp.ui.theme.CardWhite
import com.example.pulsoapp.ui.theme.LimeBorder
import com.example.pulsoapp.ui.theme.LimePrimary
import com.example.pulsoapp.ui.theme.LimeSoftSurface
import com.example.pulsoapp.ui.theme.TextPrimary
import com.example.pulsoapp.ui.theme.TextSecondary
import com.example.pulsoapp.util.digitsToLong
import com.example.pulsoapp.util.formatClpInputDigits
import com.example.pulsoapp.util.monthNameTitle
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditIncomeSheet(
    month: YearMonth,
    initialAmount: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var digits by remember(month, initialAmount) {
        mutableStateOf(if (initialAmount == 0L) "0" else initialAmount.toString())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(androidx.compose.ui.graphics.Color(0xFFD1D5DB))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Ingresos del mes", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(monthNameTitle(month), fontSize = 13.sp, color = TextSecondary)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(androidx.compose.ui.graphics.Color(0xFFF3F4F6))
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Cerrar", tint = TextPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(LimeSoftSurface)
                        .border(1.5.dp, LimeBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("MONTO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color(0xFF4D6B1D), letterSpacing = 0.5.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("$", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = androidx.compose.ui.graphics.Color(0xFF658C26))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(formatClpInputDigits(digits), fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 6.dp)
                                    .size(width = 2.dp, height = 28.dp)
                                    .background(androidx.compose.ui.graphics.Color(0xFF658C26))
                            )
                        }
                    }
                }

                Button(
                    onClick = { onSave(digitsToLong(digits)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LimePrimary, contentColor = TextPrimary),
                ) {
                    Text("✓ Guardar ingresos", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            CustomNumericKeypad(
                onDigit = { d ->
                    digits = if (digits == "0") d else (digits + d).take(12)
                },
                onBackspace = {
                    digits = if (digits.length <= 1) "0" else digits.dropLast(1)
                }
            )
        }
    }
}
