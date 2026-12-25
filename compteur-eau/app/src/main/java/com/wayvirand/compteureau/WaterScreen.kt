package com.wayvirand.compteureau

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun WaterScreen(
    state: UiState,
    onAdd: () -> Unit,
    onRemove: () -> Unit,
    onGoalChange: (Int) -> Unit,
    onGlassMlChange: (Int) -> Unit,
) {
    val log = state.log
    val day = log.day(state.today)
    Scaffold { insets ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(insets)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(stringResource(R.string.today), style = MaterialTheme.typography.headlineMedium)
            ProgressRing(day)
            Text(
                stringResource(R.string.volume_progress, day.glasses * log.glassMl, day.goal * log.glassMl),
                style = MaterialTheme.typography.bodyLarge,
            )
            val remaining = day.goal - day.glasses
            Text(
                if (day.reached) stringResource(R.string.goal_reached)
                else pluralStringResource(R.plurals.remaining, remaining, remaining),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(stringResource(R.string.add_glass), style = MaterialTheme.typography.titleMedium)
            }
            OutlinedButton(
                onClick = onRemove,
                enabled = day.glasses > 0,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.remove_glass)) }
            GoalsCard(log, onGoalChange, onGlassMlChange)
            HistoryCard(log, state.today)
        }
    }
}

@Composable
private fun ProgressRing(day: DayEntry) {
    val progress by animateFloatAsState(
        targetValue = (day.glasses.toFloat() / day.goal).coerceIn(0f, 1f),
        label = "progress",
    )
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxSize().clearAndSetSemantics {},
            strokeWidth = 16.dp,
            trackColor = MaterialTheme.colorScheme.primaryContainer,
            strokeCap = StrokeCap.Round,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(R.string.progress_glasses, day.glasses, day.goal),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(stringResource(R.string.glasses_unit), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun GoalsCard(log: WaterLog, onGoalChange: (Int) -> Unit, onGlassMlChange: (Int) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.goals), style = MaterialTheme.typography.titleLarge)
            Stepper(
                label = stringResource(R.string.daily_goal),
                value = pluralStringResource(R.plurals.value_glasses, log.goal, log.goal),
                canDecrease = log.goal > WaterLog.MIN_GOAL,
                canIncrease = log.goal < WaterLog.MAX_GOAL,
                onChange = onGoalChange,
            )
            Stepper(
                label = stringResource(R.string.glass_size),
                value = stringResource(R.string.value_ml, log.glassMl),
                canDecrease = log.glassMl > WaterLog.MIN_GLASS_ML,
                canIncrease = log.glassMl < WaterLog.MAX_GLASS_ML,
                onChange = { onGlassMlChange(it * WaterLog.GLASS_STEP_ML) },
            )
        }
    }
}

/** [onChange] reçoit -1 ou +1. */
@Composable
private fun Stepper(
    label: String,
    value: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onChange: (Int) -> Unit,
) {
    val decrease = stringResource(R.string.decrease, label)
    val increase = stringResource(R.string.increase, label)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        FilledTonalIconButton(
            onClick = { onChange(-1) },
            enabled = canDecrease,
            modifier = Modifier.semantics { contentDescription = decrease },
        ) { Text("−", Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge) }
        FilledTonalIconButton(
            onClick = { onChange(1) },
            enabled = canIncrease,
            modifier = Modifier.semantics { contentDescription = increase },
        ) { Text("+", Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge) }
    }
}

@Composable
private fun HistoryCard(log: WaterLog, today: LocalDate) {
    val streak = log.streak(today)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.last_days), style = MaterialTheme.typography.titleLarge)
            Text(pluralStringResource(R.plurals.streak, streak, streak))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                log.lastDays(today).forEach { (date, entry) -> DayBar(date, entry) }
            }
        }
    }
}

@Composable
private fun DayBar(date: LocalDate, entry: DayEntry) {
    val name = date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.FRENCH)
    val summary = stringResource(R.string.day_summary, name, entry.glasses, entry.goal)
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(6.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clearAndSetSemantics { contentDescription = summary },
    ) {
        Text("${entry.glasses}", style = MaterialTheme.typography.labelMedium)
        Box(
            Modifier.width(24.dp).height(80.dp).clip(shape).background(colors.primaryContainer),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight((entry.glasses.toFloat() / entry.goal).coerceIn(0f, 1f))
                    .background(if (entry.reached) colors.primary else colors.primary.copy(alpha = 0.55f)),
            )
        }
        Text(
            date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.FRENCH),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
