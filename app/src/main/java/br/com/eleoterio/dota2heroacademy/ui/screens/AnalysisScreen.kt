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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.DotaItem
import br.com.eleoterio.dota2heroacademy.domain.model.DraftHeroData
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.domain.model.SavedTeamDraft
import br.com.eleoterio.dota2heroacademy.domain.usecase.DraftSelection
import br.com.eleoterio.dota2heroacademy.domain.usecase.EstimateDraftUseCase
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

private data class AnalysisItemPicker(
    val teamIndex: Int,
    val heroIndex: Int,
    val itemSlot: Int? = null,
    val neutral: Boolean = false
)

private data class PickSuggestion(
    val hero: HeroProfile,
    val winRate: Float?,
    val games: Int,
    val reason: String
)

@Composable
fun AnalysisScreen(
    onBackToBuilder: () -> Unit = {},
    onHeroClick: (String) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    teamAIds: List<Int> = emptyList(),
    teamBIds: List<Int> = emptyList(),
    currentDraft: SavedTeamDraft? = null,
    onDraftChanged: (SavedTeamDraft) -> Unit = {},
    heroes: List<HeroProfile> = emptyList(),
    matchups: Map<Int, List<HeroMatchup>> = emptyMap(),
    items: List<DotaItem> = emptyList()
) {
    val profiles = remember(heroes) { heroes.associateBy(HeroProfile::id) }
    val startingDraft = remember(currentDraft, teamAIds, teamBIds) {
        val isCurrent = currentDraft != null &&
            currentDraft.teamA.mapNotNull(DraftHeroData::heroId) == teamAIds &&
            currentDraft.teamB.mapNotNull(DraftHeroData::heroId) == teamBIds
        currentDraft?.takeIf { isCurrent } ?: SavedTeamDraft(
            id = "analysis-current",
            name = "Montagem atual",
            teamA = teamAIds.map { DraftHeroData(heroId = it) },
            teamB = teamBIds.map { DraftHeroData(heroId = it) },
            savedAtMillis = System.currentTimeMillis()
        )
    }
    var draft by remember(startingDraft) { mutableStateOf(startingDraft) }
    var itemPicker by remember { mutableStateOf<AnalysisItemPicker?>(null) }
    var itemQuery by remember { mutableStateOf("") }
    val itemMap = remember(items) { items.associateBy(DotaItem::id) }
    val estimateUseCase = remember { EstimateDraftUseCase() }
    val selectionsA = draft.teamA.map(DraftHeroData::toDraftSelection)
    val selectionsB = draft.teamB.map(DraftHeroData::toDraftSelection)
    val estimate = remember(selectionsA, selectionsB, heroes, items, matchups) {
        estimateUseCase(selectionsA, selectionsB, profiles, itemMap, matchups)
    }
    val teamA = draft.teamA.mapNotNull { it.heroId?.let(profiles::get) }
    val teamB = draft.teamB.mapNotNull { it.heroId?.let(profiles::get) }

    fun applyItem(request: AnalysisItemPicker, item: DotaItem?) {
        val source = if (request.teamIndex == 0) draft.teamA else draft.teamB
        if (request.heroIndex !in source.indices) return
        val updatedSlots = source.toMutableList()
        val slot = updatedSlots[request.heroIndex]
        updatedSlots[request.heroIndex] = when {
            request.neutral -> slot.copy(neutralItemId = item?.id)
            request.itemSlot != null -> {
                val fixedSlots = slot.itemIds.take(6).toMutableList()
                while (fixedSlots.size < 6) fixedSlots += null
                fixedSlots[request.itemSlot] = item?.id
                slot.copy(itemIds = fixedSlots)
            }
            else -> slot
        }
        val updatedDraft = if (request.teamIndex == 0) {
            draft.copy(teamA = updatedSlots)
        } else {
            draft.copy(teamB = updatedSlots)
        }
        draft = updatedDraft
        onDraftChanged(updatedDraft.copy(savedAtMillis = System.currentTimeMillis()))
    }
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
    fun suggestionsFor(enemyIds: List<Int>): List<PickSuggestion> =
        heroes.asSequence()
            .filterNot { it.id in teamAIds || it.id in teamBIds }
            .map { candidate ->
                val evidence = enemyIds.mapNotNull { enemyId ->
                    val direct = matchups[candidate.id]?.firstOrNull { it.heroId == enemyId }
                    val reverse = matchups[enemyId]?.firstOrNull { it.heroId == candidate.id }
                    when {
                        direct != null && direct.games > 0 -> direct.winRate to direct.games
                        reverse != null && reverse.games > 0 -> (1f - reverse.winRate) to reverse.games
                        else -> null
                    }
                }
                val rate = evidence.map { it.first }.average().toFloatOrNull()
                val games = evidence.sumOf { it.second }
                PickSuggestion(
                    hero = candidate,
                    winRate = rate,
                    games = games,
                    reason = if (rate != null) {
                        "${String.format(java.util.Locale.ROOT, "%.1f", rate * 100f).replace('.', ',')}% observado contra ${evidence.size} heróis • $games jogos."
                    } else {
                        "Sem amostra direta; ordenado por escolhas e banimentos profissionais."
                    }
                )
            }
            .sortedWith(
                compareByDescending<PickSuggestion> { it.winRate ?: -1f }
                    .thenByDescending { it.hero.professionalPicks + it.hero.professionalBans }
            )
            .take(3)
            .toList()
    val (teamASuggestions, teamBSuggestions) = remember(heroes, teamAIds, teamBIds, matchups) {
        suggestionsFor(teamBIds) to suggestionsFor(teamAIds)
    }

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 2, onSelect = onNavigateTab) }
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

                    Spacer(Modifier.height(12.dp))
                    ProbabilitySummary(estimate.teamA)
                    Text(
                        "A probabilidade responde a cada troca de item. Estimativa heurística, sem garantia.",
                        fontSize = 10.sp,
                        color = DotaTextSecondary,
                        modifier = Modifier.padding(top = 5.dp)
                    )

                    Spacer(Modifier.height(14.dp))
                    Text("Itens equipados na análise", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DotaTextPrimary)
                    Text("Toque em um espaço para equipar, trocar ou remover. Cada herói tem seis itens e um neutro.", color = DotaTextSecondary, fontSize = 10.sp)
                    listOf(0 to draft.teamA, 1 to draft.teamB).forEach { (teamIndex, slots) ->
                        Text(
                            if (teamIndex == 0) "TIME A" else "TIME B",
                            color = if (teamIndex == 0) DotaCrimson else Color(0xFF4CA7FF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                        slots.forEachIndexed { heroIndex, slot ->
                            val hero = slot.heroId?.let(profiles::get) ?: return@forEachIndexed
                            AnalysisItemRow(
                                hero = hero,
                                slot = slot,
                                items = itemMap,
                                teamIndex = teamIndex,
                                heroIndex = heroIndex,
                                onSelect = { request ->
                                    itemQuery = ""
                                    itemPicker = request
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text("Confrontos diretos", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DotaTextPrimary)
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
                        HeroHighlight(
                            leading,
                            averageA,
                            totalSample,
                            "Vantagem observada na média dos confrontos selecionados; não mede o impacto isolado deste herói.",
                            onHeroClick
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Text("Sugestões de pick", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DotaTextPrimary)
                    Text(
                        "Ordenadas por confrontos disponíveis; sem amostra direta, usamos popularidade profissional como critério secundário.",
                        fontSize = 10.sp,
                        color = DotaTextSecondary,
                        modifier = Modifier.padding(top = 3.dp, bottom = 8.dp)
                    )
                    listOf("Para o Time A" to teamASuggestions, "Para o Time B" to teamBSuggestions).forEach { (label, suggestions) ->
                        Text(label, color = DotaGold, fontWeight = FontWeight.Bold, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp, bottom = 4.dp))
                        if (suggestions.isEmpty()) {
                            EmptyDataCard("Sugestões indisponíveis até carregar o catálogo OpenDota.")
                        } else {
                            suggestions.forEach { suggestion ->
                                SuggestionRow(suggestion, onHeroClick)
                                Spacer(Modifier.height(7.dp))
                            }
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
                            "Os confrontos usam os dados públicos do OpenDota e os jogos disponíveis para cada par selecionado. Amostra consultada: $totalSample jogos em ${measuredLines.size} pares.",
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

            itemPicker?.let { request ->
                val query = normalizeItemQuery(itemQuery)
                val choices = items.asSequence()
                    .filter { it.isNeutral == request.neutral }
                    .filter { query.isBlank() || normalizeItemQuery(it.name).contains(query) }
                    .sortedBy(DotaItem::name)
                    .toList()
                AlertDialog(
                    onDismissRequest = { itemPicker = null },
                    title = { Text(if (request.neutral) "Escolher item neutro" else "Escolher item", color = DotaTextPrimary) },
                    text = {
                        Column {
                            BasicTextField(
                                value = itemQuery,
                                onValueChange = { itemQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(color = DotaTextPrimary, fontSize = 14.sp),
                                cursorBrush = SolidColor(DotaCrimson),
                                modifier = Modifier.fillMaxWidth()
                                    .background(DotaDeepNight, RoundedCornerShape(8.dp))
                                    .padding(10.dp),
                                decorationBox = { inner ->
                                    Box {
                                        if (itemQuery.isBlank()) Text("Buscar item...", color = DotaTextSecondary)
                                        inner()
                                    }
                                }
                            )
                            androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.height(360.dp)) {
                                item {
                                    TextButton(onClick = { applyItem(request, null); itemPicker = null }) {
                                        Text("Remover item", color = DotaCrimson)
                                    }
                                }
                                items(choices.size) { index ->
                                    val item = choices[index]
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            applyItem(request, item)
                                            itemPicker = null
                                        }.padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = item.imageUrl,
                                            contentDescription = item.name,
                                            modifier = Modifier.size(36.dp).clip(RoundedCornerShape(5.dp))
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(item.name, color = DotaTextPrimary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                        Text(if (item.cost > 0) "${item.cost} ouro" else "Neutro", color = DotaGold, fontSize = 9.sp)
                                    }
                                }
                                if (choices.isEmpty()) {
                                    item { Text("Nenhum item encontrado.", color = DotaTextSecondary, fontSize = 11.sp) }
                                }
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { itemPicker = null }) { Text("Fechar", color = DotaGold) } },
                    containerColor = DotaSurface
                )
            }
        }
    }
}

@Composable
private fun ProbabilitySummary(teamA: Int) {
            val animatedA by androidx.compose.animation.core.animateIntAsState(targetValue = teamA, label = "analysis_probability")
            Row(
                modifier = Modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF17202B)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(animatedA.coerceAtLeast(1) / 100f).fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF6B1413), Color(0xFFD92B24)))),
                    contentAlignment = Alignment.CenterStart
                ) { Text("Time A $animatedA%", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp)) }
                Box(
                    modifier = Modifier.weight((100 - animatedA).coerceAtLeast(1) / 100f).fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1B3A5E), Color(0xFF111C2D)))),
                    contentAlignment = Alignment.CenterEnd
                ) { Text("Time B ${100 - animatedA}%", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, modifier = Modifier.padding(end = 8.dp)) }
            }
}

