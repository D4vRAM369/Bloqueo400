package io.github.d4vram369.bloqueo400.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.d4vram369.bloqueo400.*
import io.github.d4vram369.bloqueo400.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    status: FilterStatus,
    rules: Set<String>,
    enabled: Boolean,
    onAuthorize: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onOpenHelp: () -> Unit,
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val focus = LocalFocusManager.current
    var adding by rememberSaveable { mutableStateOf(false) }

    fun removeWithUndo(rule: String) {
        focus.clearFocus() // The keyboard would cover "Deshacer".
        onRemove(rule)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(
                resources.getString(R.string.rule_removed, displayRule(rule)),
                resources.getString(R.string.undo),
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) onAdd(rule)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BrandMark(32.dp)
                        Text(stringResource(R.string.app_name), Modifier.padding(start = 12.dp))
                    }
                },
                actions = {
                    IconButton(onClick = onOpenHelp) {
                        Icon(painterResource(R.drawable.ic_info), stringResource(R.string.help_title))
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                // Material hides the label from screen readers, so the icon carries the name.
                icon = { Icon(painterResource(R.drawable.ic_add), stringResource(R.string.add)) },
                text = { Text(stringResource(R.string.add)) },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier.padding(padding).consumeWindowInsets(padding).imePadding()
                .verticalScroll(rememberScrollState())
                // Bottom space so the floating button never covers the last card.
                .padding(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            StatusCard(status, rules.size, enabled, onAuthorize, onEnabledChange)
            val (numbers, prefixes) = rules.sorted().partition { ruleKind(it) == RuleKind.NUMBER }
            RuleGroup(R.string.blocked_prefixes, prefixes, ::removeWithUndo)
            RuleGroup(R.string.blocked_numbers, numbers, ::removeWithUndo)
            NumberTester(status, rules)
        }
    }

    if (adding) AddRuleSheet(rules, onAdd = { onAdd(it); adding = false }, onDismiss = { adding = false })
}

private fun displayRule(rule: String) =
    if (ruleKind(rule) == RuleKind.NUMBER) blockedPattern(rule) else rule

@Composable
private fun StatusCard(
    status: FilterStatus,
    ruleCount: Int,
    enabled: Boolean,
    onAuthorize: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        FilterStatus.PROTECTED -> Color(if (colors.surface.red < .5f) 0xFF004F5F else 0xFF064050) to Color.White
        FilterStatus.PAUSED, FilterStatus.NO_RULES -> colors.surfaceVariant to colors.onSurface
        FilterStatus.NOT_AUTHORIZED, FilterStatus.UNSUPPORTED -> colors.errorContainer to colors.onErrorContainer
    }
    val authorized = status != FilterStatus.NOT_AUTHORIZED && status != FilterStatus.UNSUPPORTED
    val title = when (status) {
        FilterStatus.PROTECTED -> R.string.status_protected
        FilterStatus.PAUSED -> R.string.status_paused
        FilterStatus.NO_RULES -> R.string.status_no_rules
        FilterStatus.NOT_AUTHORIZED -> R.string.status_not_authorized
        FilterStatus.UNSUPPORTED -> R.string.status_unsupported
    }
    val detail = when (status) {
        FilterStatus.PROTECTED -> pluralStringResource(R.plurals.status_protected_detail, ruleCount, ruleCount)
        FilterStatus.PAUSED, FilterStatus.NO_RULES -> stringResource(R.string.status_all_allowed)
        FilterStatus.NOT_AUTHORIZED -> stringResource(R.string.status_not_authorized_detail)
        FilterStatus.UNSUPPORTED -> stringResource(R.string.status_unsupported_detail)
    }
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), color = container, contentColor = content) {
        Column(Modifier.padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Icon(
                    painterResource(if (authorized) R.drawable.ic_shield else R.drawable.ic_warning),
                    null, Modifier.size(32.dp),
                )
                if (authorized) {
                    val label = stringResource(R.string.enable_rules)
                    Switch(
                        enabled, onEnabledChange, Modifier.semantics { contentDescription = label },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Color(0xFFA6EEFF), checkedThumbColor = Color(0xFF064050),
                        ),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(stringResource(title), style = MaterialTheme.typography.headlineSmall)
            Text(detail, style = MaterialTheme.typography.bodyMedium)
            if (status == FilterStatus.NOT_AUTHORIZED) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onAuthorize,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError),
                ) { Text(stringResource(R.string.authorize)) }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) = Text(
    text, Modifier.semantics { heading() },
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    style = MaterialTheme.typography.titleSmall,
)

@Composable
private fun RuleGroup(title: Int, rules: List<String>, onRemove: (String) -> Unit) {
    if (rules.isEmpty()) return
    Column {
        SectionTitle(stringResource(title))
        FlowRow(
            Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            rules.forEach { rule ->
                val text = displayRule(rule)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Row(Modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (ruleKind(rule) == RuleKind.NUMBER) {
                            Icon(painterResource(R.drawable.ic_phone), null, Modifier.padding(end = 8.dp).size(18.dp))
                        }
                        Text(text, style = MaterialTheme.typography.labelLarge)
                        // Only the cross removes the rule: touching the number must be harmless.
                        Box(
                            Modifier.size(width = 44.dp, height = 40.dp).clickable(role = Role.Button) { onRemove(rule) },
                            Alignment.Center,
                        ) {
                            Icon(
                                painterResource(R.drawable.ic_close),
                                stringResource(R.string.remove_rule, text), Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberTester(status: FilterStatus, rules: Set<String>) {
    var number by rememberSaveable { mutableStateOf("") }
    var tested by rememberSaveable { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    fun test() { tested = true; focus.clearFocus() } // The keyboard would cover the result.
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(R.string.test_title))
        OutlinedCard(
            colors = CardDefaults.outlinedCardColors(MaterialTheme.colorScheme.surfaceContainerLowest),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        number, { number = it; tested = false }, Modifier.weight(1f),
                        label = { Text(stringResource(R.string.test_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { test() }),
                    )
                    TextButton(::test) { Text(stringResource(R.string.test_action)) }
                }
                if (tested) {
                    val rule = PrefixMatcher.matchingRule(number, rules)
                    Column(Modifier.padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite }) {
                        Text(
                            when {
                                rule != null -> stringResource(R.string.test_blocked, displayRule(rule))
                                number.count(Char::isDigit) < 9 -> stringResource(R.string.test_incomplete)
                                else -> stringResource(R.string.test_allowed)
                            },
                            color = if (rule != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        )
                        // Android never asks the filter about saved contacts.
                        if (rule != null) Text(
                            stringResource(
                                if (status == FilterStatus.PROTECTED) R.string.contact_note else R.string.test_inactive,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}
