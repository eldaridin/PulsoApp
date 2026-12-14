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
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.SouthWest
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
import com.example.pulsoapp.model.ExpenseCategory
import com.example.pulsoapp.model.PulsoUiState
import com.example.pulsoapp.ui.components.CategoryProgressBar
import com.example.pulsoapp.ui.components.CategorySlice
import com.example.pulsoapp.ui.components.TransactionRow
import com.example.pulsoapp.ui.theme.BorderSubtle
import com.example.pulsoapp.ui.theme.CanvasLight
import com.example.pulsoapp.ui.theme.CardWhite
import com.example.pulsoapp.ui.theme.DividerLight
import com.example.pulsoapp.ui.theme.LimePrimary
import com.example.pulsoapp.ui.theme.NavyDark
import com.example.pulsoapp.ui.theme.NavySurface
import com.example.pulsoapp.ui.theme.OliveLink
import com.example.pulsoapp.ui.theme.TextOnDarkMuted
import com.example.pulsoapp.ui.theme.TextPrimary
import com.example.pulsoapp.ui.theme.TextSecondary
import com.example.pulsoapp.util.formatClp
import com.example.pulsoapp.util.monthNameTitle
import com.example.pulsoapp.util.monthYearShortCaps

@Composable
fun DashboardScreen(
    state: PulsoUiState,
    onIncomeClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onExpenseClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasLight)
            .verticalScroll(rememberScrollState())
    ) {
        HeaderBlock(state = state, onIncomeClick = onIncomeClick)

        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Por categoría", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(BorderSubtle)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = monthYearShortCaps(state.selectedMonth),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4B5563),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val slices = ExpenseCategory.entries.map { CategorySlice(it, state.totalFor(it)) }
                    CategoryProgressBar(slices = slices)
                    Spacer(modifier = Modifier.height(16.dp))

                    val left = listOf(
                        ExpenseCategory.ALQUILER,
                        ExpenseCategory.AHORRO,
                        ExpenseCategory.TRANSPORTE,
                        ExpenseCategory.SUSCRIPCIONES,
                    )
                    val right = listOf(
                        ExpenseCategory.COMIDA,
                        ExpenseCategory.GASTOS_COMUNES,
                        ExpenseCategory.GASTO_LIBRE,
                    )

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            left.forEach { cat -> CategoryAmountRow(cat, formatClp(state.totalFor(cat))) }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            right.forEach { cat -> CategoryAmountRow(cat, formatClp(state.totalFor(cat))) }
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
                Text("Últimos movimientos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(
                    text = "Ver todo >",
                    fontSize = 13.sp,
                    color = OliveLink,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable(onClick = onSeeAllClick),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
            ) {
                if (state.monthExpenses.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 20.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Aún no tienes gastos registrados este mes",
                            fontSize = 13.sp,
                            color = TextSecondary,
                        )
                    }
                } else {
                    Column {
                        state.monthExpenses.take(5).forEachIndexed { index, expense ->
                            TransactionRow(expense = expense, onClick = { onExpenseClick(expense.id) })
                            if (index < state.monthExpenses.take(5).lastIndex) {
                                HorizontalDivider(color = DividerLight, thickness = 1.dp)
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
private fun HeaderBlock(state: PulsoUiState, onIncomeClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyDark)
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LimePrimary),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Row(
                        modifier = Modifier.padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Box(Modifier.size(width = 4.dp, height = 8.dp).background(NavyDark, RoundedCornerShape(1.dp)))
                        Box(Modifier.size(width = 4.dp, height = 12.dp).background(NavyDark, RoundedCornerShape(1.dp)))
                        Box(Modifier.size(width = 4.dp, height = 16.dp).background(NavyDark, RoundedCornerShape(1.dp)))
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text("pulso.", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(NavySurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(monthNameTitle(state.selectedMonth), fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        Text("BALANCE DEL MES", fontSize = 11.sp, color = TextOnDarkMuted, letterSpacing = 1.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = LimePrimary)
            Spacer(modifier = Modifier.width(4.dp))
            Text(formatClp(state.balance).removePrefix("$"), fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.NorthEast, contentDescription = null, tint = LimePrimary, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Disponible después de gastos y ahorro", fontSize = 12.sp, color = TextOnDarkMuted)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(NavySurface)
                .border(1.dp, Color(0xFF2B3A4F), RoundedCornerShape(16.dp))
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onIncomeClick)
                    .padding(horizontal = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF22314A)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.SouthWest, contentDescription = null, tint = LimePrimary, modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ingresos", fontSize = 13.sp, color = TextOnDarkMuted)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(formatClp(state.monthlyIncome), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Box(modifier = Modifier.size(width = 1.dp, height = 48.dp).background(Color(0xFF334155)))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF22314A)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.NorthEast, contentDescription = null, tint = Color(0xFFE89288), modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gastos y ahorro", fontSize = 13.sp, color = TextOnDarkMuted)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(formatClp(state.totalExpenses), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun CategoryAmountRow(category: ExpenseCategory, amount: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(category.dotColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(category.label, fontSize = 12.sp, color = TextSecondary, modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.width(6.dp))
        Text(amount, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
    }
}
