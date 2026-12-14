package com.example.pulsoapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulsoapp.model.PulsoUiState
import com.example.pulsoapp.ui.components.TransactionRow
import com.example.pulsoapp.ui.theme.BorderSubtle
import com.example.pulsoapp.ui.theme.CanvasLight
import com.example.pulsoapp.ui.theme.CardWhite
import com.example.pulsoapp.ui.theme.DividerLight
import com.example.pulsoapp.ui.theme.LimePrimary
import com.example.pulsoapp.ui.theme.LimeSoftSurface
import com.example.pulsoapp.ui.theme.NavyDark
import com.example.pulsoapp.ui.theme.NavySurface
import com.example.pulsoapp.ui.theme.TextPrimary
import com.example.pulsoapp.ui.theme.TextSecondary
import com.example.pulsoapp.util.formatClp
import com.example.pulsoapp.util.monthNameTitle
import com.example.pulsoapp.util.monthYearShortCaps
import java.time.YearMonth

@Composable
fun HistoryScreen(
    state: PulsoUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onExpenseClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasLight)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyDark)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text("ARCHIVO DE GASTOS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LimePrimary, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Historial mensual", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NavySurface)
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onPrevMonth),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.ChevronLeft, contentDescription = "Mes anterior", tint = Color.White)
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(monthNameTitle(state.selectedMonth), fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onNextMonth),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = "Mes siguiente", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
            val isCurrent = state.selectedMonth == YearMonth.now()
            Surface(
                color = LimeSoftSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFCBE09E), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("BALANCE DE CIERRE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, letterSpacing = 0.5.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFDCEFC0))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isCurrent) "Mes en curso" else "Mes cerrado",
                                fontSize = 11.sp,
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(formatClp(state.balance), fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Ingresos", fontSize = 12.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(formatClp(state.monthlyIncome), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gastos y ahorro", fontSize = 12.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(formatClp(state.totalExpenses), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Movimientos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(monthYearShortCaps(state.selectedMonth), fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            ) {
                val items = state.monthExpenses
                if (items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Sin movimientos registrados en este mes", fontSize = 13.sp, color = TextSecondary)
                    }
                } else {
                    val lastWeek = items.filter { it.date.dayOfMonth >= 16 }
                    val firstHalf = items.filter { it.date.dayOfMonth <= 15 }

                    Column {
                        if (lastWeek.isNotEmpty()) {
                            SectionHeader("ÚLTIMA SEMANA")
                            lastWeek.forEachIndexed { index, expense ->
                                TransactionRow(expense = expense, onClick = { onExpenseClick(expense.id) })
                                if (index < lastWeek.lastIndex || firstHalf.isNotEmpty()) {
                                    HorizontalDivider(color = DividerLight, thickness = 1.dp)
                                }
                            }
                        }
                        if (firstHalf.isNotEmpty()) {
                            SectionHeader("PRIMERA QUINCENA")
                            firstHalf.forEachIndexed { index, expense ->
                                TransactionRow(expense = expense, onClick = { onExpenseClick(expense.id) })
                                if (index < firstHalf.lastIndex) {
                                    HorizontalDivider(color = DividerLight, thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFAFAF8))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, letterSpacing = 0.5.sp)
    }
}
