package com.orimind.masrofati.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.orimind.masrofati.data.AppDatabase
import com.orimind.masrofati.data.Category
import com.orimind.masrofati.data.Expense
import com.orimind.masrofati.data.SettingsStore
import com.orimind.masrofati.util.endMillis
import com.orimind.masrofati.util.startMillis
import com.orimind.masrofati.util.todayEndMillis
import com.orimind.masrofati.util.todayStartMillis
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class CategoryTotal(
    val category: Category,
    val total: Double,
    val fraction: Float
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).expenseDao()
    private val settings = SettingsStore(app)

    private val _month = MutableStateFlow(YearMonth.now())
    val month: StateFlow<YearMonth> = _month.asStateFlow()

    private val _currency = MutableStateFlow(settings.currency)
    val currency: StateFlow<String> = _currency.asStateFlow()

    val monthExpenses: StateFlow<List<Expense>> = _month
        .flatMapLatest { ym -> dao.observeRange(ym.startMillis(), ym.endMillis()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val today = flow {
        while (true) {
            emit(LocalDate.now())
            delay(60_000)
        }
    }.distinctUntilChanged()

    val todayExpenses: StateFlow<List<Expense>> =
        today.flatMapLatest { dao.observeRange(todayStartMillis(), todayEndMillis()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val monthTotal: StateFlow<Double> = monthExpenses
        .map { list -> list.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0.0)

    val categoryTotals: StateFlow<List<CategoryTotal>> = monthExpenses
        .map { list ->
            val total = list.sumOf { it.amount }
            if (total <= 0.0) return@map emptyList()
            list.groupBy { Category.from(it.categoryId) }
                .map { (cat, items) ->
                    val sum = items.sumOf { it.amount }
                    CategoryTotal(cat, sum, (sum / total).toFloat())
                }
                .sortedByDescending { it.total }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun previousMonth() { _month.value = _month.value.minusMonths(1) }

    fun nextMonth() { _month.value = _month.value.plusMonths(1) }

    fun addExpense(amount: Double, category: Category, note: String) {
        viewModelScope.launch {
            dao.insert(
                Expense(
                    amount = amount,
                    categoryId = category.id,
                    note = note.trim()
                )
            )
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch { dao.delete(expense) }
    }

    fun restoreExpense(expense: Expense) {
        viewModelScope.launch { dao.insert(expense.copy(id = 0)) }
    }

    fun setCurrency(value: String) {
        val clean = value.trim().ifBlank { "ر.ي" }
        settings.currency = clean
        _currency.value = clean
    }
}
