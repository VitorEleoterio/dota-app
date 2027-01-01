package br.com.eleoterio.dota2heroacademy.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.R
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimsonGlow
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaHeroAcademyTheme
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaSurface
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary

private enum class NavIconType { HOME, HEROES, TEAMS, PROFILE }
private enum class StatIconType { TROPHY, TARGET, CHART }

private data class MetaHero(
    val rank: Int, val name: String, val attribute: String,
    val percent: String, val picksBans: String, val imageRes: Int, val accent: Color,
    val imageUrl: String? = null
)

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onOpenHeroes: () -> Unit = {},
    onOpenMeta: () -> Unit = {},
    onOpenHero: (String) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    heroes: List<HeroProfile> = emptyList()
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(DotaCrimsonGlow, MaterialTheme.colorScheme.background, DotaDeepNight)
    )
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { DotaBottomNavigationBar(onNavigateTab) }
    ) { innerPadding ->
        Box(Modifier.fillMaxSize().background(backgroundBrush).padding(innerPadding)) {
            Image(
                painter = painterResource(id = R.drawable.fundo_chamas),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.5f)
            )
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                TopBar()
                Spacer(Modifier.height(8.dp))
                Text(
                    text = buildAnnotatedString {
                        append("Dota Hero\n")
                        withStyle(SpanStyle(brush = Brush.horizontalGradient(listOf(Color(0xFFC1271F), Color(0xFFE86A2C), Color(0xFFF0B84A))))) { append("Academy") }
                    },
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 40.sp, lineHeight = 43.sp, fontWeight = FontWeight.ExtraBold
                    ),
                    color = DotaTextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Domine o campo de batalha.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = DotaTextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Box(Modifier.width(42.dp).height(3.dp).background(DotaGold, RoundedCornerShape(2.dp)))
                Spacer(Modifier.height(8.dp))
                FeaturedGuideCard(onOpenHeroes = onOpenHeroes)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Meta atual",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = DotaTextPrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.width(34.dp).height(3.dp).background(DotaCrimson, RoundedCornerShape(2.dp)))
                    Spacer(Modifier.weight(1f))
                    Text("Ver tudo  ›", style = MaterialTheme.typography.labelLarge, color = DotaGold, modifier = Modifier.clickable(onClick = onOpenMeta))
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    if (heroes.isEmpty()) {
                        "Dados demonstrativos • valores não conectados ao OpenDota"
                    } else {
                        "Taxa de vitória pública • escolhas e banimentos profissionais"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = DotaTextSecondary
                )
                Spacer(Modifier.height(14.dp))
                val sampleHeroes = listOf(
                    MetaHero(1, "Invoker", "Inteligência", "78,4%", "Escolhas 128 • Banimentos 96", R.drawable.invoker_oficial, DotaGold),
                    MetaHero(2, "Axe", "Força", "72,1%", "Escolhas 112 • Banimentos 74", R.drawable.axe_oficial, Color(0xFFB5B9C0)),
                    MetaHero(3, "Crystal Maiden", "Inteligência", "68,9%", "Escolhas 98 • Banimentos 61", R.drawable.crystal_maiden_oficial, Color(0xFFCD7F32)),
                    MetaHero(4, "Pudge", "Força", "65,3%", "Escolhas 91 • Banimentos 88", R.drawable.pudge_oficial, DotaTextSecondary)
                )
                val featuredHeroes = if (heroes.isEmpty()) {
                    sampleHeroes
                } else {
                    heroes.sortedByDescending { it.professionalPicks + it.professionalBans }
                        .take(4)
                        .mapIndexed { index, hero ->
                            val attr = when (hero.primaryAttribute) {
                                "str" -> "Força"
                                "agi" -> "Agilidade"
                                "int" -> "Inteligência"
                                else -> "Universal"
                            }
                            val sample = sampleHeroes.firstOrNull { it.name.equals(hero.name, true) }
                            MetaHero(
                                rank = index + 1,
                                name = hero.name,
                                attribute = attr,
                                percent = String.format(java.util.Locale.ROOT, "%.1f%%", hero.publicWinRate * 100f),
                                picksBans = "Escolhas ${hero.professionalPicks} • Banimentos ${hero.professionalBans}",
                                imageRes = sample?.imageRes ?: R.drawable.invoker_oficial,
                                accent = sample?.accent ?: DotaGold,
                                imageUrl = hero.imageUrl
                            )
                        }
                }
                featuredHeroes.forEach { hero ->
                    MetaHeroRow(hero, onClick = { onOpenHero(hero.name) })
                    Spacer(Modifier.height(10.dp))
                }
                Spacer(Modifier.height(6.dp))
                StatsFooter(heroes.size, heroes.isNotEmpty())
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TopBar() {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(id = R.drawable.emblema_crimson),
            contentDescription = "Emblema Dota Hero Academy",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(42.dp)
        )
        Spacer(Modifier.width(9.dp))
        Column {
            Text(
                "DOTA",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp, fontWeight = FontWeight.Bold),
                color = DotaGold
            )
            Text(
                "HERO",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 18.sp),
                color = DotaTextPrimary
            )
            Text(
                "ACADEMY",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                color = DotaTextSecondary
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.size(38.dp).clip(CircleShape)
                .background(DotaSurface).border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            BellIcon(DotaTextPrimary, Modifier.size(19.dp))
            Box(
                Modifier.size(8.dp).align(Alignment.TopEnd).clip(CircleShape).background(DotaCrimson)
            )
        }
        Spacer(Modifier.width(10.dp))
        Image(
            painter = painterResource(id = R.drawable.invoker_oficial),
            contentDescription = "Perfil",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(40.dp).clip(CircleShape)
                .border(1.5.dp, DotaGold, CircleShape)
        )
    }
}

