# PRD-06 — HUD de Placar, Status de Turno e Diálogos (Fase 7)

## 1. Objetivo
Concluir a experiência de usuário do aplicativo adicionando o cabeçalho de identidade, a faixa de placar em tempo real com contador de fichas restantes, o banner dinâmico de status, os botões de controle, os diálogos modais de fim de jogo/reset e o `README.md` raiz do projeto.

## 2. Escopo de Componentes (`br.edu.ifpb.lig4.ui`)

### 2.1. Cabeçalho e Placar (`hud/ScoreHeader.kt`)
- Título estilizado `LIG 4` ladeado pelos indicadores cromáticos vermelho e azul.
- **Faixa única de placar (minimalista)**, lida como um placar esportivo: `● VOCÊ  0 │ 0 EMPATES │ 2  CPU ●`.
  - **Lados `VOCÊ` (Vermelho) e `CPU` (Azul):** total de vitórias acumuladas em destaque e, sob o nome, o estoque restante de fichas em tempo real (`21 fichas` → `1 ficha` → `0 fichas`).
  - **Indicador de turno:** barra fina sob o jogador ativo que anima cor (`animateColorAsState`) e largura (`animateFloatAsState`): cor do jogador durante o seu turno e, ao fim da partida, `VictoryGreen` sob `VOCÊ` quando o humano vence ou azul claro sob `CPU` quando a CPU vence. A barra tem altura fixa para nunca alterar o tamanho da faixa.
  - **Centro (`EMPATES`):** contagem acumulada de partidas empatadas; o número fica dourado quando a partida atual termina empatada.
- *Revisão na Fase 7:* os cartões separados com borda animada, previstos originalmente, foram substituídos por esta faixa a pedido do produto.

### 2.2. Faixa Dinâmica de Status (`hud/TurnBanner.kt`)
- Comunica o estado atual da partida com título e subtítulo de **uma linha cada** (altura constante, sem deslocar o layout entre turnos):

| Estado | Título | Subtítulo |
| :--- | :--- | :--- |
| Turno humano | Sua vez | Escolha uma coluna |
| Turno da CPU | Vez da CPU | Calculando a jogada… (com indicador de progresso) |
| Vitória humana | Você venceu! | 4 fichas vermelhas alinhadas |
| Vitória da CPU | A CPU venceu! | 4 fichas azuis alinhadas |
| Empate | Empate! | Tabuleiro completo, sem vencedor |

- Cores de destaque: vermelho no turno humano, azul no turno e na vitória da CPU, `VictoryGreen` na vitória humana e `VictoryGold` apenas no empate (o mesmo critério vale para o título do `MatchEndDialog`).
- Anuncia as mudanças aos leitores de tela (`liveRegion = Polite`).

### 2.3. Barra de Ações e Diálogos (`hud/ActionFooter.kt` & `dialogs/MatchDialogs.kt`)
- Botão primário **Nova Partida** (reinicia o tabuleiro a qualquer momento preservando o placar) e botão secundário **Zerar Placar**.
- **`MatchEndDialog`:** Exibido automaticamente ao concluir uma partida, após ~`900ms` para que a última ficha termine de cair e a linha vencedora comece a pulsar antes de o modal cobrir o tabuleiro. Apresenta título e mensagem contextual de vitória/derrota/empate, resumo compacto do placar atualizado, ação primária **Jogar Novamente** e ação secundária **Ver Tabuleiro** (fecha o modal mantendo o tabuleiro visível para inspeção da linha vencedora; tocar fora do modal tem o mesmo efeito).
- **`ResetScoreDialog`:** Modal de confirmação antes de zerar as vitórias persistidas. Sua visibilidade é estado do `MatchUiState` (`showResetDialog`), controlado por `requestResetScore()`, `dismissResetDialog()` e `resetScoreBoard()`.

### 2.4. Tela Principal e Documentação Raiz
- Composição completa em `MatchScreen.kt` com suporte a rolagem vertical e *insets* de barras de sistema (`statusBarsPadding`, `navigationBarsPadding`).
- `README.md` na raiz do repositório documentando arquitetura OO, link para `docs/`, instruções de execução de testes e geração/instalação do APK.

## 3. Critérios de Aceite Finais
1. `./gradlew testDebugUnitTest assembleDebug` executa com 100% de aprovação.
2. Os rótulos da interface seguem o idioma português para o usuário final (mantendo 100% do código-fonte e identificadores internos em inglês).
3. Fechar completamente o aplicativo e reabri-lo preserva intacto o placar de vitórias e empates.
4. O botão **Ver Tabuleiro** fecha o diálogo final permitindo visualizar a sequência vencedora e iniciar nova partida posteriormente pelo botão **Nova Partida**.
