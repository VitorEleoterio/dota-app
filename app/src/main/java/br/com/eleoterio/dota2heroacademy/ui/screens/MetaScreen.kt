package br.com.eleoterio.dota2heroacademy.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBackdrop
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBottomNavBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBrandTopBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonButtonGradient
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonCardBorder
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonDarkCardBg
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonWinGreen
import br.com.eleoterio.dota2heroacademy.ui.components.HeroData
import br.com.eleoterio.dota2heroacademy.ui.components.RankBorderColor
import br.com.eleoterio.dota2heroacademy.ui.components.SampleHeroes
import br.com.eleoterio.dota2heroacademy.ui.components.toHeroData
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaSurface
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary

@Composable
fun MetaScreen(
    onHeroClick: (String) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    heroes: List<HeroProfile> = emptyList()
) {
    var selectedChip by rememberSaveable { mutableStateOf("Escolhas + banimentos") }
    val chips = listOf("Escolhas + banimentos", "Mais escolhidos", "Mais banidos")

    val rankedHeroes = remember(heroes, selectedChip) {
        if (heroes.isEmpty()) {
            val samples = listOf("Invoker", "Axe", "Pudge", "Lina", "Crystal Maiden").map { SampleHeroes.byName(it) }
            when (selectedChip) {
                "Mais escolhidos" -> samples.sortedByDescending(HeroData::picksCount)
                "Mais banidos" -> samples.sortedByDescending(HeroData::bansCount)
                else -> samples.sortedByDescending { it.picksCount + it.bansCount }
            }
        } else {
            heroes.sortedByDescending {
                when (selectedChip) {
                    "Mais escolhidos" -> it.professionalPicks
                    "Mais banidos" -> it.professionalBans
                    else -> it.professionalPicks + it.professionalBans
                }
            }
                .take(6)
                .map { it.toHeroData() }
        }
    }
    val maxPicks = rankedHeroes.maxOfOrNull(HeroData::picksCount)?.coerceAtLeast(1) ?: 1
    val maxBans = rankedHeroes.maxOfOrNull(HeroData::bansCount)?.coerceAtLeast(1) ?: 1

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 0, onSelect = onNavigateTab) }
    ) { innerPadding ->
        CrimsonBackdrop(flamesAlpha = 0.12f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
            ) {
                CrimsonBrandTopBar()

                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Meta Atual",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 28.sp
                                ),
                                color = DotaTextPrimary
                            )
                            Text(
                                if (heroes.isEmpty()) "Dados demonstrativos" else "Dados OpenDota",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DotaCrimson
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(DotaSurface)
                                .border(1.dp, DotaGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(7.dp).clip(CircleShape).background(DotaGold))
                            Spacer(Modifier.width(6.dp))
                            Text("Patch não informado", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DotaGold)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        chips.forEach { label ->
                            val isSelected = selectedChip == label
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) CrimsonButtonGradient
                                        else Brush.horizontalGradient(listOf(DotaSurface, DotaSurface))
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) DotaGold.copy(alpha = 0.45f) else CrimsonCardBorder,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { selectedChip = label }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    label,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else DotaTextSecondary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (heroes.isEmpty()) {
                            "Exemplo visual — sem dados profissionais disponíveis"
                        } else {
                            "Contagens profissionais reportadas pelo OpenDota"
                        },
                        fontSize = 12.sp,
                        color = DotaTextSecondary
                    )
                    Spacer(Modifier.height(12.dp))

                    rankedHeroes.forEachIndexed { idx, hero ->
                        MetaProRow(
                            rank = idx + 1,
                            hero = hero,
                            pickScale = hero.picksCount.toFloat() / maxPicks,
                            banScale = hero.bansCount.toFloat() / maxBans,
                            onClick = { onHeroClick(hero.name) }
                        )
                        Spacer(Modifier.height(9.dp))
                    }

                    Spacer(Modifier.height(10.dp))

                    // Gráfico agrupado de escolhas e banimentos
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CrimsonDarkCardBg)
                            .border(1.dp, CrimsonCardBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Escolhas x banimentos",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DotaTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(DotaCrimson))
                                Spacer(Modifier.width(4.dp))
                                Text("Escolhas", fontSize = 11.sp, color = DotaTextSecondary)
                                Spacer(Modifier.width(12.dp))
                                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF7B808E)))
                                Spacer(Modifier.width(4.dp))
                                Text("Banimentos", fontSize = 11.sp, color = DotaTextSecondary)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        val chartData = rankedHeroes.map { hero ->
                            Triple(
                                hero.name.take(8),
                                hero.picksCount.toFloat() / maxPicks,
                                hero.bansCount.toFloat() / maxBans
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                            Column(
                                modifier = Modifier.height(104.dp).padding(end = 6.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("100%", fontSize = 9.sp, color = DotaTextSecondary)
                                Text("75%", fontSize = 9.sp, color = DotaTextSecondary)
                                Text("50%", fontSize = 9.sp, color = DotaTextSecondary)
                                Text("0%", fontSize = 9.sp, color = DotaTextSecondary)
                            }
                            Canvas(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(104.dp)
                            ) {
                                listOf(0.05f, 0.36f, 0.67f, 0.98f).forEach { yFrac ->
                                    drawLine(
                                        color = Color(0xFF262A34),
                                        start = Offset(0f, size.height * yFrac),
                                        end = Offset(size.width, size.height * yFrac),
                                        strokeWidth = 1f
                                    )
                                }
                                val groupWidth = size.width / chartData.size
                                val barW = groupWidth * 0.24f
                                chartData.forEachIndexed { idx, (_, pick, ban) ->
                                    val startX = idx * groupWidth + groupWidth * 0.22f
                                    val pH = size.height * pick.coerceIn(0f, 1f) * 0.92f
                                    val bH = size.height * ban.coerceIn(0f, 1f) * 0.92f
                                    drawRoundRect(
                                        color = Color(0xFFE03E36),
                                        topLeft = Offset(startX, size.height - pH),
                                        size = Size(barW, pH),
                                        cornerRadius = CornerRadius(4f, 4f)
                                    )
                                    drawRoundRect(
                                        color = Color(0xFF6B7080),
                                        topLeft = Offset(startX + barW + 4f, size.height - bH),
                                        size = Size(barW, bH),
                                        cornerRadius = CornerRadius(4f, 4f)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 28.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            chartData.forEach { (label, _, _) ->
                                Text(label, fontSize = 10.sp, color = DotaTextSecondary)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            if (heroes.isEmpty()) {
                                "Fonte: valores ilustrativos"
                            } else {
                                "OpenDota heroStats • período e patch não informados • escala relativa"
                            },
                            fontSize = 11.sp,
                            color = DotaTextSecondary
                        )
                        Text("›", color = DotaTextSecondary, fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun MetaProRow(
    rank: Int,
    hero: HeroData,
    pickScale: Float,
    banScale: Float,
    onClick: () -> Unit
) {
    val accent = RankBorderColor(rank)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        if (rank <= 3) accent.copy(alpha = 0.20f) else CrimsonDarkCardBg,
                        CrimsonDarkCardBg
                    )
                )
            )
            .border(1.dp, accent.copy(alpha = if (rank <= 3) 0.7f else 0.9f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            rank.toString(),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = accent,
            modifier = Modifier.width(22.dp)
        )
        if (hero.portraitUrl.isNullOrBlank()) {
            Image(
                painter = painterResource(id = hero.portraitRes),
                contentDescription = hero.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            )
        } else {
            AsyncImage(
                model = hero.portraitUrl,
                contentDescription = hero.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
            )
        }
        Spacer(Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(hero.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = DotaTextPrimary)
            Text(
                "${hero.role} • ${hero.attribute.shortLabel}",
                fontSize = 11.sp,
                color = DotaTextSecondary
            )
        }
        Column(modifier = Modifier.width(116.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            MetricBarRow("ESC.", pickScale, DotaCrimson, hero.picksCount.toString())
            MetricBarRow("BAN.", banScale, Color(0xFF7D8291), hero.bansCount.toString())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("TV PÚB.", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = DotaTextSecondary, modifier = Modifier.width(36.dp))
                Spacer(Modifier.weight(1f))
                Text(
                    "▲ ${String.format("%.1f", hero.winRateValue * 100).replace('.', ',')}%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = CrimsonWinGreen
                )
            }
        }
    }
}

@Composable
private fun MetricBarRow(label: String, fraction: Float, barColor: Color, valueText: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = DotaTextSecondary, modifier = Modifier.width(28.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF282C36))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.05f, 1f))
                    .height(4.dp)
                    .background(barColor, RoundedCornerShape(2.dp))
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(valueText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DotaTextPrimary, modifier = Modifier.width(34.dp))
    }
}