@Composable
private fun AnalysisItemRow(
            hero: HeroProfile,
            slot: DraftHeroData,
            items: Map<Int, DotaItem>,
            teamIndex: Int,
            heroIndex: Int,
            onSelect: (AnalysisItemPicker) -> Unit
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp))
                    .background(CrimsonDarkCardBg).border(1.dp, CrimsonCardBorder, RoundedCornerShape(11.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(model = hero.imageUrl, contentDescription = hero.name, modifier = Modifier.size(30.dp).clip(RoundedCornerShape(5.dp)))
                    Text(hero.name, color = DotaTextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 7.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), modifier = Modifier.fillMaxWidth().padding(top = 5.dp)) {
                    val ids = slot.itemIds.take(6).let { it + List((6 - it.size).coerceAtLeast(0)) { null } }
                    ids.forEachIndexed { index, id ->
                        AnalysisItemCell(
                            item = id?.let(items::get),
                            neutral = false,
                            modifier = Modifier.weight(1f),
                            onClick = { onSelect(AnalysisItemPicker(teamIndex, heroIndex, itemSlot = index)) }
                        )
                    }
                    AnalysisItemCell(
                        item = slot.neutralItemId?.let(items::get),
                        neutral = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelect(AnalysisItemPicker(teamIndex, heroIndex, neutral = true)) }
                    )
                }
            }
}

