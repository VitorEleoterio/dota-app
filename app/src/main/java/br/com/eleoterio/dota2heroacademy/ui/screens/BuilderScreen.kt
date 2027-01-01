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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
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
import br.com.eleoterio.dota2heroacademy.domain.model.DotaSnapshot
import br.com.eleoterio.dota2heroacademy.domain.model.HeroMatchup
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.domain.model.DraftHeroData
import br.com.eleoterio.dota2heroacademy.domain.model.SavedTeamDraft
import br.com.eleoterio.dota2heroacademy.domain.usecase.DraftEstimate
import br.com.eleoterio.dota2heroacademy.domain.usecase.DraftSelection
import br.com.eleoterio.dota2heroacademy.domain.usecase.EstimateDraftUseCase
import br.com.eleoterio.dota2heroacademy.domain.usecase.CounterItemSuggestion
import br.com.eleoterio.dota2heroacademy.domain.usecase.SuggestCounterItemsUseCase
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
import java.text.Normalizer
private data class DraftHero(
    val heroId: Int? = null,
    val itemIds: List<Int?> = List(6) { null },
    val neutralItemId: Int? = null,
    val level: Int = 1
)

private data class PickerRequest(
    val teamIndex: Int,
    val slotIndex: Int,
    val itemSlot: Int? = null,
    val isNeutral: Boolean = false
)

private val positionNames = listOf("Posição 1", "Posição 2", "Posição 3", "Posição 4", "Posição 5")

private val draftSlotsSaver: Saver<SnapshotStateList<DraftHero>, List<Int>> = Saver(
    save = { slots ->
        slots.flatMap { slot ->
        listOf(slot.heroId ?: -1) +
            List(6) { index -> slot.itemIds.getOrNull(index) ?: -1 } +
                listOf(slot.neutralItemId ?: -1, slot.level.coerceIn(1, 30))
        }
    },
    restore = { values ->
        values.chunked(9).map { row ->
            if (row.size != 9) return@map DraftHero()
            DraftHero(
                heroId = row[0].takeIf { it >= 0 },
                itemIds = row.subList(1, 7).map { it.takeIf { id -> id >= 0 } },
                neutralItemId = row[7].takeIf { it >= 0 },
                level = row[8].coerceIn(1, 30)
            )
        }.toMutableStateList()
    }
)

