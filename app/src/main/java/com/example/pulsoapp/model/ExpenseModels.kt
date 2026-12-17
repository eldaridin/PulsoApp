package com.example.pulsoapp.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.pulsoapp.ui.theme.CardWhite
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

enum class ExpenseCategory(
    val label: String,
    val dotColor: Color,
    val iconBg: Color,
    val icon: ImageVector,
) {
    ALQUILER("Alquiler", Color(0xFFB5D957), Color(0xFFF1F8E2), Icons.Outlined.Home),
    COMIDA("Comida", Color(0xFF5BB5A2), Color(0xFFE6F5F1), Icons.Outlined.Restaurant),
    AHORRO("Ahorro", Color(0xFF8FA8E8), Color(0xFFEDF1FC), Icons.Outlined.Savings),
    GASTOS_COMUNES("Gastos comunes", Color(0xFFE8C15A), Color(0xFFFCF6E6), Icons.AutoMirrored.Outlined.ReceiptLong),
    TRANSPORTE("Transporte", Color(0xFFE89288), Color(0xFFFCECEB), Icons.Outlined.DirectionsBus),
    GASTO_LIBRE("Gasto libre", Color(0xFFB8A2E8), Color(0xFFF2EEFC), Icons.Outlined.StarOutline),
    SUSCRIPCIONES("Suscripciones", Color(0xFFE8965A), Color(0xFFFCEEE6), Icons.Outlined.Autorenew),
}

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val amount: Long,
    val category: ExpenseCategory,
    val description: String,
    val date: LocalDate,
)

data class PulsoUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val monthlyIncome: Long = 0L,
    val expenses: List<Expense> = emptyList(),
    val isIncomeSheetOpen: Boolean = false,
    val isNewExpenseSheetOpen: Boolean = false,
    val editingExpenseId: String? = null,
    val expenseSaveError: String? = null,
) {
    val editingExpense: Expense?
        get() = editingExpenseId?.let { id -> expenses.find { it.id == id } }

    val monthExpenses: List<Expense>
        get() = expenses.filter { YearMonth.from(it.date) == selectedMonth }.sortedByDescending { it.date }

    val totalExpenses: Long
        get() = monthExpenses.sumOf { it.amount }

    val balance: Long
        get() = monthlyIncome - totalExpenses

    fun totalFor(category: ExpenseCategory): Long =
        monthExpenses.filter { it.category == category }.sumOf { it.amount }
}

enum class PulsoTab { INICIO, HISTORIAL }
