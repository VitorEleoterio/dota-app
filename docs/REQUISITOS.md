# Requisitos do Dota 2 Hero Academy

## Objetivo e escopo

Modernizar o aplicativo para que jogadores consultem informações confiáveis dos heróis e montem composições de equipe com apoio de estatísticas. Este documento descreve o comportamento esperado; não implica que essas funcionalidades já estejam implementadas.

O catálogo e as análises devem refletir os dados disponíveis para a versão atual do jogo. Informações que não puderem ser confirmadas por uma fonte adequada devem ser identificadas como indisponíveis, nunca inventadas.

## Requisitos funcionais

### RF-01 — Catálogo de heróis

- Exibir todos os heróis existentes na versão atual do Dota 2, identificados por ID estável e nome localizado.
- Apresentar os atributos e classificações reais disponíveis, como atributo primário, tipo de ataque, funções e demais status fornecidos pela fonte de dados.
- Exibir as habilidades do herói e a história completa (lore) oficial. O conteúdo oficial será obtido via OpenDota, traduzido para português pela equipe do produto em lotes e associado à fonte, ao idioma e à versão ou data da revisão.
- Mostrar quando os dados foram atualizados e indicar campos ausentes ou desatualizados.
- Permitir localizar heróis por nome e consultar o perfil individual.

### RF-02 — Relações entre heróis

- Exibir uma teia de relações entre heróis: família, rivalidade, aliança, mestre e aprendiz, e origem comum.
- Manter as relações em uma base curada; cada relação deve registrar a fonte que a sustenta, a categoria, os heróis envolvidos e, quando pertinente, uma nota de contexto.
- Distinguir relações documentadas de interpretações editoriais. Não apresentar uma inferência como fato oficial.
- Permitir navegar de uma relação para os perfis dos heróis envolvidos.

### RF-03 — Montador e análise de times

- Permitir montar dois times com cinco heróis cada e atribuir ou sugerir posições 1 a 5.
- Validar que não haja herói repetido na mesma composição e informar quando uma composição estiver incompleta ou tiver conflito de posição.
- Estimar a probabilidade de vitória de cada time contra o outro a partir de dados estatísticos do meta e dos matchups observados.
- Exibir os counters relevantes entre os heróis selecionados, sugestões de picks para completar ou ajustar a composição e uma sugestão de time ideal contra uma composição adversária informada.
- Considerar, quando houver amostra suficiente, sinergia entre aliados, distribuição de posições 1–5 e matchups reais entre os heróis.
- Informar patch ou período dos dados, tamanho/amplitude da amostra quando disponível e limitações relevantes da estimativa. Se os dados forem insuficientes, comunicar isso em vez de apresentar precisão falsa.
- Deixar claro junto à probabilidade que ela é uma estimativa estatística baseada no meta, não uma garantia do resultado de uma partida.

### RF-04 — Retratos animados

- Exibir retrato animado quando houver material oficial apropriado e utilizável para o herói.
- Na ausência desse material, oferecer uma animação sutil de respiração como alternativa, sem sugerir que ela seja uma animação oficial do jogo.
- Respeitar as preferências de redução de movimento do dispositivo e oferecer uma apresentação estática quando necessário.

### RF-05 — Atualização e estados de dados

- Buscar dados remotos no OpenDota e manter uma cópia local para consulta sem conexão.
- Apresentar estados claros de carregamento, atualização, erro, ausência de rede e dados em cache.
- Não substituir silenciosamente dados válidos em cache por uma resposta incompleta ou inválida.
- Permitir que a interface continue utilizável quando o serviço estiver indisponível, indicando a data da última atualização.

## Requisitos não funcionais

### RNF-01 — Confiabilidade e proveniência

Dados de heróis e estatísticas devem ter fonte e referência temporal rastreáveis. Relações de lore devem ter uma fonte registrada por relação. Dados não confirmados devem ser marcados como desconhecidos ou indisponíveis.

### RNF-02 — Transparência estatística

A estimativa de vitória deve refletir amostras e contexto do meta disponíveis, não uma promessa. Quando a amostra, atualidade ou cobertura forem insuficientes, a interface deve explicitar a limitação ou deixar de calcular o percentual.

### RNF-03 — Uso offline

Catálogo, perfis e conteúdo previamente armazenado devem permanecer consultáveis sem rede. Recursos que dependem de dados recentes devem indicar que podem estar desatualizados.

### RNF-04 — Desempenho e estabilidade

Navegação, busca e leitura dos dados armazenados devem permanecer responsivas. Chamadas de rede não devem bloquear a interface; falhas de rede ou de conteúdo devem ser tratadas sem encerrar o aplicativo.

### RNF-05 — Acessibilidade e usabilidade

Oferecer textos legíveis, contraste adequado, alvos de toque apropriados e descrições acessíveis para retratos e gráficos. Não usar apenas cor para comunicar vantagem, counter ou probabilidade. Respeitar redução de movimento.

### RNF-06 — Privacidade e segurança

