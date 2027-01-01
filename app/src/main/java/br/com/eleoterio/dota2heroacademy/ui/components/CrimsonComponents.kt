package br.com.eleoterio.dota2heroacademy.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.eleoterio.dota2heroacademy.R
import br.com.eleoterio.dota2heroacademy.domain.model.HeroProfile
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimson
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimsonGlow
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaGold
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaSurface
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextPrimary
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaTextSecondary

// Cores semânticas adicionais para os atributos e gráficos Crimson
val AttrStrengthColor = Color(0xFFE03E36)
val AttrAgilityColor = Color(0xFF42C767)
val AttrIntelligenceColor = Color(0xFF3FA9F5)
val AttrUniversalColor = Color(0xFFF0B84A)
val CrimsonWinGreen = Color(0xFF42D674)
val CrimsonGoldRank = Color(0xFFE4B44C)
val CrimsonSilverRank = Color(0xFFB5B9C0)
val CrimsonBronzeRank = Color(0xFFCD7F32)
val CrimsonButtonGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF8E1614), Color(0xFFB81E1E), Color(0xFFD92B24), Color(0xFFA31610))
)
val CrimsonDarkCardBg = Color(0xFF13151B)
val CrimsonCardBorder = Color(0xFF2B2F3A)

enum class HeroAttribute(val label: String, val shortLabel: String, val color: Color) {
    STRENGTH("Força", "FOR", AttrStrengthColor),
    AGILITY("Agilidade", "AGI", AttrAgilityColor),
    INTELLIGENCE("Inteligência", "INT", AttrIntelligenceColor),
    UNIVERSAL("Universal", "UNI", AttrUniversalColor)
}

data class HeroData(
    val name: String,
    val title: String,
    val role: String,
    val attribute: HeroAttribute,
    val portraitRes: Int,
    val bannerRes: Int,
    val str: Int,
    val agi: Int,
    val intStat: Int,
    val winRate: String,
    val pickRate: String,
    val banRate: String,
    val matches: Int,
    val picksCount: Int,
    val bansCount: Int,
    val winRateValue: Float,
    val pickRateValue: Float,
    val banRateValue: Float,
    val lore: String,
    val quote: String,
    val portraitUrl: String? = null
)

