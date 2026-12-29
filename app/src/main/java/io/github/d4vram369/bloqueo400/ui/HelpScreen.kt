package io.github.d4vram369.bloqueo400.ui

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.d4vram369.bloqueo400.R

private const val REPO = "https://github.com/D4vRAM369/Bloqueo400"

// Obtainium's site redirects to the app and explains what it is when it is not installed.
private val OBTAINIUM = "https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/" + Uri.encode(
    """{"id":"io.github.d4vram369.bloqueo400","url":"$REPO","author":"D4vRAM369","name":"Bloqueo400"}"""
)

private class Link(val icon: Int, val label: Int, val url: String, val background: Color, val tint: Color)

private val Links = listOf(
    Link(R.drawable.ic_github, R.string.link_github, REPO, Color(0xFF181717), Color.White),
    Link(R.drawable.ic_obtainium, R.string.link_obtainium, OBTAINIUM, Color(0xFFEDE7FF), Color(0xFF6A3DE8)),
    Link(R.drawable.ic_buymeacoffee, R.string.link_buymeacoffee, "https://www.buymeacoffee.com/D4vRAM369", Color(0xFFFFDD00), Color.Black),
    Link(R.drawable.ic_kofi, R.string.link_kofi, "https://ko-fi.com/d4vram369", Color(0xFFFF6433), Color.White),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(versionName: String, onBack: () -> Unit, onOpenLink: (String) -> Unit, onOpenGuide: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.help_title)) },
                navigationIcon = {
                    IconButton(onBack) { Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back)) }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(onOpenGuide, Modifier.fillMaxWidth()) { Text(stringResource(R.string.help_guide)) }
            HelpCard(R.string.help_privacy_title, R.string.help_privacy)
            HelpCard(R.string.help_contacts_title, R.string.help_contacts)
            HelpCard(R.string.help_limits_title, R.string.help_limits)
            HelpCard(R.string.help_spoofing_title, R.string.help_spoofing)
            SectionTitle(stringResource(R.string.about_title))
            BorderedCard {
                Row(Modifier.padding(16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                    BrandMark(56.dp)
                    Column {
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                        Text(
                            stringResource(R.string.version_author, versionName),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Links.forEach { link ->
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                    LinkRow(link) { onOpenLink(link.url) }
                }
            }
        }
    }
}

// Reuses the launcher art; 1.5 trims the margin that adaptive icons keep around it (108 / 72 dp).
@Composable
fun BrandMark(size: Dp) = Image(
    painterResource(R.mipmap.ic_launcher_foreground), null,
    Modifier.size(size).clip(RoundedCornerShape(size / 4)).scale(1.5f),
)

@Composable
private fun BorderedCard(content: @Composable ColumnScope.() -> Unit) = OutlinedCard(
    Modifier.fillMaxWidth(),
    colors = CardDefaults.outlinedCardColors(MaterialTheme.colorScheme.surfaceContainerLowest),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    content = content,
)

@Composable
private fun HelpCard(title: Int, body: Int) = BorderedCard {
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(4.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
        Text(stringResource(body), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun LinkRow(link: Link, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
    Arrangement.spacedBy(14.dp), Alignment.CenterVertically,
) {
    Surface(Modifier.size(32.dp), RoundedCornerShape(8.dp), link.background, link.tint) {
        Icon(painterResource(link.icon), null, Modifier.padding(7.dp))
    }
    Text(stringResource(link.label), Modifier.weight(1f))
    Text("↗", color = MaterialTheme.colorScheme.onSurfaceVariant)
}
