package com.masroofati.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.masroofati.R
import com.masroofati.data.AppDatabase
import com.masroofati.data.CategoryTotal
import com.masroofati.data.Expense
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class Category(val key: String, val labelRes: Int, val emoji: String)

object Categories {
    val all = listOf(
        Category("food", R.string.cat_food, "\uD83C\uDF7D"),
        Category("transport", R.string.cat_transport, "\uD83D\uDE97"),
        Category("bills", R.string.cat_bills, "\uD83D\uDCA1"),
        Category("shopping", R.string.cat_shopping, "\uD83D\uDED2"),
        Category("health", R.string.cat_health, "\uD83D\uDC8A"),
        Category("family", R.string.cat_family, "\uD83D\uDC6A"),
        Category("other", R.string.cat_other, "\u2795")
    )

    fun byKey(key: String): Category = all.firstOrNull { it.key == key } ?: all.last()
}

data class MonthRef(val year: Int, val month: Int) {

    private fun base(): Calendar = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val start: Long get() = base().timeInMillis

    val end: Long
        get() = base().apply { add(Calendar.MONTH, 1) }.timeInMillis - 1

    fun shift(months: Int): MonthRef {
        val c = base().apply { add(Calendar.MONTH, months) }
        return MonthRef(c.get(Calendar.YEAR), c.get(Calendar.MONTH))
    }

    companion object {
        fun now(): MonthRef {
            val c = Calendar.getInstance()
            return MonthRef(c.get(Calendar.YEAR), c.get(Calendar.MONTH))
        }
    }
}

object Today {
    fun start(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun end(): Long = start() + 24L * 60 * 60 * 1000 - 1
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).expenseDao()

    private val _month = MutableStateFlow(MonthRef.now())
    val month: StateFlow<MonthRef> = _month

    val monthExpenses: StateFlow<List<Expense>> =
        _month.flatMapLatest { dao.inRange(it.start, it.end) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthTotal: StateFlow<Double> =
        _month.flatMapLatest { dao.totalInRange(it.start, it.end) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val monthByCategory: StateFlow<List<CategoryTotal>> =
        _month.flatMapLatest { dao.byCategory(it.start, it.end) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayExpenses: StateFlow<List<Expense>> =
        dao.inRange(Today.start(), Today.end())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayTotal: StateFlow<Double> =
        dao.totalInRange(Today.start(), Today.end())
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val currentMonthTotal: StateFlow<Double> =
        dao.totalInRange(MonthRef.now().start, MonthRef.now().end)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun changeMonth(delta: Int) {
        _month.value = _month.value.shift(delta)
    }

    fun add(amount: Double, category: String, note: String) {
        if (amount <= 0.0) return
        viewModelScope.launch {
            dao.insert(Expense(amount = amount, category = category, note = note.trim()))
        }
    }

    fun remove(expense: Expense) {
        viewModelScope.launch { dao.delete(expense) }
    }
}
