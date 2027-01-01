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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.ui.components.AttrAgilityColor
import br.com.eleoterio.dota2heroacademy.ui.components.AttrIntelligenceColor
import br.com.eleoterio.dota2heroacademy.ui.components.AttrStrengthColor
import br.com.eleoterio.dota2heroacademy.ui.components.AttrUniversalColor
import br.com.eleoterio.dota2heroacademy.ui.components.AttributeMiniIcon
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBackdrop
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBottomNavBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonButtonGradient
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonCardBorder
import br.com.eleoterio.dota2heroacademy.ui.components.FilterSlidersIcon
import br.com.eleoterio.dota2heroacademy.ui.components.HeroData
import br.com.eleoterio.dota2heroacademy.ui.components.SampleHeroes
import br.com.eleoterio.dota2heroacademy.ui.components.SearchIcon
import br.com.eleoterio.dota2heroacademy.ui.components.toHeroData
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaSurface
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary

@Composable
fun HeroesScreen(
    onHeroClick: (String) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    heroes: List<HeroProfile> = emptyList(),
    isLoading: Boolean = false,
    errorMessage: String? = null
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Todos") }

    val filters = listOf(
        "Todos" to DotaTextPrimary,
        "Força" to AttrStrengthColor,
        "Agilidade" to AttrAgilityColor,
        "Inteligência" to AttrIntelligenceColor,
        "Universal" to AttrUniversalColor
    )

    val sourceHeroes = remember(heroes) {
        heroes.map { it.toHeroData() }.ifEmpty { SampleHeroes.all }
    }
    val filteredHeroes = sourceHeroes.filter { hero ->
        val matchesAttr = selectedFilter == "Todos" || hero.attribute.label == selectedFilter
        val matchesQuery = searchQuery.isBlank() || hero.name.contains(searchQuery.trim(), ignoreCase = true)
        matchesAttr && matchesQuery
    }

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 1, onSelect = onNavigateTab) }
    ) { innerPadding ->
        CrimsonBackdrop(flamesAlpha = 0.11f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Heróis",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp
                            ),
                            color = DotaTextPrimary
                        )
                        Text(
                            text = if (heroes.isNotEmpty()) {
                                "${heroes.size} heróis • OpenDota"
                            } else if (isLoading) {
                                "Carregando catálogo..."
                            } else {
                                "Dados demonstrativos • OpenDota indisponível"
                            },
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = DotaTextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DotaSurface)
                            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        FilterSlidersIcon(DotaTextPrimary, Modifier.size(20.dp))
                    }
                }

                if (errorMessage != null) {
                    Text(
                        "OpenDota indisponível: $errorMessage",
                        color = Color(0xFFFF9A91),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Barra de busca estilizada Crimson
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF14171D))
                        .border(1.dp, CrimsonCardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SearchIcon(DotaTextSecondary, Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                "Buscar herói...",
                                color = DotaTextSecondary,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(color = DotaTextPrimary, fontSize = 14.sp),
                            cursorBrush = SolidColor(DotaCrimson),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(22.dp)
                            .background(DotaCrimson.copy(alpha = 0.85f))
                    )
                    Spacer(Modifier.width(10.dp))
                    FilterSlidersIcon(DotaCrimson, Modifier.size(18.dp))
                }

                Spacer(Modifier.height(14.dp))

                // Abas de atributos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { (label, iconColor) ->
                        val isSelected = selectedFilter == label
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) CrimsonButtonGradient
                                    else Brush.verticalGradient(listOf(Color(0xFF171A21), Color(0xFF12141A)))
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) DotaGold.copy(alpha = 0.45f) else CrimsonCardBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedFilter = label }
                                .padding(vertical = 10.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AttributeMiniIcon(
                                type = label,
                                tint = if (isSelected) Color.White else iconColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                maxLines = 1,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else DotaTextSecondary
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Grade 2 colunas de retratos oficiais
                val rows = filteredHeroes.chunked(2)
                rows.forEach { rowHeroes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowHeroes.forEach { hero ->
                            HeroCatalogCard(
                                hero = hero,
                                onClick = { onHeroClick(hero.name) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowHeroes.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                if (filteredHeroes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Nenhum herói encontrado.",
                            color = DotaTextSecondary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCatalogCard(
    hero: HeroData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(204.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(DotaSurface)
            .border(1.dp, hero.attribute.color.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        if (!hero.portraitUrl.isNullOrBlank()) {
            AsyncImage(
                model = hero.portraitUrl,
                contentDescription = hero.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(104.dp)
            )
        } else {
            Image(
                painter = painterResource(id = hero.portraitRes),
                contentDescription = hero.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(104.dp)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A1D23), Color(0xFF111318))
                    )
                )
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AttributeMiniIcon(
                    type = hero.attribute.label,
                    tint = hero.attribute.color,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = hero.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    ),
                    color = DotaTextPrimary,
                    maxLines = 1
                )
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(hero.attribute.color)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = hero.attribute.label,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = DotaTextSecondary
                )
            }
        }
    }
}
