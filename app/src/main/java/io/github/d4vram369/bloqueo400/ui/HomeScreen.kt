package io.github.d4vram369.bloqueo400.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.d4vram369.bloqueo400.*
import io.github.d4vram369.bloqueo400.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    status: (now: Long) -> FilterStatus,
    rules: Set<String>,
    timers: Map<String, Timer>,
    enabled: Boolean,
    dark: Boolean,
    onToggleDark: () -> Unit,
    onAuthorize: () -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onPut: (rule: String, timer: Timer?, replaces: String?) -> Unit,
    onRemove: (String) -> Unit,
    onOpenHelp: () -> Unit,
) {
    // Time left and finished rules must change while the screen stays open.
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(timers) {
        while (true) { now = System.currentTimeMillis(); delay(15_000) }
    }
    val active = activeRules(rules, timers, now)
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    val focus = LocalFocusManager.current
    var adding by rememberSaveable { mutableStateOf(false) }
    var editing by rememberSaveable { mutableStateOf<String?>(null) }

    fun removeWithUndo(rule: String) {
        focus.clearFocus() // The keyboard would cover "Deshacer".
        val timer = timers[rule]
        onRemove(rule)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(
                resources.getString(R.string.rule_removed, displayRule(rule)),
                resources.getString(R.string.undo),
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) onPut(rule, timer, null)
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
                    IconButton(onClick = onToggleDark) {
                        Icon(
                            painterResource(if (dark) R.drawable.ic_light else R.drawable.ic_dark),
                            stringResource(if (dark) R.string.theme_light else R.string.theme_dark),
                        )
                    }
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
            val current = status(now)
            StatusCard(current, active.size, enabled, onAuthorize, onEnabledChange)
            val (numbers, prefixes) = rules.sorted().partition { ruleKind(it) == RuleKind.NUMBER }
            val repeat = { rule: String ->
                timers[rule]?.let { onPut(rule, Timer(System.currentTimeMillis() + it.length, it.length), null) }
                Unit
            }
            RuleGroup(R.string.blocked_prefixes, prefixes, timers, now, repeat, { editing = it }, ::removeWithUndo)
            RuleGroup(R.string.blocked_numbers, numbers, timers, now, repeat, { editing = it }, ::removeWithUndo)
            NumberTester(current, active)
        }
    }

    if (adding || editing != null) {
        val old = editing
        val close = { adding = false; editing = null }
        AddRuleSheet(
            rules, timers.keys,
            onAdd = { rule, length, replaces, durationChanged ->
                val timer = savedTimer(timers[old], durationChanged, length, System.currentTimeMillis())
                if (old != null && old != rule) onRemove(old)
                onPut(rule, timer, replaces)
                close()
            },
            onDismiss = close,
            editing = old,
            timer = timers[old],
        )
    }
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
private fun RuleGroup(
    title: Int,
    rules: List<String>,
    timers: Map<String, Timer>,
    now: Long,
    onRepeat: (String) -> Unit,
    onEdit: (String) -> Unit,
    onRemove: (String) -> Unit,
) {
    if (rules.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(stringResource(title))
        rules.forEach { rule -> RuleRow(rule, timers[rule], now, { onRepeat(rule) }, { onEdit(rule) }, { onRemove(rule) }) }
    }
}

@Composable
private fun RuleRow(
    rule: String,
    timer: Timer?,
    now: Long,
    onRepeat: () -> Unit,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val done = timer != null && now >= timer.until
    val text = blockedPattern(rule)
    Surface(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = if (done) Color.Transparent else colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, if (done) colors.outline else colors.outlineVariant),
    ) {
        Column(Modifier.padding(start = 14.dp, top = 8.dp, bottom = 10.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (ruleKind(rule) == RuleKind.NUMBER) {
                    Icon(painterResource(R.drawable.ic_phone), null, Modifier.padding(end = 10.dp).size(18.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        text,
                        color = if (done) colors.onSurfaceVariant else colors.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        when {
                            timer == null -> stringResource(R.string.duration_forever)
                            done -> stringResource(R.string.rule_finished)
                            else -> remainingText(remaining(timer.until, now))
                        },
                        color = if (timer != null && !done) timeText() else colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (done) TextButton(onRepeat) { Text(stringResource(R.string.repeat)) }
                IconButton(onEdit) {
                    Icon(painterResource(R.drawable.ic_edit), stringResource(R.string.edit_rule, text), Modifier.size(18.dp))
                }
                // Only the cross removes the rule: touching the number must be harmless.
                IconButton(onRemove) {
                    Icon(
                        painterResource(R.drawable.ic_close),
                        stringResource(R.string.remove_rule, text), Modifier.size(18.dp),
                    )
                }
            }
            if (timer != null && !done && timer.length > 0) {
                Box(
                    Modifier.fillMaxWidth().padding(top = 6.dp, end = 10.dp).height(4.dp)
                        .clip(CircleShape).background(TimeAmber.copy(alpha = .2f)),
                ) {
                    Box(
                        Modifier.fillMaxHeight()
                            .fillMaxWidth(((timer.until - now).toFloat() / timer.length).coerceIn(0f, 1f))
                            .background(TimeAmber),
                    )
                }
            }
        }
    }
}

@Composable
private fun remainingText(left: Remaining): String = pluralStringResource(
    when (left.unit) {
        TimeUnitName.DAYS -> R.plurals.left_days
        TimeUnitName.HOURS -> R.plurals.left_hours
        TimeUnitName.MINUTES -> R.plurals.left_minutes
    },
    left.count, left.count,
)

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
