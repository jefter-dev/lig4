# Documentação Oficial — Lig 4 (Connect Four)

Bem-vindo à documentação de engenharia do projeto **Lig 4**, um aplicativo nativo para **Android** desenvolvido em **Kotlin** e **Jetpack Compose** sob princípios estritos de **Programação Orientada a Objetos (POO)** e **Clean Architecture**.

---

## 1. Visão Geral e Regras Oficiais do Jogo

O **Lig 4** é disputado em um tabuleiro vertical de **7 colunas × 6 linhas** (**42 espaços**), onde cada jogador recebe **21 fichas** da sua cor:

- **Jogador Humano (`DiscColor.RED`):** Sempre utiliza fichas **vermelhas** e inicia todas as partidas.
- **CPU (`DiscColor.BLUE`):** Sempre utiliza fichas **azuis** e decide suas jogadas via inteligência artificial (`MinimaxStrategy` com poda Alfa-Beta).
- **Gravidade:** Ao escolher uma coluna disponível (`0..6`), a ficha ocupa a linha mais baixa ainda vazia daquela coluna.
- **Fim de Partida:**
  - **Vitória:** Primeiro jogador a alinhar **4 (ou mais) fichas** consecutivas na horizontal, vertical ou diagonal (`\` ou `/`).
  - **Empate:** Preenchimento completo dos **42 espaços** sem que nenhum jogador forme linha de 4 fichas.
- **Placar Acumulado:** O aplicativo contabiliza e persiste localmente as vitórias do humano, vitórias da CPU e empates entre sessões.

---

## 2. Índice da Documentação

### Diretrizes de Arquitetura e Boas Práticas (`guidelines/`)
1. [BACKEND_CORE_GUIDELINES.md](guidelines/BACKEND_CORE_GUIDELINES.md) — Padrões de POO, SOLID, encapsulamento do domínio, arquitetura da IA, persistência desacoplada, política de código em inglês e testes unitários.
2. [FRONTEND_UI_GUIDELINES.md](guidelines/FRONTEND_UI_GUIDELINES.md) — Arquitetura reativa MVVM, *Unidirectional Data Flow* (UDF), componentização em Jetpack Compose, desenho vetorial em `Canvas`, animações e prevenção de estados inválidos na UI.

### Especificações por Entrega (`prds/`)
| Documento | Fase | Escopo Resumido |
| :--- | :---: | :--- |
| [PRD-01-ANDROID_FOUNDATION.md](prds/PRD-01-ANDROID_FOUNDATION.md) | **Fase 2** | Configuração Gradle, Android SDK, ícone vetorial, paleta de cores, tema escuro e `MainActivity` base. |
| [PRD-02-OO_GAME_ENGINE.md](prds/PRD-02-OO_GAME_ENGINE.md) | **Fase 3** | Entidades OO (`Column`, `Board`, `Player`, `HumanPlayer`, `CpuPlayer`, `AlignmentDetector`, `Match`, `ScoreBoard`) + testes JUnit. |
| [PRD-03-AI_STRATEGY.md](prds/PRD-03-AI_STRATEGY.md) | **Fase 4** | Padrão *Strategy* com `MinimaxStrategy` (poda Alfa-Beta e avaliação heurística de janelas) + testes táticos. |
| [PRD-04-STATE_AND_STORAGE.md](prds/PRD-04-STATE_AND_STORAGE.md) | **Fase 5** | Persistência local (`ScoreRepository` / `SharedPrefsScoreRepository`) e orquestração reativa (`MatchViewModel`) + testes. |
| [PRD-05-BOARD_CANVAS_AND_ANIMATIONS.md](prds/PRD-05-BOARD_CANVAS_AND_ANIMATIONS.md) | **Fase 6** | Seletores de coluna, tabuleiro 7×6 em `Canvas`, animação de queda das fichas e destaque dourado da vitória. |
| [PRD-06-HUD_SCOREBOARD_AND_DIALOGS.md](prds/PRD-06-HUD_SCOREBOARD_AND_DIALOGS.md) | **Fase 7** | Cabeçalho, cartões de placar com contagem das 21 fichas, banner de turno, controles, modais e `README.md` raiz. |
