# PRD-05 — Tabuleiro Interativo em Canvas e Animações (Fase 6)

## 1. Objetivo
Construir o componente visual central do Lig 4 (`BoardSection`) em **Jetpack Compose**, responsável por desenhar o tabuleiro `7×6`, capturar a escolha de coluna do jogador humano, animar a queda gravitacional das fichas e destacar visualmente sequências vencedoras.

## 2. Escopo Visual e Interativo (`br.edu.ifpb.lig4.ui.components`)

### 2.1. Barra Superior de Seleção de Colunas
- Linha com 7 indicadores (`▼ 1` até `▼ 7`) alinhados exatamente às 7 colunas do tabuleiro.
- Indicadores iluminados em tom vermelho translúcido quando a coluna está disponível no turno humano, e esmaecidos/desabilitados quando a coluna está cheia ou fora do turno humano.

### 2.2. Renderização Vetorial do Tabuleiro (`Canvas`)
- Proporção fixa `7:6` com cantos arredondados (`20.dp`), gradiente vertical metálico escuro e borda sutil.
- **42 Cavidades:** Círculos escuros vazados com sombra interna superior simulando profundidade física.
- **Fichas 3D (`RED` e `BLUE`):** Gradiente radial deslocado para efeito de iluminação + anel interno chanfrado característico das peças clássicas de Lig 4.
- **Marcador de Última Jogada:** Pequeno ponto central branco sutil na ficha correspondente a `lastMove` após concluir a queda, facilitando identificar rapidamente onde a CPU jogou.
- **Destaque de Vitória:** Quando `MatchState.Won`, aplica contorno dourado pulsante (`VictoryGold`) nas 4+ fichas alinhadas e desenha uma linha vetorial luminosa ligando o centro da primeira à última ficha da sequência.

### 2.3. Zonas de Toque e Animação
- Camada de 7 faixas verticais clicáveis cobrindo toda a altura de cada coluna com `contentDescription = "Column ${col + 1}"`.
- Animação vertical (`Animatable`) acionada por `LaunchedEffect(moveSequence)`, interpolando a ficha recém-colocada desde acima da borda superior do tabuleiro até sua linha final em `300ms` (`FastOutSlowInEasing`).

## 3. Integração Parcial para Teste da Fase 6
- Conectar `BoardSection` diretamente ao `MatchViewModel` dentro da tela para permitir jogar partidas completas e inspecionar toda a física/animação antes da entrada do HUD completo na Fase 7.

## 4. Critérios de Aceite e Validação Manual
1. `./gradlew assembleDebug` compila sem erros.
2. No emulador/dispositivo, tocar em qualquer coluna livre faz a ficha vermelha cair animada até a base disponível, seguida pela queda animada da ficha azul da CPU.
3. Colunas com 6 fichas bloqueiam novos toques e apagam o indicador `▼`.
4. Ao alinhar 4 fichas, a linha e os anéis dourados pulsam exatamente sobre as 4 casas vencedoras.
