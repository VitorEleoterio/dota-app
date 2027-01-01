<h1 align="center">🎮 Dota Hero Academy</h1>

<p align="center">
  <b>Todos os heróis do Dota 2, o meta profissional e um montador de times inteligente — em um app Android nativo, moderno e em português.</b>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" />
  <img src="https://img.shields.io/badge/Android-minSdk%2026-3DDC84?logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/API-OpenDota-FF6B35" />
</p>

---


## 🎬 O app em ação

<p align="center">
  <img src="docs/gifs/navegacao.gif" width="300" alt="Navegação: início, catálogo, detalhe e história" />
</p>

<p align="center"><i>Navegação pelas telas: início, catálogo, detalhe e história</i></p>

<p align="center">
  <img src="docs/gifs/montador-analise.gif" width="300" alt="Montador de times e análise" />
</p>

<p align="center"><i>Montador de times 5v5 e análise de probabilidade</i></p>

<p align="center">
  <img src="docs/gifs/meta-perfil.gif" width="300" alt="Meta profissional e perfil" />
</p>

<p align="center"><i>Meta profissional e perfil com favoritos</i></p>

## 📖 Sobre o projeto

O **Dota Hero Academy** nasceu como um projeto de estudo Android e está sendo modernizado por completo: build atualizada, arquitetura limpa e uma interface nova em **Jetpack Compose** com identidade visual própria (tema *Crimson*: escuro, vermelho carmesim e dourado).

A ideia é simples: em vez de abrir cinco sites para decidir um pick, você abre um app só — em **português brasileiro**, rápido e gostoso de navegar.

> ⚠️ Projeto de fã, sem afiliação com a Valve. Dota 2 e os heróis são marcas da Valve. Dados e imagens oficiais via [OpenDota](https://www.opendota.com/).

## ✨ O que o app faz (e o que está chegando)

- 🦸 **Catálogo de heróis** — todos os heróis atuais, com busca por nome e filtro por atributo (Força, Agilidade, Inteligência, Universal)
- 📊 **Detalhe completo** — atributos, habilidades e passivas com ícones oficiais, árvore de talentos e nível ajustável
- 📜 **História e relações** — a lore de cada herói e uma teia navegável de quem se conecta com quem
- 🏆 **Meta profissional** — heróis mais escolhidos e banidos pelos pros, times e jogadores profissionais
- ⚔️ **Montador de times 5v5** — monte os dois times, equipe 6 itens + item neutro em cada herói e veja a **probabilidade estimada de vitória** atualizar ao vivo
- 🎯 **Sugestão de itens** — informe seu herói e os inimigos; o app sugere os melhores itens contra aquela composição, com o porquê de cada sugestão
- 👤 **Perfil local** — favoritos, times salvos e histórico guardados no aparelho (Room), sem login

> 🚧 **Status:** modernização em andamento. A tela inicial em Compose já está na `main`; as demais telas estão sendo construídas em branches com pull request, uma por vez, com revisão antes do merge.

## 🛠️ Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Kotlin 2.5 |
| UI | Jetpack Compose + Material 3 |
| Arquitetura | Clean Architecture + MVVM |
| Rede | Retrofit + Gson (API OpenDota) |
| Persistência | Room (perfil, favoritos, times salvos) |
| Build | Gradle 9.8 · AGP 9.4 · Kotlin DSL · Version Catalog |
| Android | minSdk 26 (Android 8.0) · targetSdk 37 |

## 🧪 Como testar o app

Você não precisa de conta, chave de API nem configuração extra. São 3 passos:

### 1. Pré-requisitos

- [Android Studio](https://developer.android.com/studio) recente instalado
- **JDK 17** (o Android Studio já traz um embutido — se o Gradle reclamar de Java, aponte o `JAVA_HOME` para a pasta `jbr` do Android Studio)
- Um celular Android 8.0+ **ou** um emulador configurado no Android Studio
- Internet (para baixar as dependências e consultar a OpenDota)

### 2. Clone e abra o projeto

```bash
git clone https://github.com/VitorEleoterio/dota-app.git
cd dota-app
```

Abra a pasta no Android Studio (**File → Open**) e aguarde o **Gradle Sync** terminar. Na primeira vez ele baixa tudo sozinho — pode levar alguns minutos.

### 3. Rode o app

**Pelo Android Studio (mais fácil):** conecte o celular com depuração USB ativada (ou inicie um emulador) e clique no botão **▶ Run**.

**Pela linha de comando:**

```bash
# Linux/macOS
./gradlew assembleDebug

# Windows
gradlew.bat assembleDebug
```

O APK gerado fica em:

```
app/build/outputs/apk/debug/app-debug.apk
```

Instale no celular conectado com:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### ❓ Problemas comuns

- **"SDK location not found"** — abra o projeto no Android Studio uma vez; ele cria o `local.properties` automaticamente.
- **Erro de versão do Java** — confira se está usando JDK 17+ (`java -version`). Java 8 não compila este projeto.
- **Primeira sincronização lenta** — normal: o Gradle está baixando o Compose e as demais dependências.

## 🗂️ Estrutura do projeto

```
dota-app/
├── app/src/main/java/br/com/eleoterio/dota2heroacademy/
│   ├── ui/          # telas Compose, tema Crimson e componentes
│   ├── data/        # Retrofit/OpenDota, Room, DTOs e repositórios
│   └── domain/      # regras de negócio e cálculo de probabilidade
├── docs/            # auditoria, requisitos, arquitetura e referências de design
└── gradle/          # version catalog (libs.versions.toml)
```

A documentação de decisões está em [`docs/`](docs/): auditoria do projeto legado, requisitos, arquitetura e o guia visual do tema Crimson.

## 🤝 Contribuindo

Achou um bug ou tem uma ideia? Abra uma [issue](https://github.com/VitorEleoterio/dota-app/issues). Pull requests são bem-vindos — o fluxo do projeto é branch por tarefa, com descrição do que muda e revisão antes do merge.

## 👨‍💻 Autor

**Vitor Eleotério** — desenvolvedor Android/Kotlin (2 anos CLT no iFood), Rio de Janeiro.

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?logo=linkedin&logoColor=white)](https://www.linkedin.com/in/vitor-eleoterio/)
[![GitHub](https://img.shields.io/badge/GitHub-181717?logo=github&logoColor=white)](https://github.com/VitorEleoterio)
[![Gmail](https://img.shields.io/badge/Gmail-EA4335?logo=gmail&logoColor=white)](mailto:vitor9263@gmail.com)

---

<p align="center"><i>Feito com Kotlin, Compose e muita vontade de acertar o pick. 🎯</i></p>
