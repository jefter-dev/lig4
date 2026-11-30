# PRD-06 — HUD de Placar, Status de Turno e Diálogos (Fase 7)

## 1. Objetivo
Concluir a experiência de usuário do aplicativo adicionando o cabeçalho de identidade, os cartões de placar em tempo real com contador de fichas restantes, o banner dinâmico de status, os botões de controle, os diálogos modais de fim de jogo/reset e o `README.md` raiz do projeto.

## 2. Escopo de Componentes (`br.edu.ifpb.lig4.ui`)

### 2.1. Cabeçalho e Placar (`ScoreHeader.kt`)
- Título estilizado `LIG 4` ladeado pelos indicadores cromáticos vermelho e azul.
- **Cartão Humano (`VOCÊ` — Vermelho)** e **Cartão CPU (`CPU` — Azul):**
  - Exibem o total de vitórias acumuladas em destaque tipográfico.
  - Exibem em tempo real o estoque restante de fichas (`21 fichas` → `0 fichas`).
  - Animam a cor e espessura da borda (`animateColorAsState`) para destacar de quem é o turno ativo (ou quem venceu a partida).
- **Badge Central (`EMPATES`):** Exibe a contagem acumulada de partidas empatadas.

### 2.2. Faixa Dinâmica de Status (`TurnBanner.kt`)
- Comunica claramente o estado atual da partida:
  - Turno humano: indica que é a vez do jogador escolher uma coluna.
  - Turno da CPU: informa que a CPU (Azul) está calculando sua jogada.
  - Fim de partida: destaca vitória do jogador, vitória da CPU ou empate nos 42 espaços.

### 2.3. Barra de Ações e Diálogos (`ActionFooter.kt` & `MatchDialogs.kt`)
- Botão primário **Nova Partida** (reinicia o tabuleiro a qualquer momento preservando o placar) e botão secundário **Zerar Placar**.
- **`MatchEndDialog`:** Exibido automaticamente ao concluir uma partida, apresentando título e mensagem contextual de vitória/derrota/empate, resumo compacto do placar atualizado, ação primária **Jogar Novamente** e ação secundária **Ver Tabuleiro** (fecha o modal mantendo o tabuleiro visível para inspeção da linha vencedora).
- **`ResetScoreDialog`:** Modal de confirmação antes de zerar as vitórias persistidas.

### 2.4. Tela Principal e Documentação Raiz
- Composição completa em `MatchScreen.kt` com suporte a rolagem vertical e *insets* de barras de sistema (`statusBarsPadding`, `navigationBarsPadding`).
- `README.md` na raiz do repositório documentando arquitetura OO, link para `docs/`, instruções de execução de testes e geração/instalação do APK.

## 3. Critérios de Aceite Finais
1. `./gradlew testDebugUnitTest assembleDebug` executa com 100% de aprovação.
2. Os rótulos da interface seguem o idioma português para o usuário final (mantendo 100% do código-fonte e identificadores internos em inglês).
3. Fechar completamente o aplicativo e reabri-lo preserva intacto o placar de vitórias e empates.
4. O botão **Ver Tabuleiro** fecha o diálogo final permitindo visualizar a sequência vencedora e iniciar nova partida posteriormente pelo botão **Nova Partida**.
