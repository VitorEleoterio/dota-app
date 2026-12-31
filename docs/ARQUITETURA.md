# Arquitetura proposta

## Visão geral

O aplicativo será modernizado com **Clean Architecture**, **MVVM** e **Jetpack Compose**. A separação em `domain`, `data` e `ui` permite evoluir a interface e as fontes de dados sem misturar apresentação com regras do jogo.

O projeto auditado ainda usa Activities, Fragments e layouts XML. Esta arquitetura descreve o destino da modernização; migrar para ela deve ser feito em etapas pequenas, validando o build entre elas.

## Camadas

### `domain` — regras e conceitos do produto

Contém os modelos que a aplicação usa, as regras de negócio e os casos de uso, sem depender de Android, Retrofit, Room ou Compose.

Exemplos de responsabilidades:

- Representar heróis, habilidades, relações, posições e composições de time.
- Validar duas equipes e suas posições.
- Aplicar regras de recomendação e combinar dados de sinergia e matchups.
- Definir contratos de repositório, como `HeroRepository` e `MatchupRepository`.
- Orquestrar operações por casos de uso, como consultar catálogo, obter perfil, sincronizar dados e analisar uma composição.

O domínio não deve chamar a API diretamente nem conhecer as tabelas locais. Isso mantém as regras testáveis com testes unitários rápidos.

### `data` — fontes remotas e locais

Implementa os contratos definidos em `domain` e transforma dados externos em modelos do domínio.

- **OpenDota / Retrofit:** clientes HTTP, endpoints, DTOs e tratamento de respostas ficam nesta camada. O modelo da API não deve vazar para a interface.
- **Room:** banco local, entidades, DAOs e conversões ficam nesta camada. Ele armazena os dados de catálogo e estatísticas necessários para leitura offline, além de metadados de atualização e proveniência.
- **Repositórios:** coordenam a leitura local e a atualização remota. A interface lê através de um contrato de domínio, em vez de decidir como consultar rede ou banco.
- **Conteúdo curado:** relações entre heróis e traduções revisadas devem ser armazenadas de forma que cada registro mantenha sua fonte, categoria, idioma e revisão. A estratégia de distribuição e atualização desse conteúdo deve ser definida antes da implementação.

Se a sincronização remota falhar, o repositório preserva e retorna os dados locais válidos. O resultado também precisa permitir que a interface informe se os dados estão atualizados ou quando foram sincronizados pela última vez.

### `ui` — telas e apresentação

Contém telas Compose, componentes visuais, navegação, `ViewModel`s e estados de tela.

- Uma tela Compose observa o estado exposto pelo `ViewModel` e envia eventos do usuário.
- O `ViewModel` chama casos de uso do domínio e transforma seus resultados em estado de apresentação.
- A `ui` não acessa DAOs, DTOs ou Retrofit diretamente.
- Estados como carregando, conteúdo, erro, sem rede e conteúdo desatualizado devem ser representados explicitamente.

O uso de MVVM mantém a lógica de apresentação fora dos componentes Compose e facilita testar os estados e eventos da tela sem renderizar toda a interface.

## Fluxo de dados

1. A tela Compose envia uma ação ao `ViewModel`, como abrir um herói ou analisar dois times.
2. O `ViewModel` chama o caso de uso correspondente.
3. O caso de uso aplica as regras de domínio e consulta um contrato de repositório.
4. O repositório busca no Room e, quando apropriado, consulta OpenDota por meio do cliente Retrofit.
5. Os DTOs da API são validados e convertidos em modelos de domínio; os dados aceitos são persistidos no Room.
6. O repositório entrega o resultado e seu contexto de atualização ao caso de uso.
7. O `ViewModel` converte o resultado em um estado de tela; Compose atualiza a interface.

Para uma consulta que exija dados recentes, o repositório pode atualizar em rede e manter o cache local como alternativa. Para uma consulta offline, usa os dados já armazenados e comunica sua data. A política exata de atualização e validade do cache deve ser uniforme, documentada e testada.

## API OpenDota

O acesso à rede pertence a `data`: cliente Retrofit, serviços/endpoints, DTOs, serialização e mapeadores. Erros HTTP, falhas de conexão e respostas incompletas devem ser convertidos em resultados que o domínio e a interface possam tratar.