@Composable
private fun FeaturedGuideCard(onOpenHeroes: () -> Unit = {}) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DotaSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(182.dp)) {
            Image(
                painter = painterResource(id = R.drawable.invoker_destaque),
                contentDescription = "Invoker, retrato oficial",
                contentScale = ContentScale.Crop,
                alignment = Alignment.CenterEnd,
                modifier = Modifier.fillMaxSize()
            )
            // Transição suave: a imagem dissolve nas bordas e ambienta com a tela
            Column(Modifier.align(Alignment.CenterStart).padding(18.dp).fillMaxWidth(0.68f)) {
                Box(
                    Modifier.clip(RoundedCornerShape(6.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF6B4A12), Color(0xFF3A2A0E))))
                        .border(1.dp, DotaGold.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        "GUIA EM DESTAQUE",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.Bold),
                        color = DotaGold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Invoker",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DotaTextPrimary
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "O mestre dos elementos. Aprenda a dominar 10 habilidades.",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    color = DotaTextSecondary
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier.height(44.dp).clip(RoundedCornerShape(11.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF8E1614), Color(0xFFB81E1E), Color(0xFFD92B24), Color(0xFFA31610))))
                        .border(1.dp, DotaGold.copy(alpha = 0.55f), RoundedCornerShape(11.dp))
                        .clickable(onClick = onOpenHeroes)
                        .padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Ver heróis", style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold))
                    Spacer(Modifier.width(12.dp))
                    Box(
                        Modifier.size(20.dp).clip(CircleShape)
                            .border(1.2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.size(11.dp)) {
                            val stroke = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            drawLine(Color.White, Offset(size.width * 0.18f, size.height * 0.5f), Offset(size.width * 0.78f, size.height * 0.5f), strokeWidth = 2.2f, cap = StrokeCap.Round)
                            drawPath(Path().apply {
                                moveTo(size.width * 0.55f, size.height * 0.24f)
                                lineTo(size.width * 0.82f, size.height * 0.5f)
                                lineTo(size.width * 0.55f, size.height * 0.76f)
                            }, Color.White, style = stroke)
                        }
                    }
                }
            }
                    }
                }
    }
}

