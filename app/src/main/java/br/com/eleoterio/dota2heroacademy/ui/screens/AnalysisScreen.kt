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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.DotaSnapshot
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBackdrop
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBottomNavBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBrandTopBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonCardBorder
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonDarkCardBg
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonWinGreen
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaSurface
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary

private data class MatchupLine(
    val heroA: HeroProfile,
    val heroB: HeroProfile,
    val rateForA: Float?,
    val games: Int
)

@Composable
fun AnalysisScreen(
    onBackToBuilder: () -> Unit = {},
    onHeroClick: (String) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    teamAIds: List<Int> = emptyList(),
    teamBIds: List<Int> = emptyList(),
    heroes: List<HeroProfile> = emptyList(),
    matchups: Map<Int, List<HeroMatchup>> = emptyMap()
) {
    val profiles = remember(heroes) { heroes.associateBy(HeroProfile::id) }
    val teamA = teamAIds.mapNotNull(profiles::get)
    val teamB = teamBIds.mapNotNull(profiles::get)
    val matchupLines = remember(teamA, teamB, matchups) {
        teamA.zip(teamB).map { (heroA, heroB) ->
            val direct = matchups[heroA.id]?.firstOrNull { it.heroId == heroB.id }
            val reverse = matchups[heroB.id]?.firstOrNull { it.heroId == heroA.id }
            val rate = when {
                direct != null && direct.games > 0 -> direct.winRate
                reverse != null && reverse.games > 0 -> 1f - reverse.winRate
                else -> null
            }
            MatchupLine(heroA, heroB, rate, direct?.games ?: reverse?.games ?: 0)
        }
    }
    val measuredLines = matchupLines.filter { it.rateForA != null }
    val totalSample = measuredLines.sumOf(MatchupLine::games)
    val averageA = measuredLines.mapNotNull(MatchupLine::rateForA).average().toFloatOrNull()
    val suggestionHeroes = heroes.asSequence()
        .filterNot { it.id in teamAIds || it.id in teamBIds }
        .sortedByDescending { it.professionalPicks + it.professionalBans }
        .take(3)
        .toList()

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 3, onSelect = onNavigateTab) }
    ) { innerPadding ->
        CrimsonBackdrop(flamesAlpha = 0.12f) {
            Column(
                modifier = Modifier.fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
            ) {
                CrimsonBrandTopBar()
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        "Análise e Sugestões",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, fontSize = 26.sp),
                        color = DotaTextPrimary
                    )
                    Text("Dados reais do confronto selecionado", fontSize = 12.sp, color = DotaTextSecondary)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(CrimsonDarkCardBg).border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
                            .clickable(onClick = onBackToBuilder).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TeamSummary("Time A", teamA, DotaCrimson, onHeroClick, Modifier.weight(1f))
                        Text("VS", color = DotaGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                        TeamSummary("Time B", teamB, Color(0xFF4CA7FF), onHeroClick, Modifier.weight(1f))
                    }

                    Spacer(Modifier.height(16.dp))
                    Text("Counters frente a frente", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DotaTextPrimary)
                    Spacer(Modifier.height(8.dp))
                    if (matchupLines.isEmpty()) {
                        EmptyDataCard(
                            if (teamA.isEmpty() || teamB.isEmpty()) {
                                "Monte os dois times com heróis no Montador para analisar o confronto."
                            } else {
                                "Selecione heróis nos dois lados para comparar as posições."
                            }
                        )
                    } else {
                        matchupLines.forEach { line ->
                            MatchupCard(line, onHeroClick)
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Herói mais efetivo", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DotaTextPrimary)
                    Spacer(Modifier.height(8.dp))
                    val leading = when {
                        averageA == null -> null
                        averageA >= 0.5f -> teamA.firstOrNull()
                        else -> teamB.firstOrNull()
                    }
                    if (leading == null) {
                        EmptyDataCard("Sem amostra de matchup carregada; não há base para apontar um herói mais efetivo.")
                    } else {
                        HeroHighlight(leading, averageA, totalSample, onHeroClick)
                    }

                    Spacer(Modifier.height(14.dp))
                    Text("Sugestões de pick", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DotaTextPrimary)
                    Text(
                        "Ordenadas por picks e bans profissionais reportados; não são counters sem dados de matchup.",
                        fontSize = 10.sp,
                        color = DotaTextSecondary,
                        modifier = Modifier.padding(top = 3.dp, bottom = 8.dp)
                    )
                    if (suggestionHeroes.isEmpty()) {
                        EmptyDataCard("Sugestões indisponíveis até carregar o catálogo OpenDota.")
                    } else {
                        suggestionHeroes.forEach { hero ->
                            SuggestionRow(hero, onHeroClick)
                            Spacer(Modifier.height(7.dp))
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF101319)).border(1.dp, CrimsonCardBorder, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text("Como calculamos", color = DotaGold, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "Counters usam o endpoint público de confrontos do OpenDota e os jogos disponíveis para cada par selecionado. Amostra consultada: $totalSample jogos em ${measuredLines.size} pares.",
                            color = DotaTextSecondary,
                            fontSize = 10.sp
                        )
                        Text(
                            "A API não informa o recorte temporal nem o patch desta amostra. O resultado descreve dados históricos observados e não garante resultados de partidas.",
                            color = DotaTextSecondary,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(10.dp))
                            .background(DotaSurface).border(1.dp, CrimsonCardBorder, RoundedCornerShape(10.dp))
                            .clickable(onClick = onBackToBuilder),
                        contentAlignment = Alignment.Center
                    ) { Text("Voltar ao montador", color = DotaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun TeamSummary(
    label: String,
    heroes: List<HeroProfile>,
    accent: Color,
    onHeroClick: (String) -> Unit,
    modifier: Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.padding(top = 4.dp)) {
            heroes.take(5).forEach { hero ->
                AsyncImage(
                    model = hero.imageUrl,
                    contentDescription = hero.name,
                    modifier = Modifier.size(27.dp).clip(RoundedCornerShape(5.dp)).clickable { onHeroClick(hero.name) }
                )
            }
        }
        if (heroes.isEmpty()) Text("Vazio", color = DotaTextSecondary, fontSize = 9.sp)
    }
}

@Composable
private fun MatchupCard(line: MatchupLine, onHeroClick: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(CrimsonDarkCardBg).border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 9.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = line.heroA.imageUrl,
            contentDescription = line.heroA.name,
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(7.dp)).clickable { onHeroClick(line.heroA.name) }
        )
        Spacer(Modifier.width(7.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(line.heroA.name, color = DotaTextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text("Posição vs ${line.heroB.name}", color = DotaTextSecondary, fontSize = 9.sp, maxLines = 1)
        }
        Text("vs", color = DotaGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(7.dp))
        AsyncImage(
            model = line.heroB.imageUrl,
            contentDescription = line.heroB.name,
            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(7.dp)).clickable { onHeroClick(line.heroB.name) }
        )
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                line.rateForA?.let { String.format(java.util.Locale.ROOT, "%.1f%%", it * 100f) } ?: "Sem dados",
                color = line.rateForA?.let { if (it >= 0.5f) CrimsonWinGreen else Color(0xFFFF8278) } ?: DotaTextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text("${line.games} jogos", color = DotaTextSecondary, fontSize = 8.sp)
        }
    }
}

