# Diretrizes de Backend / Core da Aplicação (`domain` & `data`)

Embora o **Lig 4** seja executado localmente no dispositivo Android, as camadas `domain` e `data` atuam como o **Backend/Core** da aplicação. Elas concentram toda a lógica de negócios, inteligência artificial e persistência de estado, mantendo isolamento estrito da interface gráfica.

---

## 1. Padrões de Código e Nomenclatura

1. **Idioma Exclusivo em Inglês:** Todos os nomes de pacotes, classes, interfaces, métodos, propriedades, constantes e testes unitários devem ser redigidos em inglês claro e idiomático (`Board`, `Column`, `AlignmentDetector`, `HumanPlayer`, `CpuPlayer`, `MinimaxStrategy`).
2. **Comentários Mínimos e Cirúrgicos:**
   - Proibido adicionar comentários redundantes que apenas repetem a assinatura do método ou propriedade.
   - Comentários (sempre em inglês e de 1–2 linhas) só devem existir onde houver decisão algorítmica não óbvia (ex.: ordenação central de colunas para corte Alfa-Beta ou pesos da função heurística).
3. **Zero Dependência Android no Domínio:** Nenhum arquivo dentro de `br.edu.ifpb.lig4.domain.*` pode importar classes de `android.*` ou `androidx.*`. Isso garante portabilidade total e execução instantânea dos testes unitários na JVM.

---

## 2. Princípios de Orientação a Objetos e SOLID

### 2.1. Encapsulamento Estrito
- Estruturas internas de armazenamento (como o array de slots dentro de `Column` ou a lista de `Column` dentro de `Board`) devem ser `private`.
- Nenhuma classe externa pode alterar diretamente uma célula do tabuleiro; toda inserção passa obrigatoriamente por `Board.dropDisc(col, disc)`, preservando a invariante da gravidade.
- O agregado `Match` mantém o `Board` e os jogadores `private`: expõe o tabuleiro apenas pela interface somente leitura `BoardView` e o estoque de fichas por `humanRemainingDiscs` / `cpuRemainingDiscs`. Assim, nenhuma camada externa consegue jogar fora de turno ou consumir fichas sem passar pelas regras da partida.

### 2.2. Herança e Polimorfismo (`Player`)
- A classe abstrata `Player` encapsula os atributos e invariantes comuns a qualquer participante: `name`, `color: DiscColor` e o estoque individual de **21 fichas** (`remainingDiscs`, `hasDiscs()`, `consumeDisc()`, `resetDiscs()`).
- `HumanPlayer` e `CpuPlayer` especializam `Player`. `CpuPlayer` agrega uma instância de `MoveStrategy` para decidir sua jogada de maneira polimórfica.

### 2.3. Padrão *Strategy* (`MoveStrategy`)
- A interface `MoveStrategy` define o contrato `selectColumn(board: BoardView, aiColor: DiscColor): Int` (a estratégia só precisa ler o tabuleiro).
- Permite injetar `MinimaxStrategy` em produção e estratégias determinísticas/mockadas durante testes unitários de `Match` e `MatchViewModel`.

### 2.4. Responsabilidade Única (SRP)
- `Column`: gerencia exclusivamente o empilhamento vertical de até 6 objetos `Disc`.
- `Board`: coordena as 7 instâncias de `Column`, valida jogadas e gera cópias seguras (`snapshot()`) para simulação e renderização.
- `AlignmentDetector`: avalia apenas se a última jogada formou uma sequência de 4+ fichas da mesma cor nas 4 direções.
- `Match`: orquestra turnos, consumo de fichas dos jogadores e transições de `MatchState` (`InProgress`, `Won`, `Draw`).
- `ScoreRepository`: abstrai a leitura/gravação de `ScoreBoard`, isolando `SharedPreferences` na camada `data`.

---

## 3. Diagrama de Classes do Core

```mermaid
classDiagram
    direction TB

    class DiscColor {
        <<enumeration>>
        RED
        BLUE
        +opponent() DiscColor
    }

    class Disc {
        +color: DiscColor
    }

    class Position {
        +row: Int
        +col: Int
    }

    class Player {
        <<abstract>>
        +name: String
        +color: DiscColor
        +remainingDiscs: Int
        +hasDiscs() Boolean
        +consumeDisc() Disc
        +resetDiscs()
    }

    class HumanPlayer
    class CpuPlayer {
        -strategy: MoveStrategy
        +chooseColumn(board: BoardView) Int
    }

    class MoveStrategy {
        <<interface>>
        +selectColumn(board: BoardView, aiColor: DiscColor) Int
    }

    class MinimaxStrategy {
        -maxDepth: Int
        +selectColumn(board: BoardView, aiColor: DiscColor) Int
    }

    class Column {
        -slots: Array~Disc?~
        +isFull() Boolean
        +lowestEmptyRow() Int?
        +discAt(row: Int) Disc?
        +drop(disc: Disc) Int
        +copy() Column
        +clear()
    }

    class BoardView {
        <<interface>>
        +moveCount: Int
        +isFull() Boolean
        +canDrop(col: Int) Boolean
        +validColumns() List~Int~
        +discAt(row: Int, col: Int) Disc?
        +snapshot() Board
    }

    class Board {
        -columns: List~Column~
        +dropDisc(col: Int, disc: Disc) Position
        +reset()
    }

    class AlignmentDetector {
        +findWinningLine(board: BoardView, origin: Position) List~Position~?
    }

    class Match {
        -board: Board
        -humanPlayer: HumanPlayer
        -cpuPlayer: CpuPlayer
        +board: BoardView
        +humanRemainingDiscs: Int
        +cpuRemainingDiscs: Int
        +state: MatchState
        +lastMove: Position?
        +playHumanTurn(col: Int) MatchState
        +playCpuTurn(precomputedColumn: Int?) MatchState
        +reset()
    }

    class ScoreRepository {
        <<interface>>
        +load() ScoreBoard
        +save(score: ScoreBoard)
        +clear()
    }

    Player <|-- HumanPlayer
    Player <|-- CpuPlayer
    CpuPlayer --> MoveStrategy
    MoveStrategy <|.. MinimaxStrategy
    BoardView <|.. Board
    Board *-- "7" Column
    Column o-- "0..6" Disc
    Match *-- Board
    Match *-- HumanPlayer
    Match *-- CpuPlayer
    Match --> AlignmentDetector
```

---

## 4. Concorrência, Segurança de Estado e Testes

1. **Snapshots Imutáveis para Simulação e UI:** Sempre que o `Board` for exposto para a UI ou passado para `MinimaxStrategy`, deve-se utilizar `board.snapshot()` (ou estrutura equivalente isolada) para evitar mutação concorrente entre threads.
2. **Execução fora da Main Thread:** Cálculos intensivos (`MinimaxStrategy`) devem rodar sob um `CoroutineDispatcher` injetável (`Dispatchers.Default` por padrão), permitindo substituição por `UnconfinedTestDispatcher` / `StandardTestDispatcher` em testes.
3. **Testes Unitários Determinísticos:** Cada classe do `domain` deve possuir testes JUnit cobrindo caminho feliz, limites de borda (`col = 0`, `col = 6`, `row = 0`, `row = 5`), tentativas inválidas (coluna cheia, jogo já encerrado) e empate com 42 fichas.
