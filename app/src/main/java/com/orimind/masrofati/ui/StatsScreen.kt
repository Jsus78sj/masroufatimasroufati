package com.orimind.masrofati.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orimind.masrofati.R
import com.orimind.masrofati.data.Expense
import com.orimind.masrofati.util.dayLabel
import com.orimind.masrofati.util.localized
import com.orimind.masrofati.util.money
import com.orimind.masrofati.util.toLocalDate
import kotlin.math.roundToInt

@Composable
fun StatsScreen(
    vm: MainViewModel,
    onDelete: (Expense) -> Unit,
    modifier: Modifier = Modifier
) {
    val month by vm.month.collectAsState()
    val total by vm.monthTotal.collectAsState()
    val list by vm.monthExpenses.collectAsState()
    val totals by vm.categoryTotals.collectAsState()
    val currency by vm.currency.collectAsState()

    val grouped = list.groupBy { it.timestamp.toLocalDate() }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MonthSummaryCard(
                month = month,
                total = total,
                count = list.size,
                currency = currency,
                onPrev = vm::previousMonth,
                onNext = vm::nextMonth
            )
        }

        if (totals.isEmpty()) {
            item { EmptyState() }
            return@LazyColumn
        }

        item {
            Card {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        stringResource(R.string.by_category),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Box(contentAlignment = Alignment.Center) {
                        DonutChart(
                            slices = totals.map { it.category.color to it.fraction },
                            modifier = Modifier.size(180.dp)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(totals.first().category.emoji, fontSize = 26.sp)
                            Text(
                                stringResource(totals.first().category.labelRes),
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                "${(totals.first().fraction * 100).roundToInt().localized()}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        items(totals, key = { it.category.id }) { row ->
            Card {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${row.category.emoji}  ${stringResource(row.category.labelRes)}")
                        Text(
                            row.total.money(currency),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { row.fraction },
                        color = row.category.color,
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${(row.fraction * 100).roundToInt().localized()}%",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        item {
            Text(
                stringResource(R.string.month_expenses),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        grouped.forEach { (day, dayItems) ->
            item(key = "day-$day") {
                Text(
                    day.dayLabel(),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(dayItems, key = { it.id }) { expense ->
                ExpenseRow(expense, currency) { onDelete(expense) }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
fun DonutChart(
    slices: List<Pair<androidx.compose.ui.graphics.Color, Float>>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier) {
        val stroke = size.minDimension * 0.20f
        var start = -90f
        slices.forEach { (color, fraction) ->
            val sweep = fraction * 360f
            drawArc(
                color = color,
                startAngle = start,
                sweepAngle = (sweep - 2f).coerceAtLeast(0.5f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Butt),
                topLeft = Offset(stroke / 2f, stroke / 2f),
                size = Size(size.width - stroke, size.height - stroke)
            )
            start += sweep
        }
    }
}
