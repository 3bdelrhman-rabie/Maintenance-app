package com.repairshop.app.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repairshop.core.domain.model.Expense
import com.repairshop.core.domain.model.ExpenseCategory
import com.repairshop.core.domain.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ExpensesUiState(
    val expenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val selectedCategory: ExpenseCategory? = null,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ExpensesViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpensesUiState())
    val uiState: StateFlow<ExpensesUiState> = _uiState.asStateFlow()

    val expenses: StateFlow<List<Expense>> = expenseRepository.observeAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            expenses.collect { allExpenses ->
                val filtered = filterExpenses(
                    allExpenses,
                    _uiState.value.selectedCategory,
                    _uiState.value.startDate,
                    _uiState.value.endDate
                )
                _uiState.value = _uiState.value.copy(
                    expenses = allExpenses,
                    filteredExpenses = filtered
                )
            }
        }
    }

    fun setCategory(category: ExpenseCategory?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
        applyFilters()
    }

    fun setDateRange(startDate: LocalDate?, endDate: LocalDate?) {
        _uiState.value = _uiState.value.copy(
            startDate = startDate,
            endDate = endDate
        )
        applyFilters()
    }

    private fun applyFilters() {
        val filtered = filterExpenses(
            _uiState.value.expenses,
            _uiState.value.selectedCategory,
            _uiState.value.startDate,
            _uiState.value.endDate
        )
        _uiState.value = _uiState.value.copy(filteredExpenses = filtered)
    }

    private fun filterExpenses(
        expenses: List<Expense>,
        category: ExpenseCategory?,
        startDate: LocalDate?,
        endDate: LocalDate?
    ): List<Expense> {
        return expenses.filter { expense ->
            val matchesCategory = category == null || expense.category == category
            val matchesDateRange = when {
                startDate != null && endDate != null -> 
                    !expense.date.isBefore(startDate) && !expense.date.isAfter(endDate)
                startDate != null -> !expense.date.isBefore(startDate)
                endDate != null -> !expense.date.isAfter(endDate)
                else -> true
            }
            matchesCategory && matchesDateRange
        }
    }

    fun createExpense(expense: Expense, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                val now = System.currentTimeMillis()
                expenseRepository.create(expense.copy(createdAt = now, updatedAt = now))
                _uiState.value = _uiState.value.copy(isLoading = false)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "فشل إنشاء المصروف: ${e.message}"
                )
            }
        }
    }

    fun updateExpense(expense: Expense, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                expenseRepository.update(expense.copy(updatedAt = System.currentTimeMillis()))
                _uiState.value = _uiState.value.copy(isLoading = false)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "فشل تحديث المصروف: ${e.message}"
                )
            }
        }
    }

    fun deleteExpense(id: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                expenseRepository.delete(id)
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "فشل حذف المصروف: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