Solicitar somente as permissões necessárias. Não armazenar credenciais ou dados pessoais para as funcionalidades descritas. Tratar respostas externas como dados não confiáveis e validar conteúdo antes de persistir ou exibir.

### RNF-07 — Manutenibilidade e testabilidade

Manter responsabilidades separadas entre regras do domínio, acesso a dados e apresentação. Regras de composição e estatística devem poder ser verificadas sem depender da interface ou de uma chamada de rede.

### RNF-08 — Conteúdo e localização

Disponibilizar a interface em português e manter o texto traduzido ligado à versão e à fonte do original. Respeitar as condições de uso e atribuição das fontes e dos materiais oficiais, especialmente para lore, imagens e animações.

## Histórias de usuário

1. **Como jogador**, quero consultar qualquer herói atual e suas habilidades, status e história, para preparar minha escolha antes de uma partida.
2. **Como jogador**, quero ler o lore em português e saber de onde veio o conteúdo, para entender o personagem sem perder a referência à fonte.
3. **Como fã do universo de Dota 2**, quero explorar relações entre heróis e suas fontes, para compreender conexões sem confundir interpretação com fato oficial.
4. **Como capitão ou jogador em grupo**, quero montar dois times de cinco e atribuir posições, para avaliar se a composição está completa e equilibrada.
5. **Como jogador**, quero ver counters, sinergias e uma estimativa de vitória contextualizada, para tomar decisões informadas sem tratá-la como garantia.
6. **Como jogador escolhendo contra um adversário**, quero receber sugestões de picks e uma composição recomendada, para comparar opções com base nos matchups e nas posições.
7. **Como usuário**, quero continuar consultando dados já carregados sem internet e ver a data da atualização, para saber quando as informações podem estar antigas.
8. **Como usuário**, quero ver retratos animados quando houver material oficial e uma alternativa sutil nos demais casos, respeitando minha preferência por movimento reduzido.

## Critérios de aceite

### CA-01 — Cobertura do catálogo

- Dada a lista de heróis vigente obtida da fonte configurada, quando o catálogo for carregado, então cada herói da lista deve aparecer uma única vez e heróis removidos ou ausentes não devem ser apresentados como atuais.
- Cada perfil deve exibir os campos confirmados de status e habilidades, a origem dos dados e a data de atualização.
- Um campo sem fonte ou sem valor confirmado deve ser identificado como indisponível, não preenchido com conteúdo inventado.

### CA-02 — Lore e tradução

- O perfil deve apresentar o lore completo disponível na fonte definida, em português quando a tradução estiver publicada.
- Cada texto deve permitir rastrear fonte, idioma do original e revisão da tradução.
- Se a fonte não fornecer o lore para um herói, o app deve indicar essa indisponibilidade; não deve substituir o texto por uma sinopse não identificada.

### CA-03 — Relações

- Toda relação exibida deve conectar heróis existentes e incluir categoria e referência de fonte.
- Uma relação sem fonte registrada não pode ser publicada como fato.
- A interface deve distinguir uma relação curada/interpretação editorial de uma afirmação oficial.

### CA-04 — Montagem de times

- O usuário deve conseguir montar duas equipes de até cinco heróis e atribuir posições 1–5 sem duplicar uma posição ou herói dentro da mesma equipe.
- Com duas equipes completas, o app deve apresentar counters e sugestões pertinentes à composição, ou explicar que não há amostra suficiente.
- A probabilidade deve identificar a equipe favorecida, o contexto temporal/patch usado e a natureza estimada do número; a mensagem de que não é garantia deve estar visível junto ao resultado.
- Uma composição incompleta ou inválida deve receber orientação clara, sem gerar um resultado que pareça definitivo.

### CA-05 — Recomendações

- Dada uma composição adversária, a recomendação de time deve propor até cinco heróis distintos e indicar as posições consideradas.
- As sugestões devem apresentar, quando disponíveis, os sinais que as justificam: matchups, sinergia e adequação às posições.
- Se não houver dados suficientes para sustentar a recomendação, o app deve informar a limitação.

### CA-06 — Retratos

- Quando houver material oficial aprovado e disponível, o perfil deve exibir esse material animado.
- Quando não houver, deve usar a alternativa de respiração ou um retrato estático conforme suporte e preferência do sistema.
- Com redução de movimento ativada, não deve executar animações não essenciais.

### CA-07 — Cache e indisponibilidade

- Após uma consulta bem-sucedida, os dados elegíveis devem continuar disponíveis sem rede.
- Se a atualização falhar, os dados em cache devem continuar acessíveis e sua idade deve ser informada.
- Dados remotos incompletos ou inválidos não devem apagar uma versão local válida.

### CA-08 — Qualidade

- Regras de atribuição de posições, validação de composição e apresentação de dados insuficientes devem ter testes automatizados.
- A tela deve comunicar carregamento, conteúdo, erro e modo offline sem bloquear a navegação principal.
- Os textos e controles essenciais devem ter rótulos acessíveis e não depender exclusivamente de cor ou animação.
