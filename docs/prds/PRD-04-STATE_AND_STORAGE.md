# PRD-04 — Persistência de Placar e Orquestração de Estado (Fase 5)

## 1. Objetivo
Implementar a camada de persistência local do placar (`data`) e o controlador reativo de estado da partida (`MatchViewModel`), conectando o motor orientado a objetos (`Match` + `MinimaxStrategy`) ao ciclo de vida do Android sem acoplar regras de negócio à UI.

## 2. Escopo e Contratos

### 2.1. Repositório de Placar (`br.edu.ifpb.lig4.data.repository`)
- `interface ScoreRepository`:
  - `fun load(): ScoreBoard`
  - `fun save(scoreBoard: ScoreBoard)`
  - `fun clear()`
- `class SharedPrefsScoreRepository(context: Context) : ScoreRepository`:
  - Armazena `humanWins`, `cpuWins` e `draws` em `SharedPreferences` privado do aplicativo (`lig4_scoreboard_prefs`).

### 2.2. Estado da Tela e ViewModel (`br.edu.ifpb.lig4.ui.state`)
- `data class MatchUiState`:
  - `boardSnapshot: Board` (cópia isolada segura para leitura na UI)
  - `matchState: MatchState`
  - `lastMove: Position?`
  - `moveSequence: Long` (contador incremental para disparar animação de queda mesmo quando a mesma célula for jogada em partidas consecutivas)
  - `humanRemainingDiscs: Int`
  - `cpuRemainingDiscs: Int`
  - `isCpuThinking: Boolean`
  - `scoreBoard: ScoreBoard`
  - `showEndDialog: Boolean`
  - `showResetDialog: Boolean` (adicionado na Fase 7)
  - Propriedade calculada `canHumanInteract: Boolean`
- `class MatchViewModel`:
  - Recebe `ScoreRepository`, `MoveStrategy` (padrão `MinimaxStrategy()`), `aiDispatcher: CoroutineDispatcher`, `cpuVisualDelayMs: Long` e `customScope: CoroutineScope?` (padrão `null`, usando `viewModelScope`) via construtor, permitindo injeção em testes unitários.
  - Ações públicas: `onSelectColumn(col: Int)`, `startNewMatch()`, `dismissEndDialog()`, `resetScoreBoard()`.
  - Criação pela fábrica `MatchViewModel.factory(scoreRepository)` (`viewModelFactory { initializer { ... } }`).
  - Ações adicionadas na Fase 7 para o diálogo de confirmação: `requestResetScore()` (abre) e `dismissResetDialog()` (cancela). `resetScoreBoard()` também fecha o diálogo.

## 3. Regras de Fluxo Assíncrono
1. Ao receber `onSelectColumn(col)`, se `canHumanInteract` for `true` e `board.canDrop(col)` for válido, aplica `match.playHumanTurn(col)` imediatamente e emite o novo `MatchUiState`.
2. Se a partida seguir em `MatchState.InProgress(DiscColor.BLUE)`, marca `isCpuThinking = true`, aguarda `cpuVisualDelayMs` (`420ms` em produção para concluir a animação da ficha humana) e calcula a coluna com `cpuPlayer.chooseColumn(snapshot)` no `aiDispatcher`, sobre um `snapshot()` isolado do tabuleiro. De volta à thread principal, aplica `match.playCpuTurn(precomputedColumn = coluna)`, somente se a partida ainda estiver no turno da CPU.
3. Caso o usuário clique em `startNewMatch()` enquanto a CPU estiver calculando, a coroutine pendente da CPU é cancelada com segurança (`Job.cancel()`) antes de reiniciar a partida.
4. Ao atingir `Won` ou `Draw`, o placar é incrementado uma única vez por partida, salvo em `ScoreRepository` e `showEndDialog` passa a `true`.

## 4. Critérios de Aceite e Testes (`./gradlew testDebugUnitTest`)
- `MatchViewModelTest` utilizando um `FakeScoreRepository` em memória:
  - Verifica estado inicial (turno vermelho, 21 fichas cada, placar carregado do repositório).
  - Simula jogada humana seguida da resposta automática da CPU.
  - Valida incremento e persistência do placar em vitórias e empates, além de `resetScoreBoard()` e `startNewMatch()`.
  - Valida o fluxo do diálogo de reset: cancelar preserva o placar; confirmar zera o placar e fecha o diálogo (Fase 7).
