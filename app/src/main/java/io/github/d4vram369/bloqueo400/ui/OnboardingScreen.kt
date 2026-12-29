package io.github.d4vram369.bloqueo400.ui

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.d4vram369.bloqueo400.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// The header looks the same in both themes: it is the brand colour.
private val Petrol = Color(0xFF064050)
private val Deep = Color(0xFF032A35)
private val Ice = Color(0xFFA6EEFF)
private val Faded = Color(0xFF9FC4CD)

private class Call(val number: String, val note: Int, val time: String = "")

/** [days] = 0 means a permanent rule. */
private class Page(
    val prefix: String, val days: Int, val duration: Int,
    val title: Int, val body: Int, val warning: Int?, val calls: List<Call>,
)

private val Pages = listOf(
    Page(
        "400", 0, R.string.duration_forever, R.string.guide_1_title, R.string.guide_1_body, null,
        listOf("400 118 320", "400 902 771", "400 455 016").map { Call(it, R.string.guide_rejected) },
    ),
    Page(
        "62023", 3, R.string.duration_3d, R.string.guide_2_title, R.string.guide_2_body, null,
        // Real blocked calls.
        listOf(
            "620 23 20 45" to "14:02", "620 23 68 97" to "14:01",
            "620 23 53 69" to "14:00", "620 23 43 47" to "12:20",
        ).map { (number, time) -> Call(number, R.string.guide_thursday, time) },
    ),
    Page(
        "614", 7, R.string.duration_7d, R.string.guide_3_title, R.string.guide_3_body, R.string.guide_3_warning,
        listOf(
            "614 02 44 58" to "19:09", "614 80 52 94" to "19:09",
            "614 73 91 12" to "19:08", "614 19 16 36" to "17:42",
        ).map { (number, time) -> Call(number, R.string.guide_monday, time) },
    ),
)

@Composable
fun OnboardingScreen(authorized: Boolean, onFinish: () -> Unit, onAuthorize: () -> Unit) {
    val pager = rememberPagerState { Pages.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == Pages.lastIndex
    BackHandler {
        if (pager.currentPage == 0) onFinish()
        else scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
    }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalPager(pager, Modifier.weight(1f)) { index ->
                val page = Pages[index]
                // Scrolls on small phones and with large text.
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Hero(page, rolling = page.prefix == "614" && pager.currentPage == index, onSkip = onFinish)
                    Column(Modifier.padding(24.dp), Arrangement.spacedBy(10.dp)) {
                        Text(
                            stringResource(page.title), Modifier.semantics { heading() },
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
                        )
                        Text(
                            stringResource(page.body),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        page.warning?.let {
                            Row(Modifier.height(IntrinsicSize.Min), Arrangement.spacedBy(10.dp)) {
                                Box(Modifier.width(3.dp).fillMaxHeight().background(TimeAmber))
                                Text(stringResource(it), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 24.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
                Arrangement.SpaceBetween, Alignment.CenterVertically,
            ) {
                val label = stringResource(R.string.guide_page, pager.currentPage + 1, Pages.size)
                Row(Modifier.semantics { contentDescription = label }, Arrangement.spacedBy(6.dp)) {
                    repeat(Pages.size) {
                        val on = it == pager.currentPage
                        Box(
                            Modifier.size(width = if (on) 24.dp else 8.dp, height = 8.dp).clip(CircleShape)
                                .background(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        )
                    }
                }
                Button({
                    when {
                        !last -> scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                        authorized -> onFinish()
                        else -> onAuthorize()
                    }
                }) {
                    Text(stringResource(
                        when {
                            !last -> R.string.guide_next
                            authorized -> R.string.guide_start
                            else -> R.string.authorize
                        },
                    ))
                }
            }
        }
    }
}

@Composable
private fun Hero(page: Page, rolling: Boolean, onSkip: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(Petrol).statusBarsPadding().padding(start = 20.dp, end = 20.dp, bottom = 22.dp),
        Arrangement.spacedBy(18.dp),
    ) {
        TextButton(onSkip, Modifier.align(Alignment.End), colors = ButtonDefaults.textButtonColors(contentColor = Ice)) {
            Text(stringResource(R.string.guide_skip))
        }
        NumberMask(page.prefix, rolling, page.calls.map { it.number.filter(Char::isDigit).drop(page.prefix.length) })
        Column(Modifier.clip(RoundedCornerShape(16.dp)).background(Deep).padding(horizontal = 14.dp, vertical = 6.dp)) {
            page.calls.forEach { call ->
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), Arrangement.SpaceBetween) {
                    Text(call.number, color = Color.White, textDecoration = TextDecoration.LineThrough, fontSize = 13.sp)
                    Text(stringResource(call.note, call.time), color = Faded, fontSize = 13.sp)
                }
            }
        }
        // One segment per day, so the length of the block can be seen.
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            val color = if (page.days == 0) Ice else TimeAmber
            repeat(maxOf(page.days, 1)) { Box(Modifier.weight(1f).height(6.dp).clip(CircleShape).background(color)) }
            Text(
                stringResource(page.duration), Modifier.padding(start = 8.dp),
                color = color, style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/** Nine slots: the prefix is fixed, the rest stands for "any digit". */
@Composable
private fun NumberMask(prefix: String, rolling: Boolean, endings: List<String>) {
    var hidden by remember { mutableStateOf("······") }
    val resolver = LocalContext.current.contentResolver
    LaunchedEffect(rolling) {
        // Stays still when the phone has animations turned off.
        val animate = Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
        // Cycles through the callers listed below.
        var next = 0
        while (rolling && animate) {
            hidden = endings[next++ % endings.size]
            delay(1600)
        }
    }
    val digits = prefix + hidden.take(9 - prefix.length)
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = prefix },
        Arrangement.Center,
    ) {
        digits.forEachIndexed { i, digit ->
            val fixed = i < prefix.length
            val shape = RoundedCornerShape(7.dp)
            Box(
                Modifier.padding(end = if (i == 8) 0.dp else if (i % 3 == 2) 10.dp else 3.dp)
                    .weight(1f, fill = false).widthIn(max = 28.dp).fillMaxWidth().height(46.dp).clip(shape)
                    .then(if (fixed) Modifier.background(Color.White) else Modifier.border(1.5.dp, Color.White.copy(alpha = .3f), shape)),
                Alignment.Center,
            ) {
                Text(digit.toString(), color = if (fixed) Petrol else Ice, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
