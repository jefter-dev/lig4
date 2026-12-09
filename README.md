# Lig 4 (Connect Four) — Android

Aplicativo nativo para **Android** do clássico Lig 4, escrito em **Kotlin** com **Jetpack Compose** e **Material 3**, seguindo **Programação Orientada a Objetos**, **SOLID** e **Clean Architecture**. O jogador humano (fichas **vermelhas**) enfrenta a CPU (fichas **azuis**), que decide suas jogadas com **Minimax e poda Alfa-Beta**.

## Regras

- Tabuleiro vertical de **7 colunas × 6 linhas** (42 espaços); cada jogador tem **21 fichas**.
- O humano sempre começa. A ficha cai na linha mais baixa livre da coluna escolhida.
- Vence quem alinhar **4 fichas** na horizontal, vertical ou diagonal. Com os 42 espaços preenchidos sem vencedor, a partida termina **empatada**.
- O placar (vitórias do humano, vitórias da CPU e empates) é salvo no aparelho e mantido entre sessões.

## Funcionalidades

- Tabuleiro desenhado em `Canvas`, com queda animada das fichas e destaque dourado pulsante na sequência vencedora.
- Cartões de placar com contagem de fichas restantes e indicação animada do turno ativo.
- Faixa de status informando de quem é a vez ou o resultado da partida.
- Botões **Nova Partida** (mantém o placar) e **Zerar Placar** (com confirmação).
- Diálogo de fim de partida com **Jogar Novamente** e **Ver Tabuleiro**.

## Arquitetura

```
app/src/main/java/br/edu/ifpb/lig4/
├── domain/                 # Regras do jogo em Kotlin puro (sem dependências Android)
│   ├── model/              # DiscColor, Disc, Position, MatchState, ScoreBoard
│   ├── board/              # Column, Board, AlignmentDetector
│   ├── player/             # Player, HumanPlayer, CpuPlayer
│   ├── ai/                 # MoveStrategy (Strategy) e MinimaxStrategy
│   └── match/              # Match: orquestra turnos e estados da partida
├── data/repository/        # ScoreRepository e SharedPrefsScoreRepository
├── ui/
│   ├── state/              # MatchUiState e MatchViewModel (MVVM + StateFlow)
│   ├── components/
│   │   ├── board/          # Tabuleiro, seletores de coluna e zonas de toque
│   │   ├── hud/            # ScoreHeader, TurnBanner, ActionFooter
│   │   └── dialogs/        # MatchEndDialog, ResetScoreDialog
│   ├── screen/             # MatchScreen
│   └── theme/              # Cores e tema escuro
└── MainActivity.kt
```

- **Domínio:** entidades encapsuladas e testáveis na JVM; a IA é injetada no `CpuPlayer` via a interface `MoveStrategy`.
- **Dados:** o placar é persistido por trás da abstração `ScoreRepository`, mantendo o domínio desacoplado de `SharedPreferences`.
- **Apresentação:** a UI segue fluxo unidirecional de dados. Os *composables* recebem um `MatchUiState` imutável e emitem eventos para o `MatchViewModel`, que sobrevive a rotações de tela.

A documentação de engenharia completa (diretrizes e PRDs de cada fase) está em [`docs/`](docs/README.md).

## Requisitos

- JDK 17 ou superior
- Android SDK com a plataforma **37.1** instalada (`compileSdk = 37.1`, `targetSdk = 37`, `minSdk = 26`). No Android Studio: *Settings → Android SDK → SDK Platforms → Show Package Details → Android SDK Platform 37.1*
- Arquivo `local.properties` apontando para o SDK (`sdk.dir=...`), criado automaticamente pelo Android Studio

## Testes

Os testes unitários cobrem regras do tabuleiro, fluxo da partida, táticas e tempo de resposta da IA e o `MatchViewModel`. Há também uma auditoria (`RulesComplianceAuditTest`) que joga milhares de partidas aleatórias e confere cada jogada contra um árbitro independente:

```bash
./gradlew testDebugUnitTest
```

Os relatórios ficam em `app/build/reports/tests/testDebugUnitTest/index.html`.

## Gerar e instalar o APK

```bash
# Gera o APK de debug
./gradlew assembleDebug
# Saída: app/build/outputs/apk/debug/app-debug.apk

# Instala em um emulador ou dispositivo conectado (com depuração USB ativa)
./gradlew installDebug
# ou
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Para validar tudo de uma vez:

```bash
./gradlew testDebugUnitTest assembleDebug
```
