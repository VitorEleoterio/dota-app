package br.com.eleoterio.dota2heroacademy.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.eleoterio.dota2heroacademy.R
import br.com.eleoterio.dota2heroacademy.ui.theme.*

private data class HeroUi(val name: String, val attr: String, val img: Int, val color: Color)
private val heroes = listOf(
    HeroUi("Invoker", "Inteligência", R.drawable.invoker_oficial, Color(0xFF3E9BE9)),
    HeroUi("Axe", "Força", R.drawable.axe_oficial, DotaCrimson),
    HeroUi("Crystal Maiden", "Inteligência", R.drawable.crystal_maiden_oficial, Color(0xFF3E9BE9)),
    HeroUi("Pudge", "Força", R.drawable.pudge_oficial, DotaCrimson)
)

@Composable
private fun ScreenBase(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().background(DotaDeepNight).verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = DotaTextPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = DotaTextSecondary)
        Spacer(Modifier.height(16.dp))
        content()
    }
}

@Composable
fun HeroesScreen(onHero: (String) -> Unit = {}) {
    ScreenBase("Heróis", "128 heróis • Atualizado") {
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(DotaSurface)
                .border(1.dp, DotaCrimson.copy(alpha = .5f), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) { Text("⌕  Buscar herói...", color = DotaTextSecondary) }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Todos", "Força", "Agilidade", "Inteligência", "Universal").forEachIndexed { i, label ->
                Box(
                    Modifier.clip(RoundedCornerShape(10.dp))
                        .background(if (i == 0) Brush.linearGradient(listOf(Color(0xFF8E1614), Color(0xFFD92B24))) else Brush.linearGradient(listOf(DotaSurface, DotaSurface)))
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                ) { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DotaTextPrimary) }
            }
        }
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(560.dp)) {
            items(heroes + heroes) { hero ->
                Box(Modifier.clip(RoundedCornerShape(16.dp)).clickable { onHero(hero.name) }) {
                    Image(painterResource(hero.img), hero.name, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(210.dp))
                    Box(Modifier.fillMaxWidth().height(210.dp).background(
                        Brush.verticalGradient(listOf(Color.Transparent, DotaDeepNight.copy(alpha = .92f)))))
                    Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                        Text(hero.name, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
                        Text("● ${hero.attr}", fontSize = 12.sp, color = hero.color)
                    }
                }
            }
        }
    }
}

@Composable
fun HeroDetailScreen() {
    ScreenBase("Invoker", "O Mestre dos Elementos") {
        Image(painterResource(R.drawable.invoker_destaque), "Invoker", contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(18.dp)))
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Força\n8" to DotaCrimson, "Agilidade\n9" to Color(0xFF3FAE5A), "Inteligência\n22" to Color(0xFF3E9BE9)).forEach { (t, c) ->
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(c.copy(alpha = .22f)).padding(12.dp)) {
                    Text(t, fontWeight = FontWeight.Bold, color = DotaTextPrimary)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Atributos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
        listOf("Força" to .25f, "Agilidade" to .3f, "Inteligência" to .85f).forEach { (label, v) ->
            Spacer(Modifier.height(10.dp)); Text(label, color = DotaTextSecondary)
            Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)).background(DotaSurface)) {
                Box(Modifier.fillMaxWidth(v).height(7.dp).background(DotaCrimson))
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Habilidades", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Quas\nPassiva", "Wex\nPassiva", "Exort\nPassiva", "Invoke\nAtiva").forEach {
                Box(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(DotaSurface)
                    .border(1.dp, DotaGold.copy(alpha = .45f), RoundedCornerShape(14.dp)).padding(vertical = 18.dp),
                    contentAlignment = Alignment.Center) { Text(it, fontWeight = FontWeight.Bold, color = DotaTextPrimary) }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Estatísticas do meta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Taxa de vitória\n52,7%", "Pick rate\n18,4%", "Ban rate\n12,1%", "Partidas\n128").forEach {
                Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(DotaSurface).padding(10.dp)) {
                    Text(it, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DotaTextPrimary)
                }
            }
        }
    }
}

