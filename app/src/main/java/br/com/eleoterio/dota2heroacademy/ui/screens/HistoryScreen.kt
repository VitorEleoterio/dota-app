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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.R
import br.com.eleoterio.dota2heroacademy.ui.components.AttrIntelligenceColor
import br.com.eleoterio.dota2heroacademy.ui.components.AttrStrengthColor
import br.com.eleoterio.dota2heroacademy.ui.components.BackArrowIcon
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBackdrop
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonBottomNavBar
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonCardBorder
import br.com.eleoterio.dota2heroacademy.ui.components.CrimsonDarkCardBg
import br.com.eleoterio.dota2heroacademy.ui.components.SampleHeroes
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary

@Composable
fun HistoryScreen(
    heroName: String = "Invoker",
    onBack: () -> Unit = {},
    onSelectHero: (String) -> Unit = {},
    onNavigateTab: (Int) -> Unit = {},
    profile: HeroProfile? = null
) {
    val hero = remember(heroName) { SampleHeroes.byName(heroName) }
    val displayedName = profile?.name ?: heroName
    val displayedLore = profile?.lore?.takeIf(String::isNotBlank)
        ?: if (hero.name.equals(heroName, ignoreCase = true)) hero.lore
        else "História oficial indisponível enquanto os dados OpenDota não carregam."
    var expandedLore by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = DotaDeepNight,
        bottomBar = { CrimsonBottomNavBar(selectedIndex = 1, onSelect = onNavigateTab) }
    ) { innerPadding ->
        CrimsonBackdrop(flamesAlpha = 0.08f) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
            ) {
            Box(modifier = Modifier.fillMaxWidth().height(230.dp)) {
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
                                0.0f to Color.Black.copy(alpha = 0.5f),
                                0.55f to Color.Transparent,
                                1.0f to DotaDeepNight
                            )
                        )
                )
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
                    Text(
                        text = "História e Relações • $displayedName",
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DotaTextPrimary
                    )
                    Text("•••", color = DotaTextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                }

                // Badge HISTÓRIA centralizado sobre o gradiente
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF7B4C11), Color(0xFFB57822), Color(0xFF7B4C11))))
                        .border(1.dp, DotaGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 18.dp, vertical = 5.dp)
                ) {
                    Text(
                        "HISTÓRIA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp,
                        color = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = displayedLore,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp, lineHeight = 19.sp),
                    color = DotaTextPrimary.copy(alpha = 0.90f),
                    maxLines = if (expandedLore) Int.MAX_VALUE else 5,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (expandedLore) "Ler menos" else "Ler mais",
                    color = DotaGold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { expandedLore = !expandedLore }
                )

                Spacer(Modifier.height(22.dp))

                // Cabeçalho Relações
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Relações",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = DotaTextPrimary
                        )
                        Text(
                            "Atalhos visuais • OpenDota não publica relações de lore",
                            style = MaterialTheme.typography.bodySmall,
                            color = DotaTextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Grafo visual de conexões com Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height * 0.44f)
                        val nodes = listOf(
                            Offset(size.width * 0.16f, size.height * 0.22f) to DotaGold,
                            Offset(size.width * 0.84f, size.height * 0.22f) to DotaGold,
                            Offset(size.width * 0.16f, size.height * 0.62f) to AttrIntelligenceColor,
                            Offset(size.width * 0.84f, size.height * 0.62f) to AttrStrengthColor,
                            Offset(size.width * 0.50f, size.height * 0.84f) to DotaGold
                        )
                        nodes.forEach { (pt, color) ->
                            drawLine(color = color.copy(alpha = 0.72f), start = c, end = pt, strokeWidth = 4f)
                            drawCircle(color = color, radius = 6f, center = Offset((c.x + pt.x) / 2f, (c.y + pt.y) / 2f))
                        }
                    }

                    // Nós periféricos
                    RelationNode("Axe", R.drawable.axe_oficial, DotaGold, Modifier.align(Alignment.TopStart).offset(x = 18.dp, y = 20.dp)) { onSelectHero("Axe") }
                    RelationNode("Anti-Mage", R.drawable.anti_mage_oficial, DotaGold, Modifier.align(Alignment.TopEnd).offset(x = (-14).dp, y = 20.dp)) { onSelectHero("Anti-Mage") }
                    RelationNode("Crystal Maiden", R.drawable.crystal_maiden_oficial, AttrIntelligenceColor, Modifier.align(Alignment.CenterStart).offset(x = 4.dp, y = 20.dp)) { onSelectHero("Crystal Maiden") }
                    RelationNode("Lina", R.drawable.lina_oficial, AttrStrengthColor, Modifier.align(Alignment.CenterEnd).offset(x = (-18).dp, y = 20.dp)) { onSelectHero("Lina") }
                    RelationNode("Pudge", R.drawable.pudge_oficial, DotaGold, Modifier.align(Alignment.BottomCenter).offset(y = (-4).dp)) { onSelectHero("Pudge") }

                    // Nó central
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.offset(y = (-12).dp)) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, DotaGold, CircleShape)
                                .background(DotaDeepNight)
                        ) {
                            if (profile?.imageUrl?.isNotBlank() == true) {
                                AsyncImage(
                                    model = profile.imageUrl,
                                    contentDescription = displayedName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = hero.portraitRes),
                                    contentDescription = displayedName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                // Legenda
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    LegendDot("Família", DotaGold, isDiamond = false)
                    LegendDot("Rivais", AttrStrengthColor, isDiamond = true)
                    LegendDot("Aliados", AttrIntelligenceColor, isDiamond = false)
                }

                Spacer(Modifier.height(16.dp))

                // Card de citação
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CrimsonDarkCardBg)
                        .border(1.dp, CrimsonCardBorder, RoundedCornerShape(14.dp))
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("“", fontSize = 34.sp, color = DotaGold, fontWeight = FontWeight.Bold, lineHeight = 28.sp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            hero.quote.replace("“", "").replace("”", ""),
                            color = DotaTextPrimary,
                            fontStyle = FontStyle.Italic,
                            lineHeight = 20.sp,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("— ${hero.name}", color = DotaTextSecondary, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
        }
    }
}

@Composable
private fun RelationNode(
    name: String,
    imageRes: Int,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(2.dp, borderColor, CircleShape)
        )
        Spacer(Modifier.height(3.dp))
        Text(name, fontSize = 9.sp, color = DotaTextPrimary, maxLines = 1)
    }
}

@Composable
private fun LegendDot(label: String, color: Color, isDiamond: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(8.dp)
                .then(if (isDiamond) Modifier.rotate(45f) else Modifier.clip(CircleShape))
                .background(color)
        )
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, color = DotaTextSecondary)
    }
}