object SampleHeroes {
    val all: List<HeroData> = listOf(
        HeroData(
            name = "Invoker",
            title = "O Mestre dos Elementos",
            role = "Meio",
            attribute = HeroAttribute.INTELLIGENCE,
            portraitRes = R.drawable.invoker_oficial,
            bannerRes = R.drawable.invoker_recorte,
            str = 8, agi = 9, intStat = 22,
            winRate = "52,7%", pickRate = "18,4%", banRate = "12,1%", matches = 128,
            picksCount = 128, bansCount = 96,
            winRateValue = 0.542f, pickRateValue = 0.684f, banRateValue = 0.721f,
            lore = "Nascido Kael, um prodígio de rara inteligência, o Invoker dedicou sua vida ao estudo das artes arcanas em busca do conhecimento absoluto. Sua arrogância e sede por poder o levaram a dominar as magias de Quas, Wex e Exort, tornando-o uma das mentes mais perigosas — e imprevisíveis — de todo o campo de batalha.",
            quote = "“Conhecimento é poder.\nE eu possuo todo o conhecimento.”"
        ),
        HeroData(
            name = "Axe",
            title = "O Guerreiro de Red Mist",
            role = "Offlane",
            attribute = HeroAttribute.STRENGTH,
            portraitRes = R.drawable.axe_oficial,
            bannerRes = R.drawable.axe_oficial,
            str = 25, agi = 20, intStat = 18,
            winRate = "52,8%", pickRate = "52,7%", banRate = "41,8%", matches = 112,
            picksCount = 112, bansCount = 74,
            winRateValue = 0.528f, pickRateValue = 0.527f, banRateValue = 0.418f,
            lore = "Mogul Khan ergueu seu machado sobre exércitos inteiros sem recuar um passo. Na vanguarda das batalhas, ele força inimigos a encará-lo enquanto contra-ataca com fúria giratória.",
            quote = "“Eu disse bom dia!”"
        ),
        HeroData(
            name = "Anti-Mage",
            title = "O Flagelo da Magia",
            role = "Carry",
            attribute = HeroAttribute.AGILITY,
            portraitRes = R.drawable.anti_mage_oficial,
            bannerRes = R.drawable.anti_mage_oficial,
            str = 21, agi = 24, intStat = 12,
            winRate = "51,4%", pickRate = "14,2%", banRate = "22,6%", matches = 84,
            picksCount = 84, bansCount = 63,
            winRateValue = 0.514f, pickRateValue = 0.362f, banRateValue = 0.448f,
            lore = "Após ver seu monastério destruído pela feitiçaria, o Anti-Mage jurou erradicar toda forma de magia. Rápido e implacável, ele queima a mana dos inimigos antes de encerrar o duelo.",
            quote = "“A magia será extinta.”"
        ),
        HeroData(
            name = "Crystal Maiden",
            title = "A Donzela de Cristal",
            role = "Suporte",
            attribute = HeroAttribute.INTELLIGENCE,
            portraitRes = R.drawable.crystal_maiden_oficial,
            bannerRes = R.drawable.crystal_maiden_oficial,
            str = 17, agi = 16, intStat = 16,
            winRate = "52,1%", pickRate = "39,6%", banRate = "22,4%", matches = 98,
            picksCount = 98, bansCount = 61,
            winRateValue = 0.521f, pickRateValue = 0.396f, banRateValue = 0.224f,
            lore = "Nascida em terras gélidas, Rylai aprendeu a canalizar tempestades árticas e oferecer mana constante aos aliados em todo o campo de batalha.",
            quote = "“Tão frio quanto o coração da guerra.”"
        ),
        HeroData(
            name = "Pudge",
            title = "O Açougueiro",
            role = "Suporte",
            attribute = HeroAttribute.STRENGTH,
            portraitRes = R.drawable.pudge_oficial,
            bannerRes = R.drawable.pudge_oficial,
            str = 25, agi = 14, intStat = 16,
            winRate = "51,4%", pickRate = "48,9%", banRate = "63,5%", matches = 91,
            picksCount = 91, bansCount = 88,
            winRateValue = 0.514f, pickRateValue = 0.489f, banRateValue = 0.635f,
            lore = "Nas sombras dos campos de batalha, Pudge lança seu gancho sangrento para isolar heróis descuidados e desmantelar a formação adversária.",
            quote = "“Carne fresca!”"
        ),
        HeroData(
            name = "Lina",
            title = "A Caçadora de Fogo",
            role = "Meio",
            attribute = HeroAttribute.INTELLIGENCE,
            portraitRes = R.drawable.lina_oficial,
            bannerRes = R.drawable.lina_oficial,
            str = 20, agi = 23, intStat = 30,
            winRate = "53,6%", pickRate = "44,3%", banRate = "38,7%", matches = 104,
            picksCount = 104, bansCount = 69,
            winRateValue = 0.536f, pickRateValue = 0.443f, banRateValue = 0.387f,
            lore = "Impulsiva e brilhante, Lina domina o fogo puro para vaporizar oponentes com rajadas precisas e velocidade escaldante.",
            quote = "“Sente o calor?”"
        )
    )

    fun byName(name: String): HeroData = all.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: all.first()
}

fun HeroProfile.toHeroData(): HeroData {
    val sample = SampleHeroes.all.firstOrNull { it.name.equals(name, ignoreCase = true) }
    val fallback = sample ?: SampleHeroes.all.first()
    val attribute = when (primaryAttribute.lowercase()) {
        "str" -> HeroAttribute.STRENGTH
        "agi" -> HeroAttribute.AGILITY
        "int" -> HeroAttribute.INTELLIGENCE
        else -> HeroAttribute.UNIVERSAL
    }
    fun rate(value: Float) = String.format(java.util.Locale.ROOT, "%.1f%%", value * 100f)

    return fallback.copy(
        name = name,
        title = sample?.title ?: "Herói do Dota 2",
        role = roles.firstOrNull() ?: "Herói",
        attribute = attribute,
        str = strength,
        agi = agility,
        intStat = intelligence,
        winRate = rate(publicWinRate),
        pickRate = professionalPicks.toString(),
        banRate = professionalBans.toString(),
        matches = publicPicks,
        picksCount = professionalPicks,
        bansCount = professionalBans,
        winRateValue = publicWinRate,
        pickRateValue = 0f,
        banRateValue = 0f,
        lore = sample?.lore.orEmpty(),
        quote = sample?.quote.orEmpty(),
        portraitUrl = imageUrl
    )
}

@Composable
fun CrimsonBackdrop(
    modifier: Modifier = Modifier,
    flamesAlpha: Float = 0.38f,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DotaCrimsonGlow, Color(0xFF0C0D12), DotaDeepNight)
                )
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.fundo_chamas),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(flamesAlpha)
        )
        content()
    }
}