@Composable
private fun MetaHeroRow(hero: MetaHero, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, hero.accent.copy(alpha = 0.65f))
    ) {
        Row(
            Modifier.fillMaxWidth().background(
                Brush.horizontalGradient(
                    listOf(hero.accent.copy(alpha = 0.22f), hero.accent.copy(alpha = 0.07f), DotaSurface, DotaSurface)
                )
            ).padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                hero.rank.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = hero.accent,
                modifier = Modifier.width(28.dp)
            )
            if (!hero.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = hero.imageUrl,
                    contentDescription = hero.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(48.dp).clip(CircleShape).border(1.5.dp, hero.accent, CircleShape)
                )
            } else {
                Image(
                    painter = painterResource(id = hero.imageRes),
                    contentDescription = hero.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                        .border(1.5.dp, hero.accent, CircleShape)
                )
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    hero.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = DotaTextPrimary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(if (hero.attribute == "Força") DotaCrimson else Color(0xFF3E9BE9)))
                    Spacer(Modifier.width(6.dp))
                    Text(hero.attribute, style = MaterialTheme.typography.bodySmall, color = DotaTextSecondary)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    hero.percent,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DotaGold
                )
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier.width(92.dp).height(4.dp).clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                ) {
                    Box(
                        Modifier.fillMaxWidth(hero.percent.replace(",", ".").removeSuffix("%").toFloat() / 100f)
                            .height(4.dp).background(DotaCrimson, RoundedCornerShape(2.dp))
                    )
                }
                Spacer(Modifier.height(5.dp))
                Text(hero.picksBans, style = MaterialTheme.typography.labelSmall, color = DotaTextSecondary)
            }
        }
    }
}

