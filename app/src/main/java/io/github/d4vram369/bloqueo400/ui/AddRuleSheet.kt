package io.github.d4vram369.bloqueo400.ui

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRuleSheet(existing: Set<String>, onAdd: (String) -> Unit, onDismiss: () -> Unit) {
    var input by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val check = checkNewRule(input, existing)
    val dangerous = check is NewRule.Valid && check.needsConfirmation

    fun submit() { if (check is NewRule.Valid) onAdd(check.rule) else submitted = true }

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
            Text(stringResource(R.string.add_title), style = MaterialTheme.typography.titleLarge)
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
            ) { Text(stringResource(if (dangerous) R.string.add_anyway else R.string.add)) }
        }
    }
}
