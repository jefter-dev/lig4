# PRD-02 — Motor de Jogo Orientado a Objetos (Fase 3)

## 1. Objetivo
Implementar o núcleo de domínio do **Lig 4** seguindo rigorosamente **Programação Orientada a Objetos**, encapsulando o tabuleiro `7×6` (`42` casas), os jogadores com estoque individual de `21` fichas, a física de gravidade por coluna e a verificação de alinhamento vencedor ou empate.

## 2. Escopo e Entidades (`br.edu.ifpb.lig4.domain`)

### 2.1. Modelos de Valor (`domain/model`)
- `enum class DiscColor { RED, BLUE }` com método `opponent(): DiscColor`.
- `data class Disc(val color: DiscColor)`.
- `data class Position(val row: Int, val col: Int)`.
- `sealed interface MatchState`:
  - `data class InProgress(val currentTurn: DiscColor) : MatchState`
  - `data class Won(val winner: DiscColor, val winningCells: List<Position>) : MatchState`
  - `data object Draw : MatchState`
- `data class ScoreBoard(val humanWins: Int = 0, val cpuWins: Int = 0, val draws: Int = 0)` com métodos `recordWin(color: DiscColor)` e `recordDraw()`.

### 2.2. Hierarquia de Jogadores (`domain/player` & `domain/ai`)
- `abstract class Player(val name: String, val color: DiscColor, initialDiscs: Int = 21)`:
  - Controla `remainingDiscs`, `hasDiscs()`, `consumeDisc(): Disc` e `resetDiscs()`.
- `class HumanPlayer(name: String = "Human") : Player(name, DiscColor.RED)`.
- `fun interface MoveStrategy { fun selectColumn(board: Board, aiColor: DiscColor): Int }`.
- `class CpuPlayer(private val strategy: MoveStrategy, name: String = "CPU") : Player(name, DiscColor.BLUE)`:
  - Método `chooseColumn(board: Board): Int` delegando para `strategy.selectColumn(board.snapshot(), color)`.

### 2.3. Tabuleiro e Detecção de Alinhamento (`domain/board`)
- `class Column(private val capacity: Int = 6)`:
  - Encapsula os slots verticais (`row = 0` no topo até `row = 5` na base).
  - Expõe `isFull()`, `lowestEmptyRow()`, `discAt(row)`, `drop(disc): Int`, `copy()` e `clear()`.
- `class Board`:
  - Composto por `7` objetos `Column` (`42` espaços totais).
  - Expõe `moveCount`, `isFull()`, `canDrop(col)`, `validColumns()`, `discAt(row, col)`, `dropDisc(col, disc): Position`, `snapshot(): Board` e `reset()`.
- `class AlignmentDetector(private val connectLength: Int = 4)`:
  - Método `findWinningLine(board: Board, origin: Position): List<Position>?` inspecionando as 4 direções (`horizontal`, `vertical`, `diagonal \` e `diagonal /`) a partir da última `Position` jogada e retornando a lista ordenada de coordenadas vencedoras quando `size >= 4`.

### 2.4. Agregado da Partida (`domain/match`)
- `class Match(val humanPlayer: HumanPlayer, val cpuPlayer: CpuPlayer, private val detector: AlignmentDetector = AlignmentDetector())`:
  - Inicia sempre em `MatchState.InProgress(DiscColor.RED)`.
  - `playHumanTurn(col: Int): MatchState` valida turno humano, coluna livre e disponibilidade de fichas, consome 1 ficha vermelha, aplica no `Board` e atualiza `state`.
  - `playCpuTurn(): MatchState` valida turno da CPU, consulta `cpuPlayer.chooseColumn(board)`, consome 1 ficha azul e atualiza `state`.
  - `reset()` restaura tabuleiro vazio, devolve as 21 fichas a cada jogador e reinicia o turno em `DiscColor.RED`.

## 3. Regras e Casos de Borda
1. Jogar em coluna fora de `0..6` ou já com 6 fichas deve lançar `IllegalArgumentException` (ou ser rejeitado por `canDrop`).
2. Tentar jogar quando `state !is MatchState.InProgress` ou fora do turno correspondente não deve alterar o tabuleiro.
3. Alinhamentos de 5, 6 ou 7 fichas (ao conectar dois segmentos separados) devem retornar todas as coordenadas alinhadas como vitória válida.
4. Na 42ª jogada sem alinhamento de 4 fichas, `state` transita obrigatoriamente para `MatchState.Draw` e ambos os jogadores terminam com `0` fichas restantes.

## 4. Critérios de Aceite e Testes (`./gradlew testDebugUnitTest`)
- Testes unitários cobrindo:
  - Tabuleiro inicial vazio (42 casas) e 21 fichas por jogador.
  - Empilhamento por gravidade (`row 5` até `row 0`) e bloqueio de coluna cheia.
  - Detecção de vitória horizontal, vertical, diagonal principal e diagonal secundária.
  - Empate completo em 42 jogadas.
  - Fluxo completo de `Match` usando uma `MoveStrategy` determinística de teste.
