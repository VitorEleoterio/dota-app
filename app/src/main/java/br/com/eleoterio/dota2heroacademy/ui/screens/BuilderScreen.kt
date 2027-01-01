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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.DotaItem
import br.com.eleoterio.dota2heroacademy.domain.model.DotaSnapshot
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.domain.usecase.DraftEstimate
import br.com.eleoterio.dota2heroacademy.domain.usecase.DraftSelection
import br.com.eleoterio.dota2heroacademy.domain.usecase.EstimateDraftUseCase
import br.com.eleoterio.dota2heroacademy.ui.components.AttrIntelligenceColor
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBackdrop
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBottomNavBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBrandTopBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonButtonGradient
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonCardBorder
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonDarkCardBg
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaSurface
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary
private data class DraftHero(
    val heroId: Int? = null,
    val itemIds: List<Int?> = List(6) { null },
    val neutralItemId: Int? = null
)

private data class PickerRequest(
    val teamIndex: Int,
    val slotIndex: Int,
    val itemSlot: Int? = null,
    val isNeutral: Boolean = false
)

private val positionNames = listOf("Carry", "Meio", "Offlane", "Suporte 4", "Suporte 5")
@Composable
fun BuilderScreen(
    onAnalyze: (List<Int>, List<Int>) -> Unit = { _, _ -> },
    onNavigateTab: (Int) -> Unit = {},
    snapshot: DotaSnapshot = DotaSnapshot(),
    matchups: Map<Int, List<HeroMatchup>> = emptyMap(),
    onRefreshMatchups: (List<Int>) -> Unit = {}
) {
    val teamA = remember { mutableStateListOf<DraftHero>().apply { repeat(5) { add(DraftHero()) } } }
    val teamB = remember { mutableStateListOf<DraftHero>().apply { repeat(5) { add(DraftHero()) } } }
    var picker by remember { mutableStateOf<PickerRequest?>(null) }
    val heroesById = remember(snapshot.heroes) { snapshot.heroes.associateBy(HeroProfile::id) }
    val itemsById = remember(snapshot.items) { snapshot.items.associateBy(DotaItem::id) }
    val estimateUseCase = remember { EstimateDraftUseCase() }
    val slotsA = teamA.toList()
    val slotsB = teamB.toList()
    val selectedHeroIds = (slotsA + slotsB).mapNotNull(DraftHero::heroId)
    val estimate = remember(slotsA, slotsB, matchups, snapshot.items, snapshot.heroes) {
        estimateUseCase(
            slotsA.map(DraftHero::toSelection),
            slotsB.map(DraftHero::toSelection),
            heroesById,
            itemsById,
            matchups
        )
    }

    LaunchedEffect(selectedHeroIds) {
        if (selectedHeroIds.isNotEmpty()) onRefreshMatchups(selectedHeroIds)
    }

    if (picker != null) {
        val request = picker!!
        val currentSlots = if (request.teamIndex == 0) slotsA else slotsB
        val currentDraft = currentSlots[request.slotIndex]
        val selectedIdsExceptCurrent = selectedHeroIds.filterNot { it == currentDraft.heroId }
        val heroChoices = snapshot.heroes.filterNot { it.id in selectedIdsExceptCurrent }
        val itemChoices = snapshot.items.filter { it.isNeutral == request.isNeutral }.sortedBy(DotaItem::name)
        val isHeroPicker = request.itemSlot == null && !request.isNeutral

        AlertDialog(
            onDismissRequest = { picker = null },
            title = {
                Text(
                    when {
                        isHeroPicker -> "Escolher herói"
                        request.isNeutral -> "Escolher item neutro"
                        else -> "Escolher item"
                    },
                    color = DotaTextPrimary
                )
            },
            text = {
                val optionsCount = if (isHeroPicker) heroChoices.size else itemChoices.size
                if (optionsCount == 0) {
                    Text(
                        if (isHeroPicker) "Aguardando catálogo do OpenDota." else "Itens oficiais indisponíveis.",
                        color = DotaTextSecondary
                    )
                } else {
                    LazyColumn(modifier = Modifier.height(360.dp)) {
                        if (!isHeroPicker) {
                            item {
                                TextButton(
                                    onClick = {
                                        updateSlot(teamA, teamB, request) { slot ->
                                            if (request.isNeutral) slot.copy(neutralItemId = null)
                                            else slot.copy(itemIds = slot.itemIds.toMutableList().also {
                                                it[request.itemSlot!!] = null
                                            })
                                        }
                                        picker = null
                                    }
                                ) { Text("Remover item", color = DotaCrimson) }
                            }
                        }
                        if (isHeroPicker) {
                            items(heroChoices, key = HeroProfile::id) { hero ->
                                PickerRow(hero.name, hero.imageUrl) {
                                    updateSlot(teamA, teamB, request) { it.copy(heroId = hero.id) }
                                    picker = null
                                }
                            }
                        } else {
                            items(itemChoices, key = DotaItem::id) { item ->
                                PickerRow(item.name, item.imageUrl) {
                                    updateSlot(teamA, teamB, request) { slot ->
                                        if (request.isNeutral) {
                                            slot.copy(neutralItemId = item.id)
                                        } else {
                                            slot.copy(itemIds = slot.itemIds.toMutableList().also {
                                                it[request.itemSlot!!] = item.id
                                            })
                                        }
                                    }
                                    picker = null
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { picker = null }) { Text("Fechar", color = DotaGold) }
            },
            containerColor = DotaSurface
        )
    }

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 3, onSelect = onNavigateTab) }
    ) { innerPadding ->
        CrimsonBackdrop(flamesAlpha = 0.12f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
            ) {
                CrimsonBrandTopBar()
                Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                    Text(
                        "Montador de Times",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 26.sp
                        ),
                        color = DotaTextPrimary
                    )
                    Text("Confrontos, posições e itens oficiais", fontSize = 12.sp, color = DotaTextSecondary)
                    Spacer(Modifier.height(12.dp))
                    EstimateCard(estimate, slotsA, slotsB, snapshot, heroesById)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TeamColumn(
                            label = "TIME A",
                            slots = slotsA,
                            heroes = heroesById,
                            items = itemsById,
                            accent = DotaCrimson,
                            teamIndex = 0,
                            onHeroSelect = { picker = it },
                            onItemSelect = { picker = it },
                            modifier = Modifier.weight(1f)
                        )
                        TeamColumn(
                            label = "TIME B",
                            slots = slotsB,
                            heroes = heroesById,
                            items = itemsById,
                            accent = AttrIntelligenceColor,
                            teamIndex = 1,
                            onHeroSelect = { picker = it },
                            onItemSelect = { picker = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionButton(
                            "Analisar confronto",
                            Modifier.weight(1f),
                            onClick = {
                                onAnalyze(
                                    slotsA.mapNotNull(DraftHero::heroId),
                                    slotsB.mapNotNull(DraftHero::heroId)
                                )
                            }
                        )
                        ActionButton(
                            "Limpar montagem",
                            Modifier.weight(1f),
                            onClick = {
                                teamA.indices.forEach { teamA[it] = DraftHero() }
                                teamB.indices.forEach { teamB[it] = DraftHero() }
                            },
                            secondary = true
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun EstimateCard(
    estimate: DraftEstimate,
    teamA: List<DraftHero>,
    teamB: List<DraftHero>,
    snapshot: DotaSnapshot,
    heroes: Map<Int, HeroProfile>
) {
    val itemChangeText = when {
        snapshot.items.isEmpty() -> "Itens OpenDota indisponíveis; estimativa sem efeito de itens."
        (teamA + teamB).none { it.itemIds.any { id -> id != null } || it.neutralItemId != null } ->
            "Sem itens equipados: a montagem ainda não inclui efeito de itens."
        else -> "Os itens equipados alteraram a estimativa em ${signed(estimate.itemDelta)} p.p. neste cálculo heurístico."
    }
    Column(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CrimsonDarkCardBg)
            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Text("Estimativa de confronto • não é garantia", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DotaTextPrimary)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(9.dp))
                .background(Color(0xFF17202B)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(estimate.teamA / 100f).fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF6B1413), Color(0xFFD92B24)))),
                contentAlignment = Alignment.CenterStart
            ) { Text("${estimate.teamA}%", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(start = 10.dp)) }
            Box(
                modifier = Modifier.weight(estimate.teamB / 100f).fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1B3A5E), Color(0xFF111C2D)))),
                contentAlignment = Alignment.CenterEnd
            ) { Text("${estimate.teamB}%", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(end = 10.dp)) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Time A", fontSize = 10.sp, color = DotaTextSecondary)
            Text("Time B", fontSize = 10.sp, color = DotaTextSecondary)
        }
        Spacer(Modifier.height(7.dp))
        Text(itemChangeText, fontSize = 10.sp, color = DotaGold)
        Text(
            "Amostra: ${estimate.sampleGames} jogos em ${estimate.matchupPairs} pares de confronto. Período/patch não informados pelo endpoint.",
            fontSize = 9.sp,
            color = DotaTextSecondary
        )
        Text(
            "Heurística de matchup, posição e atributos de itens; a API não fornece cálculo de sinergia nem prevê partidas.",
            fontSize = 9.sp,
            color = DotaTextSecondary
        )
        if (snapshot.heroes.isEmpty()) {
            Text("Selecione os heróis após carregar o catálogo OpenDota para usar dados reais.", fontSize = 9.sp, color = DotaTextSecondary)
        }
    }
}