@Composable
fun BuilderScreen(
    onAnalyze: (List<Int>, List<Int>) -> Unit = { _, _ -> },
    onNavigateTab: (Int) -> Unit = {},
    snapshot: DotaSnapshot = DotaSnapshot(),
    matchups: Map<Int, List<HeroMatchup>> = emptyMap(),
    onRefreshMatchups: (List<Int>) -> Unit = {},
    initialDraft: SavedTeamDraft? = null,
    currentDraft: SavedTeamDraft? = null,
    canPersistDraft: Boolean = true,
    onDraftLoaded: () -> Unit = {},
    onDraftChanged: (SavedTeamDraft) -> Unit = {},
    onSaveDraft: (SavedTeamDraft) -> Unit = {},
    onLoadLocalizedHero: (Int) -> Unit = {}
) {
    val teamA = rememberSaveable(saver = draftSlotsSaver) {
        mutableStateListOf<DraftHero>().apply { repeat(5) { add(DraftHero()) } }
    }
    val teamB = rememberSaveable(saver = draftSlotsSaver) {
        mutableStateListOf<DraftHero>().apply { repeat(5) { add(DraftHero()) } }
    }
    var picker by remember { mutableStateOf<PickerRequest?>(null) }
    var pickerQuery by rememberSaveable(picker) { mutableStateOf("") }
    var hasRestoredCurrentDraft by rememberSaveable { mutableStateOf(false) }
    var showSaveDialog by rememberSaveable { mutableStateOf(false) }
    var savedDraftName by rememberSaveable { mutableStateOf("") }
    var showSuggestionDialog by rememberSaveable { mutableStateOf(false) }
    var suggestionSlot by rememberSaveable { androidx.compose.runtime.mutableIntStateOf(0) }
    val heroesById = remember(snapshot.heroes) { snapshot.heroes.associateBy(HeroProfile::id) }
    val itemsById = remember(snapshot.items) { snapshot.items.associateBy(DotaItem::id) }
    val estimateUseCase = remember { EstimateDraftUseCase() }
    val suggestItemsUseCase = remember { SuggestCounterItemsUseCase(estimateUseCase) }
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

    LaunchedEffect(initialDraft?.id, currentDraft?.id, canPersistDraft) {
        if (initialDraft != null || (canPersistDraft && !hasRestoredCurrentDraft)) {
            val saved = initialDraft ?: currentDraft
            saved?.let {
                teamA.clear()
                teamA.addAll(it.teamA.take(5).map(DraftHeroData::toDraftHero))
                while (teamA.size < 5) teamA.add(DraftHero())
                teamB.clear()
                teamB.addAll(it.teamB.take(5).map(DraftHeroData::toDraftHero))
                while (teamB.size < 5) teamB.add(DraftHero())
            }
            hasRestoredCurrentDraft = true
            if (initialDraft != null) onDraftLoaded()
        }
    }

    LaunchedEffect(slotsA, slotsB, canPersistDraft, hasRestoredCurrentDraft) {
        if (canPersistDraft && hasRestoredCurrentDraft) {
            onDraftChanged(
                SavedTeamDraft(
                    id = "current",
                    name = "Montagem atual",
                    teamA = slotsA.map(DraftHero::toDraftData),
                    teamB = slotsB.map(DraftHero::toDraftData),
                    savedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    LaunchedEffect(selectedHeroIds) {
        if (selectedHeroIds.isNotEmpty()) onRefreshMatchups(selectedHeroIds)
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Salvar montagem", color = DotaTextPrimary) },
            text = {
                BasicTextField(
                    value = savedDraftName,
                    onValueChange = { savedDraftName = it },
                    singleLine = true,
                    textStyle = TextStyle(color = DotaTextPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(DotaCrimson),
                    modifier = Modifier.fillMaxWidth()
                        .background(DotaDeepNight, RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    decorationBox = { inner ->
                        Box {
                            if (savedDraftName.isBlank()) Text("Nome do time", color = DotaTextSecondary)
                            inner()
                        }
                    }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = savedDraftName.isNotBlank() && selectedHeroIds.isNotEmpty(),
                    onClick = {
                        val savedAt = System.currentTimeMillis()
                        onSaveDraft(
                            SavedTeamDraft(
                                id = savedAt.toString(),
                                name = savedDraftName.trim(),
                                teamA = slotsA.map(DraftHero::toDraftData),
                                teamB = slotsB.map(DraftHero::toDraftData),
                                savedAtMillis = savedAt
                            )
                        )
                        savedDraftName = ""
                        showSaveDialog = false
                    }
                ) { Text("Salvar", color = DotaGold) }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancelar", color = DotaTextSecondary)
                }
            },
            containerColor = DotaSurface
        )
    }

    if (showSuggestionDialog) {
        val selectableSlots = slotsA.mapIndexedNotNull { index, slot ->
            slot.heroId?.let(heroesById::get)?.let { index to it }
        }
        val selectedSlotIndex = selectableSlots.firstOrNull { it.first == suggestionSlot }?.first
            ?: selectableSlots.firstOrNull()?.first
            ?: -1
        val suggestions = remember(
            selectedSlotIndex,
            slotsA,
            slotsB,
            matchups,
            snapshot.items,
            snapshot.heroes
        ) {
            if (selectedSlotIndex < 0) emptyList()
            else suggestItemsUseCase(
                targetSlot = selectedSlotIndex,
                teamA = slotsA.map(DraftHero::toSelection),
                teamB = slotsB.map(DraftHero::toSelection),
                heroes = heroesById,
                items = itemsById,
                matchups = matchups
            )
        }
        ItemSuggestionDialog(
            selectableSlots = selectableSlots,
            selectedSlot = selectedSlotIndex,
            suggestions = suggestions,
            matchupSample = estimate.sampleGames,
            onSelectSlot = { suggestionSlot = it },
            onEquip = { suggestion ->
                updateSlot(teamA, teamB, PickerRequest(0, selectedSlotIndex)) { current ->
                    if (suggestion.item.isNeutral) {
                        current.copy(neutralItemId = suggestion.item.id)
                    } else {
                        val emptySlot = current.itemIds.indexOfFirst { it == null }
                        if (emptySlot < 0) current
                        else current.copy(itemIds = current.itemIds.toMutableList().also {
                            it[emptySlot] = suggestion.item.id
                        })
                    }
                }
                showSuggestionDialog = false
            },
            onDismiss = { showSuggestionDialog = false }
        )
    }

    if (picker != null) {
        val request = picker!!
        val currentSlots = if (request.teamIndex == 0) slotsA else slotsB
        val currentDraft = currentSlots[request.slotIndex]
        val selectedIdsExceptCurrent = selectedHeroIds.filterNot { it == currentDraft.heroId }
        val heroChoices = remember(snapshot.heroes, selectedIdsExceptCurrent) {
            snapshot.heroes.filterNot { it.id in selectedIdsExceptCurrent }
        }
        val itemChoices = remember(snapshot.items, request.isNeutral) {
            snapshot.items.filter { it.isNeutral == request.isNeutral }.sortedBy(DotaItem::name)
        }
        val isHeroPicker = request.itemSlot == null && !request.isNeutral
        val query = normalizeSearch(pickerQuery)
        val filteredHeroChoices = remember(heroChoices, query) {
            heroChoices.filter { normalizeSearch(it.name).contains(query) }
        }
        val filteredItemChoices = remember(itemChoices, query) {
            itemChoices.filter { normalizeSearch(it.name).contains(query) }
        }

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
                val optionsCount = if (isHeroPicker) filteredHeroChoices.size else filteredItemChoices.size
                if (optionsCount == 0 && pickerQuery.isBlank()) {
                    Text(
                        if (isHeroPicker) "Aguardando catálogo do OpenDota." else "Itens oficiais indisponíveis.",
                        color = DotaTextSecondary
                    )
                } else {
                    LazyColumn(modifier = Modifier.height(380.dp)) {
                        item {
                            BasicTextField(
                                value = pickerQuery,
                                onValueChange = { pickerQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(color = DotaTextPrimary, fontSize = 14.sp),
                                cursorBrush = SolidColor(DotaCrimson),
                                modifier = Modifier.fillMaxWidth()
                                    .background(DotaDeepNight, RoundedCornerShape(8.dp))
                                    .padding(10.dp),
                                decorationBox = { inner ->
                                    Box {
                                        if (pickerQuery.isBlank()) {
                                            Text(
                                                if (isHeroPicker) "Buscar herói..." else "Buscar item...",
                                                color = DotaTextSecondary
                                            )
                                        }
                                        inner()
                                    }
                                }
                            )
                        }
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
                            items(filteredHeroChoices, key = HeroProfile::id) { hero ->
                                PickerRow(hero.name, hero.imageUrl) {
                                    updateSlot(teamA, teamB, request) { it.copy(heroId = hero.id) }
                                    onLoadLocalizedHero(hero.id)
                                    picker = null
                                }
                            }
                        } else {
                            items(filteredItemChoices, key = DotaItem::id) { item ->
                                PickerRow(item.name, item.imageUrl, item.cost) {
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
                        if (optionsCount == 0) {
                            item {
                                Text(
                                    "Nenhum resultado para esta busca.",
                                    color = DotaTextSecondary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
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
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 2, onSelect = onNavigateTab) }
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
                    EstimateCard(
                        estimate,
                        slotsA,
                        slotsB,
                        snapshot,
                        heroesById,
                        matchups,
                        estimateUseCase
                    )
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
                            onLevelChange = { index, level ->
                                teamA[index] = teamA[index].copy(level = level.coerceIn(1, 30))
                            },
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
                            onLevelChange = { index, level ->
                                teamB[index] = teamB[index].copy(level = level.coerceIn(1, 30))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionButton(
                            "Analisar confronto",
                            Modifier.weight(1f),
                            onClick = {
                                if (canPersistDraft) {
                                    onDraftChanged(
                                        SavedTeamDraft(
                                            id = "current",
                                            name = "Montagem atual",
                                            teamA = slotsA.map(DraftHero::toDraftData),
                                            teamB = slotsB.map(DraftHero::toDraftData),
                                            savedAtMillis = System.currentTimeMillis()
                                        )
                                    )
                                }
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
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionButton(
                            "Sugerir itens",
                            Modifier.weight(1f),
                            onClick = {
                                suggestionSlot = slotsA.indexOfFirst { it.heroId != null }.coerceAtLeast(0)
                                showSuggestionDialog = true
                            },
                            secondary = true
                        )
                        ActionButton(
                            "Salvar time",
                            Modifier.weight(1f),
                            onClick = { showSaveDialog = true },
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
    heroes: Map<Int, HeroProfile>,
    matchups: Map<Int, List<HeroMatchup>>,
    estimateUseCase: EstimateDraftUseCase
) {
    val animatedTeamA by androidx.compose.animation.core.animateIntAsState(
        targetValue = estimate.teamA,
        label = "draft_probability"
    )
    val levelBaseline = remember(teamA, teamB, matchups, snapshot.items, snapshot.heroes) {
        estimateUseCase(
            teamA.map { it.toSelection().copy(itemIds = emptyList(), neutralItemId = null, level = 1) },
            teamB.map { it.toSelection().copy(itemIds = emptyList(), neutralItemId = null, level = 1) },
            heroes,
            snapshot.items.associateBy(DotaItem::id),
            matchups
        ).teamA
    }
    val levelDelta = estimate.teamA - estimate.itemDelta - levelBaseline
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
                    modifier = Modifier.weight(animatedTeamA / 100f).fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF6B1413), Color(0xFFD92B24)))),
                contentAlignment = Alignment.CenterStart
                ) { Text("$animatedTeamA%", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(start = 10.dp)) }
            Box(
                    modifier = Modifier.weight((100 - animatedTeamA) / 100f).fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1B3A5E), Color(0xFF111C2D)))),
                contentAlignment = Alignment.CenterEnd
                ) { Text("${100 - animatedTeamA}%", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, modifier = Modifier.padding(end = 10.dp)) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Time A", fontSize = 10.sp, color = DotaTextSecondary)
            Text("Time B", fontSize = 10.sp, color = DotaTextSecondary)
        }
        Spacer(Modifier.height(7.dp))
        Text(itemChangeText, fontSize = 10.sp, color = DotaGold)
        if (levelDelta != 0) {
            Text(
                "Níveis selecionados alteraram a estimativa em ${signed(levelDelta)} p.p. em relação ao nível 1.",
                fontSize = 10.sp,
                color = DotaGold
            )
        }
        Text(
            "Amostra: ${estimate.sampleGames} jogos em ${estimate.matchupPairs} pares de confronto. Período/patch não informados pelo endpoint.",
            fontSize = 9.sp,
            color = DotaTextSecondary
        )
        Text(
            "Heurística de confronto, posição e atributos de itens; a API não fornece cálculo de sinergia nem prevê partidas.",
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
    onLevelChange: (Int, Int) -> Unit,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Nv. ${slot.level}",
                        color = DotaTextSecondary,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(end = 5.dp)
                    )
                    Text(
                        "−",
                        color = DotaTextPrimary,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { onLevelChange(index, slot.level - 1) }.padding(horizontal = 5.dp)
                    )
                    Text(
                        "+",
                        color = DotaGold,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { onLevelChange(index, slot.level + 1) }.padding(horizontal = 5.dp)
                    )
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
private fun PickerRow(name: String, imageUrl: String, cost: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(model = imageUrl, contentDescription = name, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(5.dp)))
        Spacer(Modifier.width(9.dp))
        Text(name, color = DotaTextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(if (cost > 0) "$cost" else "Neutro", color = DotaGold, fontSize = 10.sp)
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

private fun DraftHero.toSelection() = DraftSelection(heroId, itemIds, neutralItemId, level)

private fun DraftHero.toDraftData() = DraftHeroData(heroId, itemIds, neutralItemId, level)

private fun DraftHeroData.toDraftHero() = DraftHero(
    heroId = heroId,
    itemIds = itemIds.take(6).let { values -> values + List((6 - values.size).coerceAtLeast(0)) { null } },
    neutralItemId = neutralItemId,
    level = level.coerceIn(1, 30)
)

@Composable
private fun ItemSuggestionDialog(
    selectableSlots: List<Pair<Int, HeroProfile>>,
    selectedSlot: Int,
    suggestions: List<CounterItemSuggestion>,
    matchupSample: Int,
    onSelectSlot: (Int) -> Unit,
    onEquip: (CounterItemSuggestion) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sugestões contra o time inimigo", color = DotaTextPrimary) },
        text = {
            Column {
                if (selectableSlots.isEmpty()) {
                    Text("Escolha primeiro seu herói no Time A.", color = DotaTextSecondary)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        selectableSlots.forEach { (index, hero) ->
                            Text(
                                hero.name,
                                color = if (index == selectedSlot) DotaGold else DotaTextSecondary,
                                fontSize = 10.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onSelectSlot(index) }
                                    .padding(5.dp)
                            )
                        }
                    }
                    Text(
                        "Ordenadas pelo ganho de probabilidade e custo-benefício. Amostra de confrontos observados: $matchupSample jogos.",
                        color = DotaTextSecondary,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    if (suggestions.isEmpty()) {
                        Text(
                            "Sem sugestões: confira os espaços livres de itens e aguarde os dados do catálogo.",
                            color = DotaTextSecondary,
                            fontSize = 11.sp
                        )
                    } else {
                        LazyColumn(modifier = Modifier.height(330.dp)) {
                            items(suggestions, key = { it.item.id }) { suggestion ->
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .clickable { onEquip(suggestion) }
                                        .padding(vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = suggestion.item.imageUrl,
                                        contentDescription = suggestion.item.name,
                                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(6.dp))
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(suggestion.item.name, color = DotaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Text(
                                            "${signed(suggestion.probabilityGain)} p.p. • ${if (suggestion.item.cost > 0) "${suggestion.item.cost} ouro" else "neutro"}",
                                            color = DotaGold,
                                            fontSize = 9.sp
                                        )
                                        Text(suggestion.explanation, color = DotaTextSecondary, fontSize = 9.sp, lineHeight = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    Text(
                        "Estimativa heurística; OpenDota não publica efeito causal de item por herói. O confronto considera apenas dados reais disponíveis e não é garantia.",
                        color = DotaTextSecondary,
                        fontSize = 9.sp,
                        lineHeight = 12.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar", color = DotaGold) } },
        containerColor = DotaSurface
    )
}

private fun normalizeSearch(value: String): String =
    Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(java.util.Locale.ROOT)

private fun signed(value: Int) = if (value > 0) "+$value" else value.toString()