@Composable
private fun AnalysisItemCell(item: DotaItem?, neutral: Boolean, modifier: Modifier, onClick: () -> Unit) {
            Column(
                modifier = modifier.height(43.dp).clip(RoundedCornerShape(5.dp))
                    .background(if (neutral) Color(0xFF4A3D24) else DotaSurface)
                    .border(1.dp, if (neutral) DotaGold.copy(alpha = 0.55f) else CrimsonCardBorder, RoundedCornerShape(5.dp))
                    .clickable(onClick = onClick),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (item != null) {
                    AsyncImage(model = item.imageUrl, contentDescription = item.name, modifier = Modifier.size(24.dp).padding(top = 2.dp))
                    Text(item.name.take(8), color = DotaTextSecondary, fontSize = 6.sp, maxLines = 1)
                } else {
                    Text(if (neutral) "Neutro" else "+", color = if (neutral) DotaGold else DotaTextSecondary, fontSize = 8.sp, modifier = Modifier.padding(top = 12.dp))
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
            Text("Confronto: ${line.heroB.name}", color = DotaTextSecondary, fontSize = 9.sp, maxLines = 1)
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
private fun HeroHighlight(
    hero: HeroProfile,
    rate: Float?,
    sample: Int,
    explanation: String,
    onHeroClick: (String) -> Unit
) {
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
            Text(explanation, color = DotaTextSecondary, fontSize = 8.sp, lineHeight = 11.sp, maxLines = 3)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(rate?.let { String.format(java.util.Locale.ROOT, "%.1f%%", it * 100f) } ?: "—", color = CrimsonWinGreen, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("$sample jogos", color = DotaTextSecondary, fontSize = 9.sp)
        }
    }
}

@Composable
private fun SuggestionRow(suggestion: PickSuggestion, onHeroClick: (String) -> Unit) {
    val hero = suggestion.hero
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp))
            .background(CrimsonDarkCardBg).border(1.dp, CrimsonCardBorder, RoundedCornerShape(11.dp))
            .clickable { onHeroClick(hero.name) }.padding(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(model = hero.imageUrl, contentDescription = hero.name, modifier = Modifier.size(37.dp).clip(RoundedCornerShape(6.dp)))
        Spacer(Modifier.width(9.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(hero.name, color = DotaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Text(suggestion.reason, color = DotaTextSecondary, fontSize = 8.sp, lineHeight = 10.sp)
        }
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

private fun DraftHeroData.toDraftSelection() =
    DraftSelection(heroId, itemIds, neutralItemId, level)

private fun normalizeItemQuery(value: String): String =
    java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(java.util.Locale.ROOT)