@Composable
private fun TeamColumn(
    label: String,
    slots: List<DraftHero>,
    heroes: Map<Int, HeroProfile>,
    items: Map<Int, DotaItem>,
    accent: Color,
    teamIndex: Int,
    onHeroSelect: (PickerRequest) -> Unit,
    onItemSelect: (PickerRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(14.dp))
            .background(CrimsonDarkCardBg)
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(7.dp)
    ) {
        Text(label, color = accent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(8.dp))
        slots.forEachIndexed { index, slot ->
            val hero = slot.heroId?.let(heroes::get)
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp))
                    .background(Color(0xFF1A1D24))
                    .border(1.dp, CrimsonCardBorder, RoundedCornerShape(9.dp))
                    .padding(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onHeroSelect(PickerRequest(teamIndex, index)) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${index + 1}", color = DotaGold, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(13.dp))
                    if (hero != null) {
                        AsyncImage(
                            model = hero.imageUrl,
                            contentDescription = hero.name,
                            modifier = Modifier.size(29.dp).clip(RoundedCornerShape(5.dp))
                        )
                    } else {
                        Box(
                            Modifier.size(29.dp).clip(RoundedCornerShape(5.dp)).background(DotaSurface),
                            contentAlignment = Alignment.Center
                        ) { Text("+", color = DotaGold, fontSize = 16.sp) }
                    }
                    Spacer(Modifier.width(5.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(positionNames[index], color = accent, fontSize = 8.sp, maxLines = 1)
                        Text(hero?.name ?: "Escolher herói", color = DotaTextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                Spacer(Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    slot.itemIds.forEachIndexed { itemSlot, id ->
                        ItemSlot(
                            item = id?.let(items::get),
                            neutral = false,
                            modifier = Modifier.weight(1f),
                            onClick = { onItemSelect(PickerRequest(teamIndex, index, itemSlot = itemSlot)) }
                        )
                    }
                    ItemSlot(
                        item = slot.neutralItemId?.let(items::get),
                        neutral = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onItemSelect(PickerRequest(teamIndex, index, isNeutral = true)) }
                    )
                }
            }
            Spacer(Modifier.height(5.dp))
        }
        Text("6 itens + 1 neutro por herói", fontSize = 8.sp, color = DotaTextSecondary, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun ItemSlot(item: DotaItem?, neutral: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier.size(20.dp).clip(RoundedCornerShape(4.dp))
            .background(if (neutral) Color(0xFF4A3D24) else DotaSurface)
            .border(1.dp, if (neutral) DotaGold.copy(alpha = 0.55f) else CrimsonCardBorder, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (item != null) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(if (neutral) "N" else "+", color = if (neutral) DotaGold else DotaTextSecondary, fontSize = 9.sp)
        }
    }
}

@Composable
private fun PickerRow(name: String, imageUrl: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(model = imageUrl, contentDescription = name, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(5.dp)))
        Spacer(Modifier.width(9.dp))
        Text(name, color = DotaTextPrimary, fontSize = 12.sp)
    }
}

@Composable
private fun ActionButton(text: String, modifier: Modifier, onClick: () -> Unit, secondary: Boolean = false) {
    Box(
        modifier = modifier.height(44.dp).clip(RoundedCornerShape(10.dp))
            .then(
                if (secondary) Modifier.background(DotaSurface, RoundedCornerShape(10.dp))
                else Modifier.background(CrimsonButtonGradient, RoundedCornerShape(10.dp))
            )
            .border(1.dp, if (secondary) CrimsonCardBorder else DotaGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DotaTextPrimary)
    }
}

private fun updateSlot(
    teamA: MutableList<DraftHero>,
    teamB: MutableList<DraftHero>,
    request: PickerRequest,
    update: (DraftHero) -> DraftHero
) {
    val team = if (request.teamIndex == 0) teamA else teamB
    team[request.slotIndex] = update(team[request.slotIndex])
}

private fun DraftHero.toSelection() = DraftSelection(heroId, itemIds, neutralItemId)

private fun signed(value: Int) = if (value > 0) "+$value" else value.toString()
