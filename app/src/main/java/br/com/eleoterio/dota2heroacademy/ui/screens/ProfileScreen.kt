package br.com.eleoterio.dota2heroacademy.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.AnalysisRecord
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.domain.model.SavedTeamDraft
import br.com.eleoterio.dota2heroacademy.domain.model.UserProfileData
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

@Composable
fun ProfileScreen(
    profile: UserProfileData,
    heroes: List<HeroProfile>,
    onNavigateTab: (Int) -> Unit,
    onNameChange: (String) -> Unit,
    onFavoriteHeroChange: (Int?) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onOpenHero: (String) -> Unit,
    onOpenDraft: (SavedTeamDraft) -> Unit,
    onOpenBuilder: () -> Unit,
    onOpenAnalysis: (AnalysisRecord) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    errorMessage: String? = null
) {
    var showHeroPicker by rememberSaveable { mutableStateOf(false) }
    val favoriteHero = heroes.firstOrNull { it.id == profile.favoriteHeroId }
    val favorites = remember(profile.favoriteHeroIds, heroes) {
        heroes.filter { it.id in profile.favoriteHeroIds }
    }

    if (showHeroPicker) {
        FavoriteHeroPicker(
            heroes = heroes,
            selectedId = profile.favoriteHeroId,
            onSelect = {
                onFavoriteHeroChange(it)
                showHeroPicker = false
            },
            onDismiss = { showHeroPicker = false }
        )
    }

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 3, onSelect = onNavigateTab) }
    ) { innerPadding ->
        CrimsonBackdrop(flamesAlpha = 0.12f) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding()),
                contentPadding = PaddingValues(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { CrimsonBrandTopBar() }
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                    Text(
                        "Meu perfil",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp
                        ),
                        color = DotaTextPrimary
                    )
                    if (errorMessage != null) {
                        Text(
                            "Aviso: $errorMessage",
                            color = Color(0xFFFF9A91),
                            fontSize = 11.sp
                        )
                    }
                    }
                }
                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                    ProfileCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, DotaGold, CircleShape)
                                    .background(DotaSurface)
                                    .clickable { showHeroPicker = true },
                                contentAlignment = Alignment.Center
                            ) {
                                if (favoriteHero?.imageUrl?.isNotBlank() == true) {
                                    AsyncImage(
                                        model = favoriteHero.imageUrl,
                                        contentDescription = "Avatar do perfil: ${favoriteHero.name}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text("DOTA", color = DotaGold, fontWeight = FontWeight.Black, fontSize = 15.sp)
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Nome", color = DotaTextSecondary, fontSize = 11.sp)
                                BasicTextField(
                                    value = profile.displayName,
                                    onValueChange = onNameChange,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = DotaTextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    cursorBrush = SolidColor(DotaCrimson),
                                    decorationBox = { innerTextField ->
                                        Box {
                                            if (profile.displayName.isBlank()) {
                                                Text("Seu nome", color = DotaTextSecondary, fontSize = 18.sp)
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Herói favorito: ${favoriteHero?.name ?: "Escolher"}",
                                    color = DotaGold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.clickable { showHeroPicker = true }
                                )
                            }
                        }
                    }
                    }
                }

                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        SectionTitle("Meus times salvos")
                    }
                }
                if (profile.savedTeams.isEmpty()) {
                    item {
                        Column(Modifier.padding(horizontal = 16.dp)) {
                        EmptyProfileCard("Suas montagens salvas aparecerão aqui.") {
                            onOpenBuilder()
                        }
                        }
                    }
                } else {
                    items(profile.savedTeams, key = SavedTeamDraft::id) { draft ->
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            ProfileRow(
                                title = draft.name,
                                detail = "${draft.teamA.count { it.heroId != null }} vs. ${draft.teamB.count { it.heroId != null }} heróis",
                                actionLabel = "Abrir"
                            ) { onOpenDraft(draft) }
                        }
                    }
                    item {
                        Column(Modifier.padding(horizontal = 16.dp)) {
                        ProfileAction("Criar montagem", onOpenBuilder)
                    }
                    }
                }

                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        SectionTitle("Heróis favoritos")
                    }
                }
                if (favorites.isEmpty()) {
                    item {
                        Column(Modifier.padding(horizontal = 16.dp)) {
                        EmptyProfileCard("Toque no coração na página de um herói para salvá-lo.") {
                            onNavigateTab(1)
                        }
                        }
                    }
                } else {
                    items(favorites, key = HeroProfile::id) { hero ->
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            ProfileHeroRow(
                                hero = hero,
                                onClick = { onOpenHero(hero.name) },
                                onRemove = { onToggleFavorite(hero.id) }
                            )
                        }
                    }
                }

                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        SectionTitle("Histórico de análises")
                    }
                }
                if (profile.analysisHistory.isEmpty()) {
                    item {
                        Column(Modifier.padding(horizontal = 16.dp)) {
                        EmptyProfileCard("As análises feitas no Montador serão guardadas aqui.") {
                            onOpenBuilder()
                        }
                        }
                    }
                } else {
                    items(profile.analysisHistory, key = AnalysisRecord::id) { analysis ->
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            ProfileRow(
                                title = "Time A ${analysis.teamAIds.size} × ${analysis.teamBIds.size} Time B",
                                detail = java.text.DateFormat.getDateTimeInstance(
                                    java.text.DateFormat.SHORT,
                                    java.text.DateFormat.SHORT,
                                    java.util.Locale("pt", "BR")
                                ).format(java.util.Date(analysis.createdAtMillis)),
                                actionLabel = "Ver"
                            ) { onOpenAnalysis(analysis) }
                        }
                    }
                }

                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                    SectionTitle("Configurações")
                    ProfileCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Movimento reduzido", color = DotaTextPrimary, fontWeight = FontWeight.Bold)
                                Text("Reduz o movimento entre telas.", color = DotaTextSecondary, fontSize = 11.sp)
                            }
                            Switch(
                                checked = profile.reducedMotion,
                                onCheckedChange = onReducedMotionChange
                            )
                        }
                    }
                    }
                }

                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                    SectionTitle("Sobre")
                    ProfileCard {
                        Text(
                            "Dota Hero Academy é um aplicativo de fãs, não oficial e não afiliado à Valve ou à Dota 2. Os dados de jogo vêm de fontes públicas; estimativas são heurísticas, não garantias.",
                            color = DotaTextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteHeroPicker(
    heroes: List<HeroProfile>,
    selectedId: Int?,
    onSelect: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    var query by rememberSaveable { mutableStateOf("") }
    val normalizedQuery = normalizeSearch(query)
    val filteredHeroes = remember(heroes, normalizedQuery) {
        heroes.filter { normalizeSearch(it.name).contains(normalizedQuery) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Escolher herói favorito", color = DotaTextPrimary) },
        text = {
            Column {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = DotaTextPrimary, fontSize = 14.sp),
                    cursorBrush = SolidColor(DotaCrimson),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DotaDeepNight, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    decorationBox = { inner ->
                        Box {
                            if (query.isBlank()) Text("Buscar herói...", color = DotaTextSecondary)
                            inner()
                        }
                    }
                )
                LazyColumn(modifier = Modifier.height(320.dp)) {
                    item {
                        TextButton(onClick = { onSelect(null) }) { Text("Remover favorito") }
                    }
                    items(filteredHeroes, key = HeroProfile::id) { hero ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(hero.id) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = hero.imageUrl,
                                contentDescription = hero.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                hero.name,
                                color = if (hero.id == selectedId) DotaGold else DotaTextPrimary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar", color = DotaGold) } },
        containerColor = DotaSurface
    )
}

@Composable
private fun ProfileCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CrimsonDarkCardBg)
            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(14.dp))
            .padding(14.dp),
        content = content
    )
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        color = DotaTextPrimary,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
    )
}

@Composable
private fun EmptyProfileCard(message: String, onClick: () -> Unit) {
    ProfileCard {
        Text(message, color = DotaTextSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        ProfileAction("Abrir", onClick)
    }
}

@Composable
private fun ProfileAction(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CrimsonButtonGradient)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = DotaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun ProfileRow(title: String, detail: String, actionLabel: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CrimsonDarkCardBg)
            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = DotaTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(detail, color = DotaTextSecondary, fontSize = 10.sp)
        }
        Text(actionLabel, color = DotaGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun ProfileHeroRow(hero: HeroProfile, onClick: () -> Unit, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CrimsonDarkCardBg)
            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = hero.imageUrl,
            contentDescription = hero.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(7.dp))
        )
        Spacer(Modifier.width(10.dp))
        Text(hero.name, color = DotaTextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text("♥", color = DotaCrimson, fontSize = 20.sp, modifier = Modifier.clickable(onClick = onRemove).padding(6.dp))
    }
}

private fun normalizeSearch(value: String): String =
    java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase(java.util.Locale.ROOT)
