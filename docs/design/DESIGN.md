# Design aprovado — Dota Hero Academy (Crimson)

Referências visuais obrigatórias nesta pasta:
- 01-inicial-catalogo-detalhe-historia.png
- 02-meta-times-montador-analise.png
- 03-splash-aprovada.png

Regra: toda tela implementada deve bater com a referência correspondente. Diferença só é aceita com justificativa técnica registrada no PR.

## Tokens
- Fundo: #090A0C / #0E1013 (preto-azulado profundo)
- Vermelho carmesim: #C1261B; brilho: #2B1110
- Dourado: #DBA63E; dourado suave: #F0C975
- Superfície: #171A1F; variante: #23272E; contorno: #3A3F47
- Texto primário: #F5F3EF; secundário: #B5B9C0

## Elementos
- Emblema oficial: res/drawable-nodpi/emblema_crimson.png (escudo ornamentado dourado com D). Nunca usar selo D2 provisório.
- Retratos de heróis: sempre oficiais (OpenDota/CDN Valve), nunca inventados/redesenhados.
- Cartões arredondados (16dp), sombras suaves, brilho vermelho sutil, bordas finas.
- Navegação inferior: Início, Heróis, Times, Perfil; selecionado em carmesim.
- Catálogo: busca "Buscar herói..." + chips Todos/Força/Agilidade/Inteligência/Universal.
- Splash moderna sem barra de carregamento e sem atraso artificial; carregamento com skeleton/shimmer.
- Tela inicial: marca com emblema, chamada "Domine o campo de batalha." (batalha em carmesim), botão Ver heróis, Explore 2x2, destaque do meta com retratos oficiais.

## Processo
Branch por tarefa + pull request + screenshot no emulador comparado com a referência antes do merge.
