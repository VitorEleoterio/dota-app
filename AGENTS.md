# Instruções para agentes de código (Antigravity, Copilot e outros)

## Design — não desfazer
- O design aprovado é o Crimson em `docs/design/` (imagens + `DESIGN.md`). Toda tela deve bater com a referência.
- A `HomeScreen.kt`, a `OpeningScreen.kt`, o emblema (`res/drawable-nodpi/emblema_crimson.png`) e os tokens de tema foram ajustados diretamente pelo Muse para fidelidade ao protótipo aprovado pelo Vitor. **Não reverta, não simplifique e não redesenhe** esses arquivos sem pedido explícito do Vitor.
- Nada de selo provisório "D2": a marca é o emblema Crimson.
- Retratos de heróis sempre oficiais (OpenDota/CDN Valve), nunca inventados.
- Splash moderna sem barra de carregamento e sem atraso artificial.

## Fluxo
- Branch por tarefa + pull request + revisão antes do merge. Nada de commit direto na `main`.
- Build antes de commitar: `assembleDebug` com `JAVA_HOME` apontando para o JBR do Android Studio.
- Screenshot no emulador comparado com `docs/design/` antes de pedir merge.
- Commits reais, separados por assunto. Nunca commits vazios/falsos ou backdating.

## Arquitetura
- Clean Architecture + MVVM + Jetpack Compose: `domain`, `data`, `ui`. UI não acessa DAO/DTO/Retrofit diretamente.
- Telas antigas (activities legadas) só saem quando a substituta em Compose estiver pronta e aprovada.
