package com.orimind.masrofati.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.orimind.masrofati.R
import com.orimind.masrofati.data.Category
import com.orimind.masrofati.data.Expense
import com.orimind.masrofati.util.localized
import com.orimind.masrofati.util.money
import com.orimind.masrofati.util.timeLabel
import com.orimind.masrofati.util.title
import com.orimind.masrofati.util.toAmountOrNull
import java.time.YearMonth

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    vm: MainViewModel,
    onDelete: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    val month by vm.month.collectAsState()
    val total by vm.monthTotal.collectAsState()
    val monthList by vm.monthExpenses.collectAsState()
    val todayList by vm.todayExpenses.collectAsState()
    val currency by vm.currency.collectAsState()

    var amountText by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var selected by remember { mutableStateOf(Category.FOOD) }
    var error by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MonthSummaryCard(
                month = month,
                total = total,
                count = monthList.size,
                currency = currency,
                onPrev = vm::previousMonth,
                onNext = vm::nextMonth
            )
        }

        item {
            Card(elevation = CardDefaults.cardElevation(2.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(R.string.quick_add),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it; error = false },
                        label = { Text(stringResource(R.string.amount)) },
                        isError = error,
                        supportingText = if (error) {
                            { Text(stringResource(R.string.enter_amount)) }
                        } else null,
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Category.entries.forEach { cat ->
                            FilterChip(
                                selected = selected == cat,
                                onClick = { selected = cat },
                                label = {
                                    Text("${cat.emoji} ${stringResource(cat.labelRes)}")
                                }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(stringResource(R.string.note_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val value = amountText.toAmountOrNull()
                            if (value == null) {
                                error = true
                            } else {
                                vm.addExpense(value, selected, note)
                                amountText = ""
                                note = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Text(stringResource(R.string.save), fontSize = 17.sp)
                    }
                }
            }
        }

        item {
            Text(
                stringResource(R.string.today_expenses),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (todayList.isEmpty()) {
            item { EmptyState() }
        } else {
            items(todayList, key = { it.id }) { expense ->
                ExpenseRow(expense, currency) { onDelete(expense) }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun MonthSummaryCard(
    month: YearMonth,
    total: Double,
    count: Int,
    currency: String,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrev) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.prev_month)
                    )
                }
                Text(month.title(), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = onNext) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.next_month)
                    )
                }
            }

            Text(stringResource(R.string.month_total), style = MaterialTheme.typography.labelLarge)
            Text(
                total.money(currency),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            val days = month.lengthOfMonth()
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MiniStat(stringResource(R.string.operations), count.localized())
                MiniStat(
                    stringResource(R.string.daily_average),
                    (total / days).money(currency)
                )
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun ExpenseRow(expense: Expense, currency: String, onDelete: () -> Unit) {
    val cat = Category.from(expense.categoryId)
    Card {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(cat.emoji, fontSize = 24.sp)
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(cat.labelRes),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                val sub = buildString {
                    append(expense.timestamp.timeLabel())
                    if (expense.note.isNotBlank()) append(" • ${expense.note}")
                }
                Text(sub, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                expense.amount.money(currency),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete))
            }
        }
    }
}

@Composable
fun EmptyState() {
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("🧾", fontSize = 40.sp)
        Text(stringResource(R.string.no_expenses), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(R.string.no_expenses_hint), style = MaterialTheme.typography.bodySmall)
    }
}
