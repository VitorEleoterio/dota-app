package br.com.eleoterio.dota2heroacademy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.domain.model.LocalizedHeroContent
import br.com.eleoterio.dota2heroacademy.ui.components.BackArrowIcon
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBackdrop
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBottomNavBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonCardBorder
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonDarkCardBg
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary

private data class LoreMention(
    val hero: HeroProfile,
    val sentence: String
)

@Composable
fun HistoryScreen(
    heroName: String,
    onBack: () -> Unit,
    onSelectHero: (String) -> Unit,
    onNavigateTab: (Int) -> Unit,
    profile: HeroProfile?,
    heroes: List<HeroProfile>,
    localizedContent: LocalizedHeroContent?,
    isLoading: Boolean,
    errorMessage: String?
) {
    val displayedName = profile?.name ?: heroName
    val uriHandler = LocalUriHandler.current
    val lore = localizedContent?.lore.orEmpty()
    val mentions = remember(localizedContent, profile, heroes) {
        if (localizedContent == null || profile == null) emptyList()
        else findLoreMentions(lore, profile, heroes)
    }
    var sourceExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 1, onSelect = onNavigateTab) }
    ) { innerPadding ->
        CrimsonBackdrop(flamesAlpha = 0.08f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(230.dp)) {
                    if (profile?.imageUrl?.isNotBlank() == true) {
                        AsyncImage(
                            model = profile.imageUrl,
                            contentDescription = displayedName,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.5f),
                                0.55f to Color.Transparent,
                                1f to DotaDeepNight
                            )
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(38.dp).clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center
                        ) {
                            BackArrowIcon(DotaTextPrimary, Modifier.size(20.dp))
                        }
                        Text(
                            "História e relações",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DotaTextPrimary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(Modifier.width(38.dp))
                    }
                    Text(
                        displayedName,
                        modifier = Modifier.align(Alignment.BottomStart).padding(20.dp),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = DotaTextPrimary
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("História oficial", color = DotaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    when {
                        lore.isNotBlank() -> Text(
                            lore,
                            color = DotaTextPrimary.copy(alpha = 0.92f),
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp)
                        )
                        isLoading -> Text(
                            "Carregando a biografia oficial em português brasileiro…",
                            color = DotaTextSecondary,
                            fontSize = 12.sp
                        )
                        else -> Text(
                            errorMessage ?: "A biografia oficial em português não está disponível no momento. Nenhuma tradução automática ou história inventada será exibida.",
                            color = DotaTextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { sourceExpanded = !sourceExpanded },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Fonte: Valve Dota 2 • português brasileiro", color = DotaGold, fontSize = 11.sp)
                        Spacer(Modifier.weight(1f))
                        Text(if (sourceExpanded) "−" else "+", color = DotaGold)
                    }
                    if (sourceExpanded && localizedContent != null) {
                        Text(
                            localizedContent.sourceUrl,
                            color = DotaTextSecondary,
                            fontSize = 9.sp,
                            modifier = Modifier.clickable { uriHandler.openUri(localizedContent.sourceUrl) }
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Menções explícitas na história",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = DotaTextPrimary
                    )
                    Text(
                        "O grafo mostra apenas heróis nomeados no texto oficial. Menção não significa parentesco, rivalidade ou aliança.",
                        color = DotaTextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    if (mentions.isEmpty()) {
                        Text(
                            if (localizedContent == null) {
                                "As relações não podem ser inferidas sem a biografia oficial em português."
                            } else {
                                "A biografia não menciona explicitamente outros heróis pelo nome."
                            },
                            color = DotaTextSecondary,
                            fontSize = 12.sp
                        )
                    } else {
                        LoreGraphCenter(profile)
                        mentions.forEach { mention ->
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(CrimsonDarkCardBg)
                                    .border(1.dp, CrimsonCardBorder, RoundedCornerShape(13.dp))
                                    .clickable { onSelectHero(mention.hero.name) }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = mention.hero.imageUrl,
                                    contentDescription = mention.hero.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        mention.hero.name,
                                        color = DotaGold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        mention.sentence,
                                        color = DotaTextSecondary,
                                        fontSize = 10.sp,
                                        lineHeight = 14.sp
                                    )
                                    Text("Tocar para recentralizar", color = DotaTextPrimary, fontSize = 9.sp)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun LoreGraphCenter(profile: HeroProfile?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(66.dp).clip(CircleShape).border(2.dp, DotaGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (profile?.imageUrl?.isNotBlank() == true) {
                AsyncImage(
                    model = profile.imageUrl,
                    contentDescription = profile.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(profile?.name.orEmpty(), color = DotaGold, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Text("↔", color = DotaTextSecondary)
        Spacer(Modifier.width(8.dp))
        Text("menções na lore", color = DotaTextSecondary, fontSize = 11.sp)
    }
}

private fun findLoreMentions(
    lore: String,
    currentHero: HeroProfile,
    heroes: List<HeroProfile>
): List<LoreMention> {
    val sentences = lore.split(Regex("(?<=[.!?])\\s+")).filter(String::isNotBlank)
    return heroes.asSequence()
        .filterNot { it.id == currentHero.id }
        .mapNotNull { candidate ->
            val name = normalizeLore(candidate.name).trim()
            if (name.isBlank()) return@mapNotNull null
            val namePattern = Regex(
                "(?<![\\p{L}\\p{N}])${Regex.escape(name)}(?![\\p{L}\\p{N}])",
                RegexOption.IGNORE_CASE
            )
            val sentence = sentences.firstOrNull { namePattern.containsMatchIn(normalizeLore(it)) }
                ?: return@mapNotNull null
            LoreMention(candidate, sentence.trim())
        }
        .take(12)
        .toList()
}

private fun normalizeLore(value: String): String =
    java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