@Composable
fun CrimsonBrandTopBar(
    modifier: Modifier = Modifier,
    onBellClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.emblema_crimson),
            contentDescription = "Emblema Dota Hero Academy",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(38.dp)
        )
        Spacer(Modifier.width(9.dp))
        Column {
            Text(
                "DOTA",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = DotaGold
            )
            Text(
                "HERO",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 16.sp,
                    fontSize = 16.sp
                ),
                color = DotaTextPrimary
            )
            Text(
                "ACADEMY",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.5.sp,
                    fontSize = 9.sp
                ),
                color = DotaTextSecondary
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(DotaSurface)
                .border(1.dp, CrimsonCardBorder, CircleShape)
                .clickable(onClick = onBellClick),
            contentAlignment = Alignment.Center
        ) {
            SmallBellIcon(DotaTextPrimary, Modifier.size(18.dp))
            Box(
                Modifier
                    .size(7.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(DotaCrimson)
            )
        }
    }
}

@Composable
fun CrimsonBottomNavBar(
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = DotaCrimson.copy(alpha = 0.35f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF171017), DotaDeepNight)))
                .navigationBarsPadding()
                .padding(top = 8.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val labels = listOf("Início", "Heróis", "Times", "Perfil")
            labels.forEachIndexed { idx, label ->
                val isSelected = idx == selectedIndex
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .width(76.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelect(idx) }
                        .padding(vertical = 2.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp, 32.dp)) {
                        if (isSelected) {
                            Box(
                                Modifier
                                    .size(52.dp, 32.dp)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                DotaCrimson.copy(alpha = 0.55f),
                                                DotaCrimson.copy(alpha = 0.18f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Box(
                                Modifier
                                    .width(42.dp)
                                    .height(3.dp)
                                    .align(Alignment.TopCenter)
                                    .background(DotaCrimson, RoundedCornerShape(2.dp))
                            )
                        }
                        BottomNavIcon(
                            index = idx,
                            tint = if (isSelected) Color(0xFFFF4A3D) else DotaTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.sp
                        ),
                        color = if (isSelected) Color(0xFFFF4A3D) else DotaTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
fun CrimsonGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showArrow: Boolean = true
) {
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CrimsonButtonGradient)
            .border(1.dp, DotaGold.copy(alpha = 0.50f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = Color.White
            )
            if (showArrow) {
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .border(1.2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    ArrowRightIcon(Color.White, Modifier.size(11.dp))
                }
            }
        }
    }
}

@Composable
fun SparklineChart(
    values: List<Float>,
    color: Color = CrimsonWinGreen,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minVal = values.minOrNull() ?: 0f
        val maxVal = values.maxOrNull() ?: 1f
        val range = (maxVal - minVal).coerceAtLeast(0.01f)
        val stepX = size.width / (values.size - 1)
        val path = Path()
        val fillPath = Path()
        values.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v - minVal) / range) * (size.height * 0.85f) - size.height * 0.08f
            if (idx == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), Color.Transparent))
        )
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun RankBorderColor(rank: Int): Color = when (rank) {
    1 -> CrimsonGoldRank
    2 -> CrimsonSilverRank
    3 -> CrimsonBronzeRank
    else -> CrimsonCardBorder
}

@Composable
fun AttributeMiniIcon(
    type: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = size.minDimension * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (type) {
            "Todos" -> {
                val r = w * 0.16f
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), Size(w * 0.28f, h * 0.28f), CornerRadius(r), style = stroke)
                drawRoundRect(tint, Offset(w * 0.58f, h * 0.14f), Size(w * 0.28f, h * 0.28f), CornerRadius(r), style = stroke)
                drawRoundRect(tint, Offset(w * 0.14f, h * 0.58f), Size(w * 0.28f, h * 0.28f), CornerRadius(r), style = stroke)
                drawRoundRect(tint, Offset(w * 0.58f, h * 0.58f), Size(w * 0.28f, h * 0.28f), CornerRadius(r), style = stroke)
            }
            "Força" -> {
                drawPath(Path().apply {
                    moveTo(w * 0.24f, h * 0.44f); lineTo(w * 0.76f, h * 0.44f)
                    lineTo(w * 0.72f, h * 0.80f); lineTo(w * 0.28f, h * 0.80f); close()
                    moveTo(w * 0.30f, h * 0.44f); lineTo(w * 0.30f, h * 0.24f)
                    moveTo(w * 0.45f, h * 0.44f); lineTo(w * 0.45f, h * 0.18f)
                    moveTo(w * 0.60f, h * 0.44f); lineTo(w * 0.60f, h * 0.22f)
                    moveTo(w * 0.72f, h * 0.44f); lineTo(w * 0.72f, h * 0.30f)
                }, tint, style = stroke)
            }
            "Agilidade" -> {
                drawPath(Path().apply {
                    moveTo(w * 0.20f, h * 0.78f); quadraticTo(w * 0.55f, h * 0.62f, w * 0.82f, h * 0.20f)
                    moveTo(w * 0.38f, h * 0.44f); lineTo(w * 0.70f, h * 0.30f)
                    moveTo(w * 0.16f, h * 0.54f); lineTo(w * 0.56f, h * 0.24f)
                }, tint, style = stroke)
            }
            "Inteligência" -> {
                drawCircle(tint, w * 0.16f, center)
                drawArc(tint, 20f, 140f, false, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.52f), style = stroke)
                drawArc(tint, 200f, 140f, false, Offset(w * 0.12f, h * 0.24f), Size(w * 0.76f, h * 0.52f), style = stroke)
            }
            else -> {
                // Universal estrela
                val star = Path().apply {
                    moveTo(w * 0.50f, h * 0.12f); lineTo(w * 0.62f, h * 0.38f); lineTo(w * 0.90f, h * 0.42f)
                    lineTo(w * 0.68f, h * 0.62f); lineTo(w * 0.74f, h * 0.88f); lineTo(w * 0.50f, h * 0.74f)
                    lineTo(w * 0.26f, h * 0.88f); lineTo(w * 0.32f, h * 0.62f); lineTo(w * 0.10f, h * 0.42f)
                    lineTo(w * 0.38f, h * 0.38f); close()
                }
                drawPath(star, tint)
            }
        }
    }
}

