# Diretrizes de Frontend / Mobile UI (`ui`)

A camada `ui` representa o **Frontend** do aplicativo Android, construída inteiramente de forma declarativa com **Jetpack Compose** e organizada segundo o padrão **MVVM (Model-View-ViewModel)** com **Fluxo Unidirecional de Dados (UDF)**.

---

## 1. Arquitetura Reativa e Estado Unidirecional (UDF)

```mermaid
flowchart LR
    UI["Composables (MatchScreen)"] -- "Eventos (onSelectColumn, onNewMatch)" --> VM["MatchViewModel"]
    VM -- "Comandos OO" --> DOMAIN["Match & ScoreRepository"]
    DOMAIN -- "Snapshot & MatchState" --> VM
    VM -- "StateFlow<MatchUiState>" --> UI
```

1. **Fonte Única de Verdade (`MatchUiState`):**
   - Toda informação necessária para desenhar a tela reside em uma `data class MatchUiState` imutável exposta como `StateFlow<MatchUiState>`.
   - *Composables* nunca chamam métodos mutáveis do domínio diretamente; eles apenas emitem eventos (`(Int) -> Unit`, `() -> Unit`) para cima (*State Hoisting*).
2. **Prevenção de Condições de Corrida no Toque:**
   - A propriedade derivada `canHumanInteract` garante que toques nas colunas fiquem desabilitados enquanto `isCpuThinking == true` ou quando a partida não estiver em `MatchState.InProgress(DiscColor.RED)`.
3. **Sobrevivência a Mudanças de Configuração:**
   - Como a `Partida` (`Match`) vive dentro de `MatchViewModel`, rotações de tela ou recomposições preservam a partida em andamento sem reiniciar o tabuleiro.

---

## 2. Componentização e Organização Visual

- **Componentes Coesos e Pequenos:** Separar responsabilidades visuais em arquivos distintos dentro de `ui/components/` (código e eventuais comentários críticos 100% em inglês e sucintos, mantendo textos visíveis da UI em português):
  - `BoardSection.kt` — Seletores superiores de coluna + `Canvas` do tabuleiro 7×6 + zonas de clique e animações de ficha.
  - `ScoreHeader.kt` — Cabeçalho + cartões de pontuação de `Human` e `CPU` (com estoque de fichas e indicador de turno) + badge de empates.
  - `TurnBanner.kt` — Faixa dinâmica informando de quem é a vez ou o resumo do resultado final.
  - `ActionFooter.kt` — Barra inferior com botões de nova partida e reinício de placar.
  - `MatchDialogs.kt` — Diálogo de encerramento de partida (`MatchEndDialog`) e diálogo de confirmação de limpeza do placar (`ResetScoreDialog`).
- **Stateless Composables:** Todos os subcomponentes devem receber apenas dados primitivos/snapshots e lambdas de callback, facilitando manutenção, leitura e `@Preview`.

---

## 3. Diretrizes de Desenho Vetorial (`Canvas`) e Animações

1. **Proporção Geométrica Exata:** O container do tabuleiro deve manter `aspectRatio(7f / 6f)` e largura máxima limitada (`widthIn(max = 520.dp)`) para escalar com perfeição tanto em smartphones compactos quanto em telas maiores/paisagem.
2. **Performance na Renderização:**
   - Evitar alocações desnecessárias dentro do escopo `DrawScope` sempre que possível.
   - Utilizar gradientes radiais sutis e sulco circular interno para dar profundidade tátil às fichas vermelhas e azuis sobre o fundo escuro chanfrado.
3. **Animações com Propósito:**
   - **Queda de Ficha (`Animatable`):** Animar a coordenada vertical `Y` apenas da ficha correspondente a `lastMove` (disparada por um identificador incremental `moveSequence`), durando ~300 ms com `FastOutSlowInEasing`.
   - **Destaque de Vitória:** Aplicar pulsação suave (`rememberInfiniteTransition`) em dourado (`VictoryGold`) sobre o contorno das 4+ fichas alinhadas e sobre a linha vetorial que as conecta.

---

## 4. Sistema de Cores e Acessibilidade

| Token Semântico | Hexadecimal | Uso na Interface |
| :--- | :---: | :--- |
| `DeepBackground` | `#0B1120` | Fundo principal da tela (*Edge-to-Edge*). |
| `SurfaceSlate` / `SurfaceElevated` | `#1E293B` / `#283548` | Cartões de placar, banners e diálogos. |
| `HumanRedLight` / `Primary` / `Dark` | `#F87171` / `#EF4444` / `#B91C1C` | Ficha e destaques do Jogador Humano. |
| `CpuBlueLight` / `Primary` / `Dark` | `#60A5FA` / `#3B82F6` / `#1D4ED8` | Ficha e destaques da CPU. |
| `VictoryGold` | `#FACC15` | Destaque das fichas alinhadas vencedoras e empates. |

- **Semântica e Áreas de Toque:** Cada uma das 7 colunas interativas deve expor `contentDescription = "Column ${col + 1}"` e cobrir toda a altura do tabuleiro para garantir precisão de toque em qualquer tamanho de tela.
