package br.com.eleoterio.dota2heroacademy.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.ProPlayer
import br.com.eleoterio.dota2heroacademy.domain.model.ProTeam
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBackdrop
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBottomNavBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBrandTopBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonButtonGradient
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonCardBorder
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonDarkCardBg
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonWinGreen
import br.com.eleoterio.dota2heroacademy.ui.components.SampleHeroes
import br.com.eleoterio.dota2heroacademy.ui.components.SearchIcon
import br.com.eleoterio.dota2heroacademy.ui.components.TrophyMiniIcon
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaSurface
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary

private data class ProTeamData(
    val name: String,
    val region: String,
    val rank: String,
    val roster: String,
    val winRate: String,
    val accent: Color,
    val letter: String,
    val matchesLabel: String,
    val logoUrl: String,
    val players: List<ProPlayer>
)

@Composable
fun TeamsScreen(
    onOpenBuilder: () -> Unit = {},
    onHeroClick: (String) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    liveTeams: List<ProTeam> = emptyList(),
    proPlayers: List<ProPlayer> = emptyList()
) {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedRegion by rememberSaveable { mutableStateOf("Todos") }
    var selectedTeamName by rememberSaveable { mutableStateOf("Team Spirit") }
    val normalizedSearch = remember(search) { normalizeSearch(search) }

    val regions = if (liveTeams.isEmpty()) listOf("Todos") else listOf("Todos", "Não informado")
    val teams = remember(liveTeams, proPlayers) {
        liveTeams.sortedByDescending(ProTeam::rating).mapIndexed { index, team ->
            val roster = proPlayers.filter { it.teamId == team.id || (it.teamId == null && it.teamName == team.name) }
            val total = team.wins + team.losses
            val winRate = if (total > 0) "${team.wins * 100 / total}%" else "—"
            ProTeamData(
                name = team.name.ifBlank { team.tag.ifBlank { "Team ${team.id}" } },
                region = "Não informado",
                rank = "#${index + 1}",
                roster = roster.joinToString(" • ") { it.name }.ifBlank { "Elenco não informado pela API" },
                winRate = winRate,
                accent = listOf(Color(0xFF9EA5B4), DotaGold, Color(0xFF42C767), Color(0xFF7BA4D9))[index % 4],
                letter = team.tag.ifBlank { team.name.take(2) },
                matchesLabel = "${team.wins} vitórias • ${team.losses} derrotas",
                logoUrl = team.logoUrl,
                players = roster
            )
        }.ifEmpty {
            listOf(
                ProTeamData("Team Spirit", "—", "#—", "Dados não disponíveis", "—", Color(0xFF9EA5B4), "TS", "Exemplo visual", "", emptyList()),
                ProTeamData("Gaimin Gladiators", "—", "#—", "Dados não disponíveis", "—", DotaGold, "G", "Exemplo visual", "", emptyList()),
                ProTeamData("Team Falcons", "—", "#—", "Dados não disponíveis", "—", Color(0xFF42C767), "TF", "Exemplo visual", "", emptyList()),
                ProTeamData("Tundra Esports", "—", "#—", "Dados não disponíveis", "—", Color(0xFF7BA4D9), "T", "Exemplo visual", "", emptyList())
            )
        }
    }

    val filteredTeams = remember(teams, selectedRegion, normalizedSearch) {
        teams.filter {
            (selectedRegion == "Todos" || it.region.equals(selectedRegion, ignoreCase = true)) &&
                (normalizedSearch.isBlank() ||
                    normalizeSearch(it.name).contains(normalizedSearch) ||
                    normalizeSearch(it.roster).contains(normalizedSearch))
        }
    }

    val activeTeam = teams.firstOrNull { it.name == selectedTeamName } ?: teams.first()

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 2, onSelect = onNavigateTab) }
    ) { innerPadding ->
        CrimsonBackdrop(flamesAlpha = 0.12f) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item { CrimsonBrandTopBar() }

                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        "Times e Pros",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp
                        ),
                        color = DotaTextPrimary
                    )
                    Text(
                        if (liveTeams.isEmpty()) "Sem dados de times no momento" else "Dados de times e jogadores • OpenDota",
                        fontSize = 13.sp,
                        color = DotaTextSecondary
                    )

                    Spacer(Modifier.height(14.dp))

                    // Busca
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF14171D))
                            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SearchIcon(DotaTextSecondary, Modifier.size(16.dp))
                        Spacer(Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (search.isEmpty()) Text("Buscar time ou jogador...", color = DotaTextSecondary, fontSize = 13.sp)
                            BasicTextField(
                                value = search,
                                onValueChange = { search = it },
                                singleLine = true,
                                textStyle = TextStyle(color = DotaTextPrimary, fontSize = 13.sp),
                                cursorBrush = SolidColor(DotaCrimson),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Chips de região
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        regions.forEach { region ->
                            val isSelected = selectedRegion == region
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) CrimsonButtonGradient
                                        else Brush.horizontalGradient(listOf(DotaSurface, DotaSurface))
                                    )
                                    .border(1.dp, if (isSelected) DotaGold.copy(alpha = 0.45f) else CrimsonCardBorder, RoundedCornerShape(16.dp))
                                    .clickable { selectedRegion = region }
                                    .padding(horizontal = 11.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    region,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else DotaTextSecondary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CrimsonButtonGradient)
                            .border(1.dp, DotaGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenBuilder)
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Abrir Montador de Times  ›",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DotaTextPrimary
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Times em destaque",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DotaTextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Text("Ver todos  ›", fontSize = 12.sp, color = DotaTextSecondary)
                    }

                    Spacer(Modifier.height(10.dp))
                    }
                }

                items(filteredTeams, key = ProTeamData::name) { team ->
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        val isActive = team.name == activeTeam.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isActive) Brush.horizontalGradient(listOf(Color(0xFF23181E), CrimsonDarkCardBg))
                                    else Brush.horizontalGradient(listOf(CrimsonDarkCardBg, CrimsonDarkCardBg))
                                )
                                .border(
                                    1.dp,
                                    if (isActive) DotaGold.copy(alpha = 0.55f) else CrimsonCardBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedTeamName = team.name }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TeamCrest(team.letter, team.accent, Modifier.size(40.dp), team.logoUrl)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(team.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DotaTextPrimary)
                                Text("${team.region} • ${team.rank}", fontSize = 11.sp, color = DotaGold)
                                Text(team.roster, fontSize = 10.sp, color = DotaTextSecondary, maxLines = 1)
                            }
                            if (liveTeams.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CrimsonWinGreen.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${team.winRate} TV", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CrimsonWinGreen)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            TrophyMiniIcon(DotaGold, Modifier.size(16.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }

                if (filteredTeams.isEmpty()) {
                    item {
                        Text(
                            "Nenhum time ou jogador encontrado.",
                            color = DotaTextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Spacer(Modifier.height(10.dp))

                    // Pool de heróis mais jogados do time selecionado
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF281214), CrimsonDarkCardBg)))
                            .border(1.dp, DotaCrimson.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TeamCrest(activeTeam.letter, activeTeam.accent, Modifier.size(34.dp), activeTeam.logoUrl)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(activeTeam.name, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = DotaTextPrimary)
                                Text(
                                    if (activeTeam.players.isEmpty()) "Pool de heróis indisponível" else "Jogadores profissionais",
                                    fontSize = 11.sp,
                                    color = DotaTextSecondary
                                )
                                Text(activeTeam.matchesLabel, fontSize = 10.sp, color = DotaGold)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        if (activeTeam.players.isEmpty()) {
                            Text(
                                "A API pública de times não fornece região nem pool de heróis por equipe; esses dados não são inventados.",
                                fontSize = 11.sp,
                                color = DotaTextSecondary
                            )
                        } else {
                            activeTeam.players.take(8).forEach { player ->
                                Text(
                                    "${player.name}  ${player.teamTag.ifBlank { "" }}",
                                    fontSize = 11.sp,
                                    color = DotaTextPrimary,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                            }
                        }

                    }

                    Spacer(Modifier.height(18.dp))
                    }
                }
            }
        }
    }
}

private fun normalizeSearch(value: String): String =
    java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(java.util.Locale.ROOT)

@Composable
private fun TeamCrest(letter: String, accent: Color, modifier: Modifier = Modifier, logoUrl: String = "") {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (logoUrl.isNotBlank()) {
            AsyncImage(
                model = logoUrl,
                contentDescription = letter,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width; val h = size.height
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.06f)
                    lineTo(w * 0.90f, h * 0.22f)
                    lineTo(w * 0.84f, h * 0.66f)
                    lineTo(w * 0.50f, h * 0.94f)
                    lineTo(w * 0.16f, h * 0.66f)
                    lineTo(w * 0.10f, h * 0.22f)
                    close()
                }
                drawPath(shield, Color(0xFF1A1D24))
                drawPath(shield, accent, style = Stroke(width = 3f))
            }
            Text(letter, fontSize = if (letter.length == 1) 14.sp else 11.sp, fontWeight = FontWeight.ExtraBold, color = accent)
        }
    }
}