@Composable
fun HistoryScreen() {
    ScreenBase("História e Relações", "Invoker") {
        Image(painterResource(R.drawable.invoker_destaque), "Invoker", contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(18.dp)))
        Spacer(Modifier.height(14.dp))
        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(DotaGold).padding(horizontal = 12.dp, vertical = 5.dp)) {
            Text("HISTÓRIA", fontWeight = FontWeight.ExtraBold, color = DotaDeepNight)
        }
        Spacer(Modifier.height(12.dp))
        Text("Nascido Kael, um prodígio de rara inteligência, o Invoker dedicou sua vida ao estudo das artes arcanas em busca do conhecimento absoluto. Sua arrogância e sede por poder o levaram a dominar as magias de Quas, Wex e Exort, tornando-o uma das mentes mais perigosas — e imprevisíveis — de todo o campo de batalha.",
            color = DotaTextPrimary, lineHeight = 22.sp)
        Spacer(Modifier.height(20.dp))
        Text("Relações", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
        Text("Conexões com outros heróis", color = DotaTextSecondary)
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth().height(300.dp), contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.invoker_oficial), "Invoker", contentScale = ContentScale.Crop,
                modifier = Modifier.size(110.dp).clip(CircleShape).border(2.dp, DotaGold, CircleShape))
            heroes.forEachIndexed { i, hero ->
                val align = listOf(Alignment.TopStart, Alignment.TopEnd, Alignment.BottomStart, Alignment.BottomEnd)[i]
                Column(Modifier.align(align), horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(hero.img), hero.name, contentScale = ContentScale.Crop,
                        modifier = Modifier.size(72.dp).clip(CircleShape).border(2.dp, hero.color, CircleShape))
                    Text(hero.name, fontSize = 12.sp, color = DotaTextPrimary)
                }
            }
        }
        Text("● Família   ◆ Rivais   ● Aliados", color = DotaTextSecondary)
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(DotaSurface).padding(16.dp)) {
            Text("“Conhecimento é poder. E eu possuo todo o conhecimento.”\n— Invoker", color = DotaTextPrimary)
        }
    }
}

@Composable
fun MetaScreen() = ScreenBase("Meta atual", "Heróis mais escolhidos no profissional") {
    heroes.forEachIndexed { i, hero ->
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(DotaSurface).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("${i + 1}", fontWeight = FontWeight.ExtraBold, color = DotaGold)
            Spacer(Modifier.width(14.dp))
            Image(painterResource(hero.img), hero.name, contentScale = ContentScale.Crop,
                modifier = Modifier.size(52.dp).clip(CircleShape))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(hero.name, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
                Text(hero.attr, color = DotaTextSecondary, fontSize = 12.sp)
            }
            Text(listOf("78,4%", "72,1%", "68,9%", "65,3%")[i], fontWeight = FontWeight.ExtraBold, color = DotaGold)
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun TeamsScreen() = ScreenBase("Times e Profissionais", "Pools e heróis mais usados") {
    listOf("Team Spirit", "Gaimin Gladiators", "Team Liquid", "OG").forEach { team ->
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(DotaSurface).padding(16.dp)) {
            Column {
                Text(team, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
                Text("Heróis mais usados: Invoker • Axe • Crystal Maiden", color = DotaTextSecondary)
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
fun BuilderScreen() = ScreenBase("Montador de Times", "Monte dois times de 5") {
    listOf("Time Radiant", "Time Dire").forEach { team ->
        Text(team, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(5) {
                Box(Modifier.weight(1f).height(76.dp).clip(RoundedCornerShape(12.dp)).background(DotaSurface)
                    .border(1.dp, DotaCrimson.copy(alpha = .45f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center) { Text("+", color = DotaGold, fontSize = 24.sp) }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF8E1614), Color(0xFFD92B24)))).padding(vertical = 15.dp),
        contentAlignment = Alignment.Center) { Text("Analisar confronto  →", fontWeight = FontWeight.ExtraBold, color = Color.White) }
}

@Composable
fun AnalysisScreen() = ScreenBase("Análise do Confronto", "Probabilidade estimada • amostra e patch exibidos") {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("Radiant", fontWeight = FontWeight.ExtraBold, color = Color(0xFF3FAE5A))
        Text("54%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
        Text("46%", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, color = DotaTextPrimary)
        Text("Dire", fontWeight = FontWeight.ExtraBold, color = DotaCrimson)
    }
    Spacer(Modifier.height(12.dp))
    Box(Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)).background(DotaCrimson)) {
        Box(Modifier.fillMaxWidth(.54f).height(12.dp).background(Color(0xFF3FAE5A)))
    }
    Spacer(Modifier.height(20.dp))
    listOf("Herói mais efetivo: Invoker", "Counter sugerido: Axe", "Sinergia: Crystal Maiden + Invoker",
        "Pick ideal: completar controle de grupo").forEach {
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(DotaSurface).padding(16.dp)) {
            Text(it, fontWeight = FontWeight.Bold, color = DotaTextPrimary)
        }
        Spacer(Modifier.height(10.dp))
    }
    Text("Estimativa baseada em matchups, sinergia e posições 1–5. Não é garantia de vitória.", color = DotaTextSecondary)
}