@Composable
private fun BottomNavIcon(index: Int, tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width; val h = size.height
        when (index) {
            0 -> drawPath(Path().apply {
                moveTo(w * 0.18f, h * 0.48f); lineTo(w * 0.50f, h * 0.20f); lineTo(w * 0.82f, h * 0.48f)
                moveTo(w * 0.28f, h * 0.44f); lineTo(w * 0.28f, h * 0.80f)
                lineTo(w * 0.72f, h * 0.80f); lineTo(w * 0.72f, h * 0.44f)
            }, tint, style = stroke)
            1 -> drawPath(Path().apply {
                moveTo(w * 0.20f, h * 0.82f); lineTo(w * 0.74f, h * 0.28f)
                moveTo(w * 0.80f, h * 0.82f); lineTo(w * 0.26f, h * 0.28f)
                moveTo(w * 0.62f, h * 0.20f); lineTo(w * 0.82f, h * 0.20f); lineTo(w * 0.82f, h * 0.40f)
                moveTo(w * 0.38f, h * 0.20f); lineTo(w * 0.18f, h * 0.20f); lineTo(w * 0.18f, h * 0.40f)
            }, tint, style = stroke)
            2 -> {
                drawCircle(tint, w * 0.14f, Offset(w * 0.36f, h * 0.34f), style = stroke)
                drawCircle(tint, w * 0.11f, Offset(w * 0.68f, h * 0.38f), style = stroke)
                drawPath(Path().apply {
                    moveTo(w * 0.16f, h * 0.78f); quadraticTo(w * 0.36f, h * 0.52f, w * 0.56f, h * 0.78f)
                }, tint, style = stroke)
                drawPath(Path().apply {
                    moveTo(w * 0.56f, h * 0.76f); quadraticTo(w * 0.70f, h * 0.56f, w * 0.84f, h * 0.76f)
                }, tint, style = stroke)
            }
            else -> {
                drawCircle(tint, w * 0.17f, Offset(w * 0.50f, h * 0.34f), style = stroke)
                drawPath(Path().apply {
                    moveTo(w * 0.20f, h * 0.80f); quadraticTo(w * 0.50f, h * 0.52f, w * 0.80f, h * 0.80f)
                }, tint, style = stroke)
            }
        }
    }
}

@Composable
fun BackArrowIcon(tint: Color = DotaTextPrimary, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(Path().apply {
            moveTo(size.width * 0.64f, size.height * 0.20f)
            lineTo(size.width * 0.32f, size.height * 0.50f)
            lineTo(size.width * 0.64f, size.height * 0.80f)
        }, tint, style = stroke)
    }
}

@Composable
fun ArrowRightIcon(tint: Color = Color.White, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = 2.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawLine(tint, Offset(size.width * 0.18f, size.height * 0.5f), Offset(size.width * 0.78f, size.height * 0.5f), 2.1f, StrokeCap.Round)
        drawPath(Path().apply {
            moveTo(size.width * 0.54f, size.height * 0.24f)
            lineTo(size.width * 0.82f, size.height * 0.5f)
            lineTo(size.width * 0.54f, size.height * 0.76f)
        }, tint, style = stroke)
    }
}