@Composable
private fun HeroHighlight(hero: HeroProfile, rate: Float?, sample: Int, onHeroClick: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp))
            .background(CrimsonDarkCardBg).border(1.dp, DotaGold.copy(alpha = 0.45f), RoundedCornerShape(13.dp))
            .clickable { onHeroClick(hero.name) }.padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(model = hero.imageUrl, contentDescription = hero.name, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)))
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(hero.name, color = DotaTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            Text("Amostra de confronto", color = DotaTextSecondary, fontSize = 9.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(rate?.let { String.format(java.util.Locale.ROOT, "%.1f%%", it * 100f) } ?: "—", color = CrimsonWinGreen, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("$sample jogos", color = DotaTextSecondary, fontSize = 9.sp)
        }
    }
}

@Composable
private fun SuggestionRow(hero: HeroProfile, onHeroClick: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp))
            .background(CrimsonDarkCardBg).border(1.dp, CrimsonCardBorder, RoundedCornerShape(11.dp))
            .clickable { onHeroClick(hero.name) }.padding(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(model = hero.imageUrl, contentDescription = hero.name, modifier = Modifier.size(37.dp).clip(RoundedCornerShape(6.dp)))
        Spacer(Modifier.width(9.dp))
        Text(hero.name, modifier = Modifier.weight(1f), color = DotaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        Text("${hero.professionalPicks} picks • ${hero.professionalBans} bans", color = DotaTextSecondary, fontSize = 9.sp)
    }
}

@Composable
private fun EmptyDataCard(message: String) {
    Box(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .background(CrimsonDarkCardBg).border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) { Text(message, color = DotaTextSecondary, fontSize = 11.sp) }
}

private fun Double.toFloatOrNull(): Float? = if (isFinite()) toFloat() else null
