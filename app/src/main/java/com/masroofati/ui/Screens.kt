package com.masroofati.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.masroofati.Prefs
import com.masroofati.R
import com.masroofati.data.Expense
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val numberFormat = java.text.DecimalFormat("#,##0.##")

fun money(value: Double, currency: String): String =
    numberFormat.format(value) + " " + currency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasroofatiApp(vm: MainViewModel, onLanguageChanged: () -> Unit) {
    var tab by rememberSaveable { mutableStateOf(0) }
    val snackbar = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.app_name)) })
        },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Text("\u270D", fontSize = 18.sp) },
                    label = { Text(stringResource(R.string.tab_add)) }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Text("\uD83D\uDCCA", fontSize = 18.sp) },
                    label = { Text(stringResource(R.string.tab_month)) }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Text("\u2699", fontSize = 18.sp) },
                    label = { Text(stringResource(R.string.tab_settings)) }
                )
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                0 -> AddScreen(vm, snackbar)
                1 -> MonthScreen(vm)
                else -> SettingsScreen(onLanguageChanged)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddScreen(vm: MainViewModel, snackbar: SnackbarHostState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currency = remember { Prefs.currency(context) }

    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var selected by rememberSaveable { mutableStateOf(Categories.all.first().key) }

    val todayTotal by vm.todayTotal.collectAsStateWithLifecycle()
    val monthTotal by vm.currentMonthTotal.collectAsStateWithLifecycle()
    val todayList by vm.todayExpenses.collectAsStateWithLifecycle()
    val savedMsg = stringResource(R.string.saved)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TotalCard(
                    title = stringResource(R.string.today_total),
                    value = money(todayTotal, currency),
                    modifier = Modifier.weight(1f)
                )
                TotalCard(
                    title = stringResource(R.string.month_total),
                    value = money(monthTotal, currency),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = amount,
                onValueChange = { input ->
                    amount = input.filter { it.isDigit() || it == '.' }
                },
                label = { Text(stringResource(R.string.amount)) },
                suffix = { Text(currency) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                textStyle = MaterialTheme.typography.headlineSmall.copy(textAlign = TextAlign.Start),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                stringResource(R.string.category),
                style = MaterialTheme.typography.labelLarge
            )
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Categories.all.forEach { cat ->
                    FilterChip(
                        selected = selected == cat.key,
                        onClick = { selected = cat.key },
                        label = { Text(cat.emoji + " " + stringResource(cat.labelRes)) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.note)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    val value = amount.toDoubleOrNull() ?: 0.0
                    if (value > 0.0) {
                        vm.add(value, selected, note)
                        amount = ""
                        note = ""
                        scope.launch { snackbar.showSnackbar(savedMsg) }
                    }
                },
                enabled = (amount.toDoubleOrNull() ?: 0.0) > 0.0,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.height(0.dp))
                Text("  " + stringResource(R.string.save), fontSize = 18.sp)
            }
        }

        item {
            Text(
                stringResource(R.string.today_entries),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (todayList.isEmpty()) {
            item { Text(stringResource(R.string.no_data)) }
        } else {
            items(todayList, key = { it.id }) { expense ->
                ExpenseRow(expense, currency) { vm.remove(expense) }
            }
        }
    }
}

@Composable
fun MonthScreen(vm: MainViewModel) {
    val context = LocalContext.current
    val currency = remember { Prefs.currency(context) }

    val month by vm.month.collectAsStateWithLifecycle()
    val total by vm.monthTotal.collectAsStateWithLifecycle()
    val byCategory by vm.monthByCategory.collectAsStateWithLifecycle()
    val expenses by vm.monthExpenses.collectAsStateWithLifecycle()

    val monthLabel = remember(month, Locale.getDefault()) {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date(month.start))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { vm.changeMonth(-1) }) {
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null)
                }
                Text(monthLabel, style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = { vm.changeMonth(1) }) {
                    Icon(Icons.Default.KeyboardArrowLeft, contentDescription = null)
                }
            }
        }

        item {
            TotalCard(
                title = stringResource(R.string.month_total),
                value = money(total, currency),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                stringResource(R.string.by_category),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (byCategory.isEmpty()) {
            item { Text(stringResource(R.string.no_data)) }
        } else {
            items(byCategory) { row ->
                val share = if (total > 0) (row.total / total).toFloat() else 0f
                val cat = Categories.byKey(row.category)
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(cat.emoji + " " + stringResource(cat.labelRes))
                        Text(
                            money(row.total, currency) +
                                "  (" + (share * 100).toInt() + "%)",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(5.dp)
                            )
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(share)
                                .height(10.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary,
                                    RoundedCornerShape(5.dp)
                                )
                        )
                    }
                }
            }
        }

        item {
            Text(
                stringResource(R.string.all_entries),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(expenses, key = { it.id }) { expense ->
            ExpenseRow(expense, currency) { vm.remove(expense) }
        }
    }
}

@Composable
fun SettingsScreen(onLanguageChanged: () -> Unit) {
    val context = LocalContext.current
    var currency by rememberSaveable { mutableStateOf(Prefs.currency(context)) }
    val lang = Prefs.language(context)

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            stringResource(R.string.language),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = lang == "ar",
                onClick = {
                    Prefs.setLanguage(context, "ar")
                    onLanguageChanged()
                },
                label = { Text("العربية") }
            )
            FilterChip(
                selected = lang == "en",
                onClick = {
                    Prefs.setLanguage(context, "en")
                    onLanguageChanged()
                },
                label = { Text("English") }
            )
        }

        Text(
            stringResource(R.string.currency),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = currency,
            onValueChange = {
                currency = it
                Prefs.setCurrency(context, it)
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            stringResource(R.string.offline_note),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
fun TotalCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ExpenseRow(expense: Expense, currency: String, onDelete: () -> Unit) {
    val cat = Categories.byKey(expense.category)
    val time = remember(expense.date) {
        SimpleDateFormat("dd/MM  HH:mm", Locale.getDefault()).format(Date(expense.date))
    }

    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(cat.emoji, fontSize = 22.sp)
            Spacer(Modifier.height(0.dp))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(
                    stringResource(cat.labelRes),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (expense.note.isBlank()) time else expense.note + "  •  " + time,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Text(money(expense.amount, currency), fontWeight = FontWeight.Bold)
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = null)
            }
        }
    }
}
