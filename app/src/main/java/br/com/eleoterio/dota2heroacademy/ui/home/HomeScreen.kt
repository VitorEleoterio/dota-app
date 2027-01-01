package br.com.eleoterio.dota2heroacademy.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaCrimsonGlow
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaDeepNight
import br.com.eleoterio.dota2heroacademy.ui.theme.DotaHeroAcademyTheme

private enum class NavIconType {
    HOME, HEROES, TEAMS, PROFILE
}

private enum class ExploreIconType {
    GUIDES, TEAMS, PRO_TIPS, PROGRESS
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            DotaCrimsonGlow,
            MaterialTheme.colorScheme.background,
            DotaDeepNight
        )
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { DotaBottomNavigationBar() }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                BrandHeader()

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = buildAnnotatedString {
                        append("Domine o campo de ")
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                            append("batalha")
                        }
                        append(".")
                    },
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Explore heróis, atributos e estratégias para evoluir em cada partida.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
                    )
                ) {
                    Text(
                        text = "Ver heróis",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(18.dp)
                            .background(
                                color = MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Explore",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExploreCard(
                        title = "Guias",
                        subtitle = "Builds e rotas",
                        iconType = ExploreIconType.GUIDES,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    ExploreCard(
                        title = "Times",
                        subtitle = "Sinergia e draft",
                        iconType = ExploreIconType.TEAMS,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExploreCard(
                        title = "Dicas pro",
                        subtitle = "Jogadas avançadas",
                        iconType = ExploreIconType.PRO_TIPS,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    ExploreCard(
                        title = "Progresso",
                        subtitle = "Sua evolução",
                        iconType = ExploreIconType.PROGRESS,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun BrandHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.secondary,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "D2",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = "Dota Hero Academy",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "GUIA DE HERÓIS E ESTRATÉGIA",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun ExploreCard(
    title: String,
    subtitle: String,
    iconType: ExploreIconType,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = accentColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = accentColor.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                ExploreIcon(
                    type = iconType,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DotaBottomNavigationBar() {
    Column {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            val items = listOf(
                Triple("Início", NavIconType.HOME, true),
                Triple("Heróis", NavIconType.HEROES, false),
                Triple("Times", NavIconType.TEAMS, false),
                Triple("Perfil", NavIconType.PROFILE, false)
            )

            items.forEach { (label, iconType, isSelected) ->
                NavigationBarItem(
                    selected = isSelected,
                    onClick = {},
                    icon = {
                        val iconColor = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        NavIcon(
                            type = iconType,
                            tint = iconColor,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun ExploreIcon(
    type: ExploreIconType,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height

        when (type) {
            ExploreIconType.GUIDES -> {
                val path = Path().apply {
                    moveTo(w * 0.2f, h * 0.22f)
                    lineTo(w * 0.48f, h * 0.30f)
                    lineTo(w * 0.48f, h * 0.80f)
                    lineTo(w * 0.2f, h * 0.72f)
                    close()
                    moveTo(w * 0.8f, h * 0.22f)
                    lineTo(w * 0.52f, h * 0.30f)
                    lineTo(w * 0.52f, h * 0.80f)
                    lineTo(w * 0.8f, h * 0.72f)
                    close()
                }
                drawPath(path = path, color = tint, style = stroke)
            }

            ExploreIconType.TEAMS -> {
                drawCircle(color = tint, radius = w * 0.14f, center = Offset(w * 0.36f, h * 0.32f), style = stroke)
                drawCircle(color = tint, radius = w * 0.11f, center = Offset(w * 0.68f, h * 0.36f), style = stroke)
                val arc1 = Path().apply {
                    moveTo(w * 0.14f, h * 0.78f)
                    quadraticTo(w * 0.36f, h * 0.50f, w * 0.58f, h * 0.78f)
                }
                val arc2 = Path().apply {
                    moveTo(w * 0.56f, h * 0.76f)
                    quadraticTo(w * 0.71f, h * 0.56f, w * 0.86f, h * 0.76f)
                }
                drawPath(path = arc1, color = tint, style = stroke)
                drawPath(path = arc2, color = tint, style = stroke)
            }

            ExploreIconType.PRO_TIPS -> {
                val bolt = Path().apply {
                    moveTo(w * 0.56f, h * 0.14f)
                    lineTo(w * 0.26f, h * 0.54f)
                    lineTo(w * 0.50f, h * 0.54f)
                    lineTo(w * 0.44f, h * 0.86f)
                    lineTo(w * 0.74f, h * 0.46f)
                    lineTo(w * 0.50f, h * 0.46f)
                    close()
                }
                drawPath(path = bolt, color = tint, style = stroke)
            }

            ExploreIconType.PROGRESS -> {
                val barWidth = w * 0.16f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.16f, h * 0.54f),
                    size = Size(barWidth, h * 0.28f),
                    cornerRadius = CornerRadius(w * 0.04f),
                    style = stroke
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.42f, h * 0.38f),
                    size = Size(barWidth, h * 0.44f),
                    cornerRadius = CornerRadius(w * 0.04f),
                    style = stroke
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.68f, h * 0.20f),
                    size = Size(barWidth, h * 0.62f),
                    cornerRadius = CornerRadius(w * 0.04f),
                    style = stroke
                )
            }
        }
    }
}

@Composable
private fun NavIcon(
    type: NavIconType,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = Stroke(width = size.minDimension * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val w = size.width
        val h = size.height

        when (type) {
            NavIconType.HOME -> {
                val path = Path().apply {
                    moveTo(w * 0.18f, h * 0.48f)
                    lineTo(w * 0.50f, h * 0.20f)
                    lineTo(w * 0.82f, h * 0.48f)
                    moveTo(w * 0.28f, h * 0.44f)
                    lineTo(w * 0.28f, h * 0.80f)
                    lineTo(w * 0.72f, h * 0.80f)
                    lineTo(w * 0.72f, h * 0.44f)
                }
                drawPath(path = path, color = tint, style = stroke)
            }

            NavIconType.HEROES -> {
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.80f, h * 0.28f)
                    lineTo(w * 0.76f, h * 0.56f)
                    quadraticTo(w * 0.68f, h * 0.76f, w * 0.50f, h * 0.86f)
                    quadraticTo(w * 0.32f, h * 0.76f, w * 0.24f, h * 0.56f)
                    lineTo(w * 0.20f, h * 0.28f)
                    close()
                }
                drawPath(path = shield, color = tint, style = stroke)
            }

            NavIconType.TEAMS -> {
                drawCircle(color = tint, radius = w * 0.14f, center = Offset(w * 0.36f, h * 0.34f), style = stroke)
                drawCircle(color = tint, radius = w * 0.11f, center = Offset(w * 0.68f, h * 0.38f), style = stroke)
                val arc1 = Path().apply {
                    moveTo(w * 0.16f, h * 0.78f)
                    quadraticTo(w * 0.36f, h * 0.52f, w * 0.56f, h * 0.78f)
                }
                val arc2 = Path().apply {
                    moveTo(w * 0.56f, h * 0.76f)
                    quadraticTo(w * 0.70f, h * 0.56f, w * 0.84f, h * 0.76f)
                }
                drawPath(path = arc1, color = tint, style = stroke)
                drawPath(path = arc2, color = tint, style = stroke)
            }

            NavIconType.PROFILE -> {
                drawCircle(color = tint, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.34f), style = stroke)
                val shoulders = Path().apply {
                    moveTo(w * 0.20f, h * 0.80f)
                    quadraticTo(w * 0.50f, h * 0.52f, w * 0.80f, h * 0.80f)
                }
                drawPath(path = shoulders, color = tint, style = stroke)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    DotaHeroAcademyTheme {
        HomeScreen()
    }
}
