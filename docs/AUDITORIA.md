# Auditoria técnica — Dota2 Hero Academy

## Escopo e resumo

Leitura estática do repositório no estado auditado. Nenhum código ou configuração foi alterado nesta auditoria.

O projeto é um aplicativo Android nativo, com interface baseada em Activities, Fragments e layouts XML. O fluxo inicial apresenta uma lista local de heróis separada por atributo. Há uma camada Retrofit/OpenDota no código, mas ela não está ligada ao fluxo inicial. O projeto usa uma cadeia de build antiga e o build local não chegou à compilação: o Gradle tentou iniciar uma JVM com heap de 2 GiB e falhou ao reservar essa memória.

## Estrutura observada

| Local | Conteúdo |
|---|---|
| `build.gradle`, `settings.gradle`, `gradle.properties`, `gradle\wrapper\` | Configuração Gradle do projeto e wrapper. |
| `app\build.gradle` | Módulo Android, SDKs, plugins e dependências. |
| `app\src\main\AndroidManifest.xml` | Permissão de internet e Activities registradas; Splash é a entrada. |
| `app\src\main\java\br\com\eleoterio\dota2heroacademy\activity\` | Splash, tela principal e `DateActivity`. |
| `app\src\main\java\br\com\eleoterio\dota2heroacademy\fragments\` | Adaptadores de ViewPager/RecyclerView e listas por atributo. |
| `app\src\main\java\br\com\eleoterio\dota2heroacademy\Heros\` | Modelo `Hero`, lista agregadora e classes individuais de heróis. Os arquivos declaram pacotes em minúsculas (`heros`), embora o diretório esteja capitalizado. |
| `app\src\main\java\br\com\eleoterio\dota2heroacademy\api\` | Cliente Retrofit, endpoint e modelo de resposta. |
| `app\src\main\res\` | Layouts XML, strings, estilos, fontes e imagens dos heróis. |
| `app\src\test\`, `app\src\androidTest\` | Testes unitário e instrumentado de exemplo. |

Não foi encontrado diretório `.github` com workflows de CI. O README descreve o consumo de OpenDota, mas a tela inicial não consome a API.

## Stack e versões declaradas

| Componente | Versão/configuração |
|---|---|
| Wrapper Gradle | 6.5 (`gradle\wrapper\gradle-wrapper.properties`) |
| Android Gradle Plugin | 4.1.2 |
| Plugin Kotlin | 1.3.72 |
| Kotlin stdlib explícita | 1.4.32 |
| `compileSdkVersion` / Build Tools | 29 / 30.0.2 |
| `minSdkVersion` / `targetSdkVersion` | 23 / 29 |
| Compatibilidade Java | source/target 8 |
| Retrofit / Gson converter | 2.9.0 / 2.9.0 |
| AndroidX / Material | core-ktx 1.3.2; appcompat 1.2.0; constraintlayout 2.0.4; viewpager2 1.0.0; Material 1.3.0; cardview 1.0.0; recyclerview 1.2.0; coordinatorlayout 1.1.0 |
| Imagem circular | `de.hdodenhof:circleimageview:3.1.0`; `com.mikhaellopez:circularimageview:4.2.0` |
| Testes | JUnit 4.13.2; AndroidX JUnit 1.1.2; Espresso 3.3.0 |

Essas são versões encontradas nos arquivos de configuração; não representam recomendação de versões atuais. Há desalinhamento entre o plugin Kotlin 1.3.72 e a stdlib declarada 1.4.32, que deve ser resolvido como uma mudança controlada, não por atualização isolada sem build de referência.

## Dependências duplicadas ou possivelmente não usadas

| Achado | Evidência | Avaliação |
|---|---|---|
| Declaração repetida de `de.hdodenhof:circleimageview:3.1.0` | Aparece duas vezes em `app\build.gradle`. A classe é referenciada em `app\src\main\res\layout\item_hero.xml` e `activity_hero_page.xml`. | Duplicação confirmada na configuração; a biblioteca não é morta. |
| `com.mikhaellopez:circularimageview:4.2.0` | Declarada em `app\build.gradle`; nenhuma referência encontrada em `app\src`. | Candidata a dependência não usada. Confirmar no classpath/build antes de removê-la. |
| `implementation fileTree(dir: "libs", include: ["*.jar"])` | Declarada em `app\build.gradle`; `app\libs` não existe no repositório auditado. | Referência sem conteúdo local observado; pode ser resíduo de configuração, mas não prova por si só que não haverá JARs adicionados localmente. |
| Retrofit e Gson converter | Declarados e referenciados por `NetworkUtils.kt`, `endPoint.kt` e `model.kt`; `DateActivity` tenta criar e chamar o endpoint. | Não são dependências mortas no código, porém a integração está isolada do fluxo principal e incompleta. |

## Duplicação e fluxo atual

- `StrengthHeroListFragment.kt`, `AgilityHeroListFragment.kt` e `InteligenceHeroListFragment.kt` repetem o mesmo ciclo: inflar um layout, buscar a lista correspondente em `HeroList`, configurar `LinearLayoutManager` e atribuir `HeroCardListAdapter`. Variam a propriedade, o ID da RecyclerView e o layout. É duplicação observável que pode ser reduzida por um fragmento parametrizado ou por uma configuração comum, preservando as três listas.
- `HeroCardListAdapter.kt` concentra a apresentação compartilhada dos heróis; portanto, as três listas já reaproveitam esse adaptador.
- `SplashActivity.kt` inicia `MainActivity`; esta abre `activity_home`, que usa `HeroListFragmentAdapter` e listas construídas localmente por `HeroList`.
- `HeroPageActivity` e `Heroes_Screen_Acatvity` constam no Manifest, mas não foram encontradas chamadas de navegação para elas. `heroes_screen.xml` está vazio. `DateActivity` não consta no Manifest nem tem chamadas encontradas; embora chame `getData()`, não pertence ao caminho inicial.

## Riscos e lacunas verificáveis

- **Build sem baseline confirmado:** `.\gradlew.bat :app:assembleDebug --no-daemon` falhou antes de compilar. `gradle.properties` define `org.gradle.jvmargs=-Xmx2048m`, e o processo observado usou `C:\Program Files (x86)\Java\jre1.8.0_481\bin\java.exe`; a JVM reportou que não conseguiu reservar 2 GiB. Tentativas de reduzir o heap por argumento e variável de ambiente não mudaram o argumento efetivo. Isso é uma limitação do ambiente de build observado, não evidência de erro de compilação do código.
- **Cliente OpenDota sem contrato funcional comprovado:** `Endpoint.getPosts()` retorna `retrofit2.Response<HeroResponse>` como método regular, enquanto a API Retrofit normalmente exige uma chamada assíncrona (`Call<T>`) ou uma função `suspend` para esse tipo de resposta. `DateActivity.getData()` também não executa uma chamada por callback/coroutine nem trata sucesso, erro ou estado de carregamento. O caminho não foi exercitado; tratar como risco a validar, não como falha de execução reproduzida.
- **Cobertura de teste mínima:** `ExampleUnitTest.kt` testa apenas `2 + 2`; `ExampleInstrumentedTest.kt` apenas confere o identificador do pacote. Não há testes observados para cálculos de atributos/HP, agrupamento, navegação ou API.
- **Modernização acoplada:** Gradle 6.5, AGP 4.1.2, Kotlin 1.3.72, compile SDK 29 e `kotlin-android-extensions` formam uma cadeia antiga. Atualizar vários componentes de uma vez aumenta o risco e torna difícil atribuir regressões.

## Plano incremental

Manter cada etapa em uma alteração pequena. As duas primeiras verificações abaixo devem ser executadas após cada etapa de código; o teste instrumentado requer emulador/dispositivo conectado.

```powershell
.\gradlew.bat :app:assembleDebug --no-daemon
.\gradlew.bat :app:testDebugUnitTest --no-daemon
```

| Etapa | Escopo e critério de conclusão | Verificação |
|---|---|---|
| **1. Estabilizar a compilação (recomendada como primeira etapa)** | Usar um JDK de 64 bits compatível com a cadeia atual, ajustar o heap ao ambiente e obter um resultado reproduzível sem atualizar ainda a stack toda. Registrar um build/teste de referência e decidir se CI será adicionada depois. | `assembleDebug` e `testDebugUnitTest` passam no ambiente suportado. |
| **2. Criar testes de caracterização** | Cobrir cálculos de atributos/HP e partição de heróis por atributo antes de refatorar. Manter os valores/telas existentes. | Testes unitários novos passam e `assembleDebug` continua passando. |
| **3. Remover resíduos de dependências** | Remover a declaração duplicada e, após confirmar ausência de uso no classpath e build, a dependência de imagem circular candidata e/ou o `fileTree` vazio. | Build, testes unitários e inspeção das telas que usam imagens circulares. |
| **4. Consolidar os fragments** | Extrair o padrão compartilhado das três listas, conservando layouts, ordem, conteúdo e IDs/semântica necessários. | Build, testes da etapa 2 e verificação manual das três abas. |
| **5. Atualizar a ferramenta de build em incrementos** | Atualizar Gradle, AGP, Kotlin/stdlib e remover o plugin Android Extensions em passos compatíveis, sem misturar isso com uma mudança de UI. Rever SDKs e target separadamente. | Build e testes após cada atualização; instrumentado em emulador antes de avançar a API/target. |
| **6. Decidir e tratar a fonte de dados** | Confirmar se o produto deve continuar usando dados locais ou integrar OpenDota. Só então definir contrato, execução assíncrona, erros, carregamento e fallback; não assumir comportamento offline ou remoto nesta auditoria. | Testes do serviço/serialização e estados de UI; build e testes instrumentados. |
| **7. Atualizar a interface visual** | Definir referências e requisitos visuais com o usuário antes de redesenhar; manter essa etapa separada da migração técnica. | Build, testes e revisão das telas em tamanhos de dispositivo distintos. |

**Dependência entre etapas:** a etapa 1 desbloqueia a validação confiável. A etapa 2 reduz o risco da etapa 4; a etapa 5 pode ocorrer antes ou depois da refatoração de fragments, desde que cada mudança seja compilada isoladamente. A etapa 6 depende da decisão sobre a fonte de dados, e a etapa 7 depende de requisitos visuais definidos.
