package com.example.pulsoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pulsoapp.model.PulsoTab
import com.example.pulsoapp.ui.components.EditIncomeSheet
import com.example.pulsoapp.ui.components.PulsoBottomBar
import com.example.pulsoapp.ui.screens.DashboardScreen
import com.example.pulsoapp.ui.screens.HistoryScreen
import com.example.pulsoapp.ui.screens.NewExpenseSheet
import com.example.pulsoapp.ui.theme.CanvasLight
import com.example.pulsoapp.ui.theme.PulsoAppTheme
import com.example.pulsoapp.viewmodel.PulsoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PulsoAppTheme {
                PulsoApp()
            }
        }
    }
}

@Composable
fun PulsoApp(vm: PulsoViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()

    BackHandler(enabled = selectedTab == PulsoTab.HISTORIAL) {
        vm.selectTab(PulsoTab.INICIO)
        vm.goToCurrentMonth()
    }

    Scaffold(
        containerColor = CanvasLight,
        bottomBar = {
            PulsoBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { tab ->
                    vm.selectTab(tab)
                    if (tab == PulsoTab.INICIO) vm.goToCurrentMonth()
                },
                onAddClick = if (selectedTab == PulsoTab.INICIO) {
                    { vm.openNewExpenseSheet() }
                } else {
                    null
                },
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                PulsoTab.INICIO -> DashboardScreen(
                    state = state,
                    onIncomeClick = vm::openIncomeSheet,
                    onSeeAllClick = { vm.selectTab(PulsoTab.HISTORIAL) },
                    onExpenseClick = vm::openEditExpense,
                )

                PulsoTab.HISTORIAL -> HistoryScreen(
                    state = state,
                    onPrevMonth = vm::previousMonth,
                    onNextMonth = vm::nextMonth,
                    onExpenseClick = vm::openEditExpense,
                )
            }
        }
    }

    if (state.isIncomeSheetOpen) {
        EditIncomeSheet(
            month = state.selectedMonth,
            initialAmount = state.monthlyIncome,
            onDismiss = vm::closeIncomeSheet,
            onSave = vm::saveIncomeForSelectedMonth,
        )
    }

    if (state.isNewExpenseSheetOpen) {
        NewExpenseSheet(
            editingExpense = state.editingExpense,
            onDismiss = vm::closeNewExpenseSheet,
            onSave = vm::saveExpense,
            onDelete = state.editingExpense?.let { expense -> { vm.deleteExpense(expense.id) } },
            saveError = state.expenseSaveError,
            onDraftChanged = vm::clearExpenseSaveError,
        )
    }
}