@Composable
private fun StatsFooter(heroCount: Int, hasLiveData: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StatBox(
            StatIconType.TROPHY,
            if (hasLiveData) "API" else "—",
            if (hasLiveData) "Fonte OpenDota" else "Dados ilustrativos",
            Modifier.weight(1f)
        )
        StatBox(
            StatIconType.TARGET,
            if (hasLiveData) heroCount.toString() else "—",
            if (hasLiveData) "Heróis carregados" else "Heróis disponíveis",
            Modifier.weight(1f)
        )
        StatBox(
            StatIconType.CHART,
            if (hasLiveData) "Atual" else "—",
            if (hasLiveData) "Contagens API" else "Dados profissionais",
            Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatBox(icon: StatIconType, value: String, label: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DotaSurface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatIcon(icon, DotaGold, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = DotaTextPrimary
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = DotaTextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun DotaBottomNavigationBar(onNavigateTab: (Int) -> Unit = {}) {
    Column {
        HorizontalDivider(thickness = 1.dp, color = DotaCrimson.copy(alpha = 0.35f))
        Row(
            Modifier.fillMaxWidth().background(
                Brush.verticalGradient(listOf(Color(0xFF171017), DotaDeepNight))
            ).padding(top = 8.dp, bottom = 22.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                Triple("Início", NavIconType.HOME, true),
                Triple("Heróis", NavIconType.HEROES, false),
                Triple("Times", NavIconType.TEAMS, false),
                Triple("Perfil", NavIconType.PROFILE, false)
            )
            items.forEachIndexed { idx, (label, iconType, isSelected) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(76.dp).clickable { onNavigateTab(idx) }) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp, 34.dp)) {
                        if (isSelected) {
                            Box(
                                Modifier.size(52.dp, 34.dp).background(
                                    Brush.radialGradient(
                                        listOf(DotaCrimson.copy(alpha = 0.55f), DotaCrimson.copy(alpha = 0.18f), Color.Transparent)
                                    )
                                )
                            )
                            Box(
                                Modifier.width(44.dp).height(3.dp).align(Alignment.TopCenter)
                                    .background(DotaCrimson, RoundedCornerShape(2.dp))
                            )
                        }
                        NavIcon(
                            iconType,
                            if (isSelected) Color(0xFFFF4A3D) else DotaTextSecondary,
                            Modifier.size(24.dp)
                        )
                    }
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                        color = if (isSelected) Color(0xFFFF4A3D) else DotaTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun NavIcon(type: NavIconType, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width; val h = size.height
        when (type) {
            NavIconType.HOME -> drawPath(Path().apply {
                moveTo(w * 0.18f, h * 0.48f); lineTo(w * 0.50f, h * 0.20f); lineTo(w * 0.82f, h * 0.48f)
                moveTo(w * 0.28f, h * 0.44f); lineTo(w * 0.28f, h * 0.80f)
                lineTo(w * 0.72f, h * 0.80f); lineTo(w * 0.72f, h * 0.44f)
            }, tint, style = stroke)
            NavIconType.HEROES -> drawPath(Path().apply {
                moveTo(w * 0.20f, h * 0.82f); lineTo(w * 0.74f, h * 0.28f)
                moveTo(w * 0.80f, h * 0.82f); lineTo(w * 0.26f, h * 0.28f)
                moveTo(w * 0.62f, h * 0.20f); lineTo(w * 0.82f, h * 0.20f); lineTo(w * 0.82f, h * 0.40f)
                moveTo(w * 0.38f, h * 0.20f); lineTo(w * 0.18f, h * 0.20f); lineTo(w * 0.18f, h * 0.40f)
            }, tint, style = stroke)
            NavIconType.TEAMS -> {
                drawCircle(tint, w * 0.14f, Offset(w * 0.36f, h * 0.34f), style = stroke)
                drawCircle(tint, w * 0.11f, Offset(w * 0.68f, h * 0.38f), style = stroke)
                drawPath(Path().apply {
                    moveTo(w * 0.16f, h * 0.78f)
                    quadraticTo(w * 0.36f, h * 0.52f, w * 0.56f, h * 0.78f)
                }, tint, style = stroke)
                drawPath(Path().apply {
                    moveTo(w * 0.56f, h * 0.76f)
                    quadraticTo(w * 0.70f, h * 0.56f, w * 0.84f, h * 0.76f)
                }, tint, style = stroke)
            }
            NavIconType.PROFILE -> {
                drawCircle(tint, w * 0.17f, Offset(w * 0.50f, h * 0.34f), style = stroke)
                drawPath(Path().apply {
                    moveTo(w * 0.20f, h * 0.80f)
                    quadraticTo(w * 0.50f, h * 0.52f, w * 0.80f, h * 0.80f)
                }, tint, style = stroke)
            }
        }
    }
}


@Composable
private fun BellIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width; val h = size.height
        drawPath(Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            quadraticTo(w * 0.78f, h * 0.20f, w * 0.78f, h * 0.52f)
            lineTo(w * 0.84f, h * 0.72f); lineTo(w * 0.16f, h * 0.72f); lineTo(w * 0.22f, h * 0.52f)
            quadraticTo(w * 0.22f, h * 0.20f, w * 0.50f, h * 0.14f)
        }, tint, style = stroke)
        drawArc(tint, 0f, 180f, false, Offset(w * 0.40f, h * 0.72f), Size(w * 0.20f, h * 0.18f), style = stroke)
        drawCircle(tint, w * 0.045f, Offset(w * 0.50f, h * 0.10f))
    }
}

@Composable
private fun StatIcon(type: StatIconType, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width; val h = size.height
        when (type) {
            StatIconType.TROPHY -> {
                drawPath(Path().apply {
                    moveTo(w * 0.28f, h * 0.16f); lineTo(w * 0.72f, h * 0.16f); lineTo(w * 0.68f, h * 0.52f)
                    quadraticTo(w * 0.62f, h * 0.66f, w * 0.50f, h * 0.66f)
                    quadraticTo(w * 0.38f, h * 0.66f, w * 0.32f, h * 0.52f); close()
                    moveTo(w * 0.28f, h * 0.24f); quadraticTo(w * 0.08f, h * 0.28f, w * 0.20f, h * 0.48f)
                    moveTo(w * 0.72f, h * 0.24f); quadraticTo(w * 0.92f, h * 0.28f, w * 0.80f, h * 0.48f)
                    moveTo(w * 0.50f, h * 0.66f); lineTo(w * 0.50f, h * 0.80f)
                    moveTo(w * 0.32f, h * 0.86f); lineTo(w * 0.68f, h * 0.86f)
                }, tint, style = stroke)
            }
            StatIconType.TARGET -> {
                drawCircle(tint, w * 0.38f, center, style = stroke)
                drawCircle(tint, w * 0.24f, center, style = stroke)
                drawCircle(tint, w * 0.09f, center)
            }
            StatIconType.CHART -> {
                drawPath(Path().apply {
                    moveTo(w * 0.16f, h * 0.84f); lineTo(w * 0.84f, h * 0.84f)
                }, tint, style = stroke)
                listOf(0.24f to 0.52f, 0.44f to 0.34f, 0.64f to 0.20f).forEach { (x, top) ->
                    drawRoundRect(tint, Offset(w * x, h * top), Size(w * 0.13f, h * (0.84f - top)), CornerRadius(2f))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    DotaHeroAcademyTheme { HomeScreen() }
}
