package br.com.eleoterio.dota2heroacademy.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.HeroAbility
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.domain.model.HeroTalent
import br.com.eleoterio.dota2heroacademy.ui.components.AttrAgilityColor
import br.com.eleoterio.dota2heroacademy.ui.components.AttrIntelligenceColor
import br.com.eleoterio.dota2heroacademy.ui.components.AttrStrengthColor
import br.com.eleoterio.dota2heroacademy.ui.components.BackArrowIcon
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBottomNavBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonCardBorder
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonDarkCardBg
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonGradientButton
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonWinGreen
import br.com.eleoterio.dota2heroacademy.ui.components.HeartMiniIcon
import br.com.eleoterio.dota2heroacademy.ui.components.SampleHeroes
import br.com.eleoterio.dota2heroacademy.ui.components.ShareMiniIcon
import br.com.eleoterio.dota2heroacademy.ui.components.SparklineChart
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaSurface
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary

@Composable
fun HeroDetailScreen(
    heroName: String = "Invoker",
    onBack: () -> Unit = {},
    onOpenHistory: (String) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    profile: HeroProfile? = null
) {
    val hero = remember(heroName) { SampleHeroes.byName(heroName) }
    var selectedAbility by remember { mutableIntStateOf(3) }
    var isFavorite by remember { mutableStateOf(false) }
    val displayedStrength = profile?.strength?.takeIf { it > 0 } ?: hero.str
    val displayedAgility = profile?.agility?.takeIf { it > 0 } ?: hero.agi
    val displayedIntelligence = profile?.intelligence?.takeIf { it > 0 } ?: hero.intStat
    val displayedName = profile?.name ?: hero.name

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 1, onSelect = onNavigateTab) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DotaDeepNight)
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            // Banner do herói com gradiente suave para o fundo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                        .height(300.dp)
            ) {
                if (profile?.imageUrl?.isNotBlank() == true) {
                    AsyncImage(
                        model = profile.imageUrl,
                        contentDescription = displayedName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Image(
                        painter = painterResource(id = hero.bannerRes),
                        contentDescription = displayedName,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.45f),
                                0.45f to Color.Transparent,
                                1.0f to DotaDeepNight
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(DotaSurface.copy(alpha = 0.92f))
                            .border(
                                1.dp,
                                hero.attribute.color.copy(alpha = 0.6f),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(hero.attribute.color)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            hero.attribute.label.uppercase(),
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold,
                            color = DotaTextPrimary
                        )
                    }
                    Spacer(Modifier.height(7.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                displayedName,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp
                                ),
                                color = DotaTextPrimary,
                                maxLines = 1
                            )
                            Text(
                                profile?.roles?.joinToString(" • ")?.takeIf(String::isNotBlank) ?: hero.title,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = DotaTextPrimary.copy(alpha = 0.82f),
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            MiniStatChip("Força", displayedStrength.toString(), AttrStrengthColor)
                            MiniStatChip("Agilidade", displayedAgility.toString(), AttrAgilityColor)
                            MiniStatChip("Intelig.", displayedIntelligence.toString(), AttrIntelligenceColor)
                        }
                    }
                }
                // Barra superior sobre o banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        BackArrowIcon(DotaTextPrimary, Modifier.size(20.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ShareMiniIcon(DotaTextPrimary, Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .clickable { isFavorite = !isFavorite },
                        contentAlignment = Alignment.Center
                    ) {
                        HeartMiniIcon(filled = isFavorite, tint = DotaTextPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                Spacer(Modifier.height(18.dp))

                // Atributos com barras
                Text(
                    "Atributos",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DotaTextPrimary
                )
                Spacer(Modifier.height(10.dp))
                AttributeBarRow("Força", displayedStrength, 32f, AttrStrengthColor)
                Spacer(Modifier.height(10.dp))
                AttributeBarRow("Agilidade", displayedAgility, 32f, AttrAgilityColor)
                Spacer(Modifier.height(10.dp))
                AttributeBarRow("Inteligência", displayedIntelligence, 32f, AttrIntelligenceColor, highlightDot = DotaGold)

                Spacer(Modifier.height(22.dp))

                OfficialAbilitiesSection(profile)

                Spacer(Modifier.height(22.dp))

                // Estatísticas do meta
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(3.dp).height(16.dp).background(DotaCrimson, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Estatísticas do meta",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DotaTextPrimary
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (profile != null) "OpenDota • partidas públicas" else "Dados demonstrativos",
                        fontSize = 11.sp,
                        color = DotaTextSecondary
                    )
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CrimsonDarkCardBg)
                            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text("Taxa de vitória", fontSize = 10.sp, color = DotaTextSecondary, maxLines = 1)
                        Text(
                            profile?.publicWinRate?.let { String.format(java.util.Locale.ROOT, "%.1f%%", it * 100f) }
                                ?: hero.winRate,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CrimsonWinGreen
                        )
                        Spacer(Modifier.height(4.dp))
                        SparklineChart(
                            values = listOf(0.45f, 0.50f, 0.48f, 0.55f, 0.52f, 0.60f, 0.64f),
                            color = CrimsonWinGreen,
                            modifier = Modifier.fillMaxWidth().height(18.dp)
                        )
                    }
                    MetaMiniBox("Picks pro", profile?.professionalPicks?.toString() ?: "—", DotaGold, Modifier.weight(0.95f))
                    MetaMiniBox("Bans pro", profile?.professionalBans?.toString() ?: "—", AttrStrengthColor, Modifier.weight(0.95f))
                    MetaMiniBox("Picks pub.", profile?.publicPicks?.toString() ?: "—", DotaTextPrimary, Modifier.weight(0.85f))
                }

                Spacer(Modifier.height(18.dp))

                CrimsonGradientButton(
                    text = "Ver guia completo",
                    onClick = { onOpenHistory(displayedName) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun OfficialAbilitiesSection(profile: HeroProfile?) {
    Column {
        Text(
            "Habilidades e passivas",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = DotaTextPrimary
        )
        Spacer(Modifier.height(10.dp))
        val abilities = profile?.abilities.orEmpty()
        if (abilities.isEmpty()) {
            Text(
                "Habilidades oficiais indisponíveis no momento. Os dados demonstrativos não são usados como nomes de habilidades.",
                color = DotaTextSecondary,
                fontSize = 12.sp
            )
        } else {
            abilities.forEach { ability ->
                OfficialAbilityCard(ability)
                Spacer(Modifier.height(8.dp))
            }
        }
        Text(
            "Árvore de talentos",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = DotaTextPrimary,
            modifier = Modifier.padding(top = 10.dp)
        )
        Spacer(Modifier.height(8.dp))
        val talents = profile?.talents.orEmpty()
        if (talents.isEmpty()) {
            Text("Talentos oficiais indisponíveis no momento.", color = DotaTextSecondary, fontSize = 12.sp)
        } else {
            talents.groupBy(HeroTalent::level).toSortedMap().forEach { (level, options) ->
                Text("Nível $level", color = DotaGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                options.forEach { talent ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = talent.imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(30.dp).clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(talent.name, color = DotaTextPrimary, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }
    }
}

@Composable
private fun OfficialAbilityCard(ability: HeroAbility) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CrimsonDarkCardBg)
            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ability.imageUrl,
                contentDescription = ability.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(ability.name, color = DotaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    if (ability.behavior.contains("Passive", ignoreCase = true)) "Passiva oficial" else "Habilidade oficial",
                    color = DotaGold,
                    fontSize = 10.sp
                )
            }
            Text("Mana ${ability.manaCost.ifBlank { "—" }}", color = DotaTextSecondary, fontSize = 9.sp)
            Spacer(Modifier.width(8.dp))
            Text("CD ${ability.cooldown.ifBlank { "—" }}", color = DotaTextSecondary, fontSize = 9.sp)
        }
        if (ability.description.isNotBlank()) {
            Text(ability.description, color = DotaTextSecondary, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
        }
        ability.levelValues.forEach { value ->
            Text(value, color = DotaGold.copy(alpha = 0.9f), fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

@Composable
private fun MiniStatChip(label: String, value: String, accent: Color) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF1A151B))
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, fontSize = 8.sp, color = DotaTextSecondary, maxLines = 1)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
    }
}

@Composable
private fun AttributeBarRow(
    label: String,
    value: Int,
    maxValue: Float,
    color: Color,
    highlightDot: Color? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = DotaTextSecondary, modifier = Modifier.width(86.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF23262E))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value / maxValue).coerceIn(0.1f, 1f))
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
            if (highlightDot != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 110.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(highlightDot)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(value.toString(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DotaTextPrimary, modifier = Modifier.width(24.dp))
    }
}

@Composable
private fun MetaMiniBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CrimsonDarkCardBg)
            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 10.sp, color = DotaTextSecondary, maxLines = 1)
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Box(
            Modifier
                .fillMaxWidth(0.65f)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color.copy(alpha = 0.7f))
        )
    }
}
