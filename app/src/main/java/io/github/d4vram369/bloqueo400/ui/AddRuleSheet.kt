package io.github.d4vram369.bloqueo400.ui

import android.text.format.DateUtils
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.d4vram369.bloqueo400.*
import io.github.d4vram369.bloqueo400.R

private val Durations = listOf<Pair<Int, Long?>>(
    R.string.duration_forever to null,
    R.string.duration_1d to DAY,
    R.string.duration_3d to 3 * DAY,
    R.string.duration_7d to 7 * DAY,
    R.string.duration_30d to 30 * DAY,
    R.string.duration_other to null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRuleSheet(
    existing: Set<String>,
    temporary: Set<String>,
    onAdd: (rule: String, length: Long?, replaces: String?, durationChanged: Boolean) -> Unit,
    onDismiss: () -> Unit,
    /** Rule being edited, with its timer; null when adding. */
    editing: String? = null,
    timer: Timer? = null,
) {
    // The duration the edited rule already has: a preset, or "Other" with its number.
    val preset = Durations.indexOfFirst { it.second == timer?.length }
    var input by rememberSaveable { mutableStateOf(editing.orEmpty()) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    // Index into Durations; 0 is "Always", the last one is "Other".
    val startChoice = if (timer == null) 0 else if (preset > 0) preset else Durations.lastIndex
    val startDays = timer != null && timer.length % DAY == 0L
    val startCustom = if (startChoice == Durations.lastIndex && timer != null)
        (timer.length / if (startDays) DAY else HOUR).toString() else ""
    var choice by rememberSaveable { mutableIntStateOf(startChoice) }
    var custom by rememberSaveable { mutableStateOf(startCustom) }
    var inDays by rememberSaveable { mutableStateOf(startDays) }
    val other = choice == Durations.lastIndex
    val length = if (other) customLength(custom, inDays) else Durations[choice].second
    val check = checkNewRule(input, existing - setOfNotNull(editing), temporary)
    val durationChanged = choice != startChoice || (other && (custom != startCustom || inDays != startDays))
    val countFocus = remember { FocusRequester() }
    // The keyboard leaves little room: focusing the field also scrolls it into view.
    LaunchedEffect(other) { if (other) countFocus.requestFocus() }
    val dangerous = check is NewRule.Valid && check.needsConfirmation

    fun submit() {
        if (check is NewRule.Valid && !(other && length == null)) onAdd(check.rule, length, check.replaces, durationChanged)
        else submitted = true
    }

    // An unfinished prefix is not an error until the person tries to add it.
    val error = when (check) {
        NewRule.Duplicate -> R.string.add_error_duplicate
        NewRule.LimitReached -> R.string.add_error_limit
        NewRule.Invalid -> if (submitted) R.string.add_error_invalid else null
        is NewRule.Valid -> if (dangerous) R.string.add_blocks_spain else null
    }

    ModalBottomSheet(onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        // The buttons stay outside the scrolling part, so the keyboard never hides them.
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Asked for here: the sheet is its own window, with its own focus.
            val focus = LocalFocusManager.current
            Text(
                stringResource(if (editing == null) R.string.add_title else R.string.edit_title),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(stringResource(R.string.add_help), style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                input, { input = it; submitted = false }, Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.add_label)) },
                singleLine = true,
                isError = error != null,
                supportingText = {
                    when {
                        error != null -> Text(stringResource(error))
                        check is NewRule.Valid && ruleKind(check.rule) == RuleKind.NUMBER ->
                            Text(stringResource(R.string.add_blocks_number) + ". " + stringResource(R.string.contact_note))
                        check is NewRule.Valid ->
                            Text(stringResource(R.string.add_blocks_pattern, blockedPattern(check.rule)))
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                // The keyboard's Done key never skips the red warning.
                keyboardActions = KeyboardActions(onDone = { if (dangerous) defaultKeyboardAction(ImeAction.Done) else submit() }),
            )
            Text(stringResource(R.string.duration_title), style = MaterialTheme.typography.titleSmall)
            Column(Modifier.selectableGroup(), Arrangement.spacedBy(6.dp)) {
                Durations.indices.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { i ->
                            Surface(
                                selected = choice == i,
                                onClick = {
                                    choice = i
                                    // Hiding the keyboard shows the end date under the buttons.
                                    if (i != Durations.lastIndex) focus.clearFocus()
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).semantics { role = Role.RadioButton },
                                shape = RoundedCornerShape(12.dp),
                                color = if (choice == i) TimeAmber else MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = if (choice == i) OnTimeAmber else MaterialTheme.colorScheme.onSurface,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(stringResource(Durations[i].first), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
            if (other) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        custom, { custom = it.filter(Char::isDigit).take(3) }, Modifier.weight(1f).focusRequester(countFocus),
                        label = { Text(stringResource(R.string.duration_count)) },
                        singleLine = true,
                        isError = length == null && (submitted || custom.isNotEmpty()),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (dangerous) defaultKeyboardAction(ImeAction.Done) else submit() }),
                    )
                    SingleChoiceSegmentedButtonRow(Modifier.weight(1f)) {
                        listOf(R.string.unit_hours, R.string.unit_days).forEachIndexed { i, label ->
                            SegmentedButton(
                                selected = inDays == (i == 1),
                                onClick = { inDays = i == 1 },
                                shape = SegmentedButtonDefaults.itemShape(i, 2),
                                icon = {},
                            ) { Text(stringResource(label)) }
                        }
                    }
                }
                if (length == null && (submitted || custom.isNotEmpty())) Text(
                    stringResource(R.string.duration_error),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            // Untouched, a running rule keeps its end date.
            val keptUntil = timer?.until?.takeIf { !durationChanged && System.currentTimeMillis() < it }
            if (length != null) Text(
                stringResource(
                    R.string.duration_until,
                    DateUtils.formatDateTime(
                        LocalContext.current, keptUntil ?: (System.currentTimeMillis() + length),
                        DateUtils.FORMAT_SHOW_WEEKDAY or DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME,
                    ),
                ),
                color = timeText(),
                style = MaterialTheme.typography.bodySmall,
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(8.dp)) {
                    Text("💡 " + stringResource(R.string.add_tip_title), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.add_tip_example), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.add_tip_caution), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        FlowRow(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onDismiss) { Text(stringResource(R.string.cancel)) }
            Button(
                ::submit,
                colors = if (dangerous) ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ) else ButtonDefaults.buttonColors(),
            ) { Text(
                    stringResource(
                        when {
                            dangerous -> R.string.add_anyway
                            editing != null -> R.string.save
                            else -> R.string.add
                        },
                    ),
                ) }
        }
    }
}