@Composable
fun SearchIcon(tint: Color = DotaTextSecondary, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.11f, cap = StrokeCap.Round)
        drawCircle(tint, size.minDimension * 0.28f, Offset(size.width * 0.42f, size.height * 0.42f), style = stroke)
        drawLine(tint, Offset(size.width * 0.64f, size.height * 0.64f), Offset(size.width * 0.84f, size.height * 0.84f), size.minDimension * 0.11f, StrokeCap.Round)
    }
}

@Composable
fun FilterSlidersIcon(tint: Color = DotaTextPrimary, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sw = size.minDimension * 0.09f
        listOf(0.28f to 0.34f, 0.52f to 0.66f, 0.76f to 0.42f).forEach { (y, cx) ->
            drawLine(tint, Offset(size.width * 0.14f, size.height * y), Offset(size.width * 0.86f, size.height * y), sw, StrokeCap.Round)
            drawCircle(DotaSurface, size.minDimension * 0.11f, Offset(size.width * cx, size.height * y))
            drawCircle(tint, size.minDimension * 0.11f, Offset(size.width * cx, size.height * y), style = Stroke(sw))
        }
    }
}

@Composable
fun SmallBellIcon(tint: Color, modifier: Modifier = Modifier) {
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
fun TrophyMiniIcon(tint: Color = DotaGold, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.10f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width; val h = size.height
        drawPath(Path().apply {
            moveTo(w * 0.26f, h * 0.16f); lineTo(w * 0.74f, h * 0.16f); lineTo(w * 0.68f, h * 0.54f)
            quadraticTo(w * 0.62f, h * 0.68f, w * 0.50f, h * 0.68f)
            quadraticTo(w * 0.38f, h * 0.68f, w * 0.32f, h * 0.54f); close()
            moveTo(w * 0.50f, h * 0.68f); lineTo(w * 0.50f, h * 0.84f)
            moveTo(w * 0.32f, h * 0.86f); lineTo(w * 0.68f, h * 0.86f)
        }, tint, style = stroke)
    }
}

@Composable
fun SwapMiniIcon(tint: Color = DotaTextSecondary, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width; val h = size.height
        drawLine(tint, Offset(w * 0.18f, h * 0.36f), Offset(w * 0.82f, h * 0.36f), stroke.width, StrokeCap.Round)
        drawPath(Path().apply {
            moveTo(w * 0.66f, h * 0.20f); lineTo(w * 0.84f, h * 0.36f); lineTo(w * 0.66f, h * 0.50f)
        }, tint, style = stroke)
        drawLine(tint, Offset(w * 0.18f, h * 0.66f), Offset(w * 0.82f, h * 0.66f), stroke.width, StrokeCap.Round)
        drawPath(Path().apply {
            moveTo(w * 0.34f, h * 0.52f); lineTo(w * 0.16f, h * 0.66f); lineTo(w * 0.34f, h * 0.82f)
        }, tint, style = stroke)
    }
}

@Composable
fun ShareMiniIcon(tint: Color = DotaTextPrimary, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        val sw = size.minDimension * 0.09f
        drawLine(tint, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.24f), sw)
        drawLine(tint, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.76f), sw)
        drawCircle(tint, w * 0.11f, Offset(w * 0.24f, h * 0.50f))
        drawCircle(tint, w * 0.11f, Offset(w * 0.76f, h * 0.22f))
        drawCircle(tint, w * 0.11f, Offset(w * 0.76f, h * 0.78f))
    }
}

@Composable
fun HeartMiniIcon(filled: Boolean, tint: Color = DotaTextPrimary, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width; val h = size.height
        val heart = Path().apply {
            moveTo(w * 0.50f, h * 0.82f)
            cubicTo(w * 0.12f, h * 0.58f, w * 0.10f, h * 0.22f, w * 0.34f, h * 0.20f)
            cubicTo(w * 0.44f, h * 0.20f, w * 0.50f, h * 0.30f, w * 0.50f, h * 0.34f)
            cubicTo(w * 0.50f, h * 0.30f, w * 0.56f, h * 0.20f, w * 0.66f, h * 0.20f)
            cubicTo(w * 0.90f, h * 0.22f, w * 0.88f, h * 0.58f, w * 0.50f, h * 0.82f)
            close()
        }
        if (filled) drawPath(heart, DotaCrimson) else drawPath(heart, tint, style = Stroke(size.minDimension * 0.09f))
    }
}

@Composable
fun CardBorderStroke(color: Color = CrimsonCardBorder, width: Dp = 1.dp): BorderStroke = BorderStroke(width, color)
