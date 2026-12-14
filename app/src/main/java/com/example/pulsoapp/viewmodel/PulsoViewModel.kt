package com.example.pulsoapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.pulsoapp.model.Expense
import com.example.pulsoapp.model.ExpenseCategory
import com.example.pulsoapp.model.PulsoTab
import com.example.pulsoapp.model.PulsoUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.time.YearMonth

class PulsoViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PulsoUiState())
    val uiState: StateFlow<PulsoUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow(PulsoTab.INICIO)
    val selectedTab: StateFlow<PulsoTab> = _selectedTab.asStateFlow()

    // income per month (clean start)
    private val incomeByMonth: MutableMap<YearMonth, Long> = mutableMapOf()

    fun selectTab(tab: PulsoTab) {
        _selectedTab.value = tab
    }

    fun openIncomeSheet() {
        _uiState.update { it.copy(isIncomeSheetOpen = true) }
    }

    fun closeIncomeSheet() {
        _uiState.update { it.copy(isIncomeSheetOpen = false) }
    }

    fun saveIncomeForSelectedMonth(amount: Long) {
        val month = _uiState.value.selectedMonth
        incomeByMonth[month] = amount
        _uiState.update { it.copy(monthlyIncome = amount, isIncomeSheetOpen = false) }
    }

    fun openNewExpenseSheet() {
        _uiState.update { it.copy(isNewExpenseSheetOpen = true) }
    }

    fun closeNewExpenseSheet() {
        _uiState.update { it.copy(isNewExpenseSheetOpen = false) }
    }

    fun addExpense(amount: Long, category: ExpenseCategory, description: String) {
        val today = LocalDate.now()
        val expense = Expense(
            amount = amount,
            category = category,
            description = description.ifBlank { category.label },
            date = today,
        )
        val month = YearMonth.from(today)
        _uiState.update { state ->
            val newExpenses = state.expenses + expense
            val targetMonth = state.selectedMonth
            // if adding in current month context, keep; if viewing another month, still store
            state.copy(
                expenses = newExpenses,
                isNewExpenseSheetOpen = false,
                monthlyIncome = incomeByMonth[targetMonth] ?: 0L,
                selectedMonth = targetMonth,
            )
        }
        // ensure income map has entry (no-op) and refresh current month income if viewing current month
        val current = _uiState.value
        val viewed = current.selectedMonth
        _uiState.update { it.copy(monthlyIncome = incomeByMonth[viewed] ?: 0L) }
        // if user is on another month, also keep selected; adding expense is for today so dashboard shows current month naturally
        // move to current month so user sees the added expense
        _uiState.update { state ->
            val m = YearMonth.from(today)
            state.copy(selectedMonth = m, monthlyIncome = incomeByMonth[m] ?: 0L)
        }
        _selectedTab.value = PulsoTab.INICIO
    }

    fun previousMonth() {
        changeMonth(_uiState.value.selectedMonth.minusMonths(1))
    }

    fun nextMonth() {
        changeMonth(_uiState.value.selectedMonth.plusMonths(1))
    }

    fun setMonth(month: YearMonth) {
        changeMonth(month)
    }

    private fun changeMonth(month: YearMonth) {
        _uiState.update {
            it.copy(selectedMonth = month, monthlyIncome = incomeByMonth[month] ?: 0L)
        }
    }

    fun goToCurrentMonth() {
        changeMonth(YearMonth.now())
    }
}