A auditoria observou que a integração Retrofit atual está isolada do fluxo principal e que o contrato assíncrono do endpoint precisa ser validado. A implementação futura deve adotar uma chamada assíncrona compatível com a versão de Kotlin/Android escolhida, tratar sucesso e falha explicitamente e conectar o serviço ao repositório. A disponibilidade de cada campo — especialmente habilidades e lore oficial — precisa ser confirmada no contrato real da fonte antes de marcar o catálogo como completo.

## Cache offline com Room

Room é a persistência local estruturada para heróis, habilidades e dados selecionados para consulta offline. DAOs consultam e atualizam as tabelas; entidades representam o formato do banco; mapeadores convertem entidades para modelos do domínio.

O cache permite abrir o catálogo sem rede, evita depender da API em cada tela e mantém o conteúdo anterior quando uma atualização falha. Os dados devem guardar, quando aplicável, sua versão, data da última sincronização e referência da fonte. A interface deve diferenciar conteúdo atual de conteúdo armazenado desatualizado.

Room não deve se tornar a regra de negócio: decisões de composição e estimativa pertencem a `domain`; o banco apenas persiste e consulta os dados necessários.

## Injeção de dependência com Hilt

Hilt monta e fornece as dependências da aplicação, por exemplo:

- cliente Retrofit e serviços da API;
- banco Room e DAOs;
- implementações dos repositórios;
- casos de uso e dependências dos `ViewModel`s.

Os contratos permanecem no domínio, enquanto módulos de configuração ligam esses contratos às implementações da camada `data`. Isso reduz a criação manual de objetos, facilita substituir dependências em testes e deixa explícito quem depende de quem.

## Testes

- **Testes unitários de `domain`:** validação de composições, posições, combinação de matchups e regras para ausência de amostras. Devem rodar sem Android, rede ou banco.
- **Testes de `data`:** mapeamento de DTOs e entidades, parsing de respostas, erros de API, DAOs e comportamento de cache. Usar respostas controladas e banco em memória quando adequado.
- **Testes de `ViewModel`:** eventos e estados de carregamento, sucesso, erro, offline e dados desatualizados com casos de uso substituíveis por fakes.
- **Testes de interface Compose:** fluxos essenciais, mensagens de probabilidade estimada, validação de times e acessibilidade básica.
- **Testes instrumentados:** reservar para comportamento que dependa realmente do Android ou do dispositivo; não substituir testes unitários por testes de tela mais lentos.

As regras estatísticas devem ser testadas com entradas conhecidas, incluindo cenários com pouca ou nenhuma amostra. Testes não devem depender de uma chamada real ao OpenDota para produzir resultados repetíveis.

## Limites e direção de dependência

As dependências apontam para dentro: `ui` usa `domain`; `data` implementa contratos definidos em `domain`; `domain` não depende das outras camadas. A composição da aplicação configura as implementações concretas com Hilt.

```text
ui (Compose, ViewModels)
        |
        v
domain (modelos, contratos, regras e casos de uso)
        ^
        |
data (repositórios, Retrofit/OpenDota, Room, mapeadores)
```

O diagrama mostra as responsabilidades; na execução, o repositório de `data` fornece os resultados solicitados pelos casos de uso de `domain`.

## Por que esta arquitetura

- **Clean Architecture:** mantém regras do produto independentes das bibliotecas e fontes externas, importante porque a auditoria identificou integração de API incompleta e um fluxo principal ainda baseado em dados locais.
- **MVVM:** organiza o estado e os eventos de tela sem colocar regras de negócio dentro de Activities ou componentes visuais.
- **Jetpack Compose:** oferece uma forma declarativa de construir e testar telas modernas; sua adoção deve ser incremental, sem misturar migração de interface com atualização ampla do build.
- **OpenDota por meio de repositórios:** centraliza rede, conversão, erros e origem dos dados e evita que cada tela tenha comportamento de API próprio.
- **Room:** permite consulta offline e preservação de dados entre sessões, com indicação de atualização.
- **Hilt:** reduz acoplamento na criação de dependências e permite substituir serviços e repositórios durante os testes.
- **Testes por camada:** permitem verificar regras estatísticas sem depender de rede e localizar falhas de integração antes de chegarem à interface.
