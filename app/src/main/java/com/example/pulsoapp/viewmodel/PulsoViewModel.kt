package com.example.pulsoapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pulsoapp.data.PulsoSnapshot
import com.example.pulsoapp.data.PulsoStorage
import com.example.pulsoapp.model.Expense
import com.example.pulsoapp.model.ExpenseCategory
import com.example.pulsoapp.model.PulsoTab
import com.example.pulsoapp.model.PulsoUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class PulsoViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = PulsoStorage(application.applicationContext)

    private val _uiState = MutableStateFlow(PulsoUiState())
    val uiState: StateFlow<PulsoUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow(PulsoTab.INICIO)
    val selectedTab: StateFlow<PulsoTab> = _selectedTab.asStateFlow()

    private var incomeByMonth: MutableMap<YearMonth, Long> = mutableMapOf()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val snap = storage.load()
            incomeByMonth = snap.incomeByMonth.toMutableMap()
            val month = YearMonth.now()
            _uiState.update {
                it.copy(
                    selectedMonth = month,
                    expenses = snap.expenses,
                    monthlyIncome = incomeByMonth[month] ?: 0L,
                )
            }
        }
    }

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
        persist()
    }

    fun openNewExpenseSheet() {
        _uiState.update { it.copy(isNewExpenseSheetOpen = true, editingExpenseId = null, expenseSaveError = null) }
    }

    fun openEditExpense(expenseId: String) {
        _uiState.update { it.copy(isNewExpenseSheetOpen = true, editingExpenseId = expenseId, expenseSaveError = null) }
    }

    fun closeNewExpenseSheet() {
        _uiState.update { it.copy(isNewExpenseSheetOpen = false, editingExpenseId = null, expenseSaveError = null) }
    }

    fun clearExpenseSaveError() {
        _uiState.update { it.copy(expenseSaveError = null) }
    }

    fun saveExpense(amount: Long, category: ExpenseCategory, description: String) {
        if (wouldExceedIncome(amount)){
            _uiState.update {
                it.copy(expenseSaveError = "El gasto supera tu cantidad disponible")
            }
            return
        }
        val editingId = _uiState.value.editingExpenseId
        if (editingId == null) {
            addExpense(amount, category, description)
        } else {
            updateExpense(editingId, amount, category, description)
        }
    } //suelta el mensaje de error en pantalla



    private fun wouldExceedIncome(amount: Long): Boolean{
        val state = _uiState.value
        val editingId = state.editingExpenseId

        val month: YearMonth
        val monthTotalWithoutCurrent: Long

        if (editingId == null){
        month = YearMonth.from(LocalDate.now())
        monthTotalWithoutCurrent = state.expenses
            .filter { YearMonth.from(it.date)==month}
            .sumOf { it.amount }
        } else {
            val current = state.expenses.find { it.id == editingId } ?: return false
            month = YearMonth.from(current.date)
            monthTotalWithoutCurrent = state.expenses
                .filter { it.id != editingId && YearMonth.from(it.date) == month }
                .sumOf { it.amount }
        }
        val income = incomeByMonth[month]?: 0L
        val projectedBalance = income - (monthTotalWithoutCurrent + amount)
        return projectedBalance <0
    } // valida antes de guardar
    private fun addExpense(amount: Long, category: ExpenseCategory, description: String) {
        val today = LocalDate.now()
        val expense = Expense(
            amount = amount,
            category = category,
            description = description.ifBlank { category.label },
            date = today,
        )
        val month = YearMonth.from(today)
        _uiState.update { state ->
            state.copy(
                expenses = state.expenses + expense,
                isNewExpenseSheetOpen = false,
                editingExpenseId = null,
                expenseSaveError = null,
                selectedMonth = month,
                monthlyIncome = incomeByMonth[month] ?: 0L,
            )
        }
        _selectedTab.value = PulsoTab.INICIO
        persist()
    }

    private fun updateExpense(id: String, amount: Long, category: ExpenseCategory, description: String) {
        val current = _uiState.value.expenses.find { it.id == id } ?: return
        val updated = current.copy(
            amount = amount,
            category = category,
            description = description.ifBlank { category.label },
        )
        val month = YearMonth.from(updated.date)
        _uiState.update { state ->
            state.copy(
                expenses = state.expenses.map { if (it.id == id) updated else it },
                isNewExpenseSheetOpen = false,
                editingExpenseId = null,
                expenseSaveError = null,
                selectedMonth = month,
                monthlyIncome = incomeByMonth[month] ?: 0L,
            )
        }
        persist()
    }

    fun deleteExpense(id: String) {
        _uiState.update { state ->
            state.copy(
                expenses = state.expenses.filterNot { it.id == id },
                isNewExpenseSheetOpen = false,
                editingExpenseId = null,
                expenseSaveError = null
            )
        }
        persist()
    }

    fun previousMonth() {
        changeMonth(_uiState.value.selectedMonth.minusMonths(1))
    }

    fun nextMonth() {
        changeMonth(_uiState.value.selectedMonth.plusMonths(1))
    }

    private fun changeMonth(month: YearMonth) {
        _uiState.update {
            it.copy(selectedMonth = month, monthlyIncome = incomeByMonth[month] ?: 0L)
        }
    }

    fun goToCurrentMonth() {
        changeMonth(YearMonth.now())
    }

    private fun persist() {
        val snapshot = PulsoSnapshot(
            expenses = _uiState.value.expenses,
            incomeByMonth = incomeByMonth.toMap(),
        )
        viewModelScope.launch(Dispatchers.IO) {
            storage.save(snapshot)
        }
    }
}
