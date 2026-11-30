# PRD-03 — Estratégia de IA com Minimax e Poda Alfa-Beta (Fase 4)

## 1. Objetivo
Implementar a inteligência artificial competitiva da CPU (`MinimaxStrategy`) aderente à interface `MoveStrategy`, capaz de jogar com fichas azuis (`DiscColor.BLUE`), antecipar jogadas futuras, buscar vitórias forçadas e bloquear ameaças do jogador humano.

## 2. Escopo Técnico (`br.edu.ifpb.lig4.domain.ai`)
- Classe `MinimaxStrategy(private val maxDepth: Int = 6) : MoveStrategy`.
- Conversão interna do `Board` recebido em representação leve para simulação rápida de nós sem mutar o estado real da partida.

## 3. Regras de Decisão da IA
1. **Vitória Imediata (Prioridade 1):** Se existir qualquer coluna válida onde a ficha da CPU forme 4 em linha neste turno, `MinimaxStrategy` retorna essa coluna imediatamente.
2. **Bloqueio Imediato (Prioridade 2):** Se o oponente (`RED`) tiver uma jogada vencedora imediata no turno seguinte, `MinimaxStrategy` bloqueia essa coluna prioritariamente.
3. **Busca Minimax com Poda Alfa-Beta (Prioridade 3):**
   - Explora a árvore de jogos até `maxDepth` (padrão `6`), alternando níveis maximizadores (`aiColor`) e minimizadores (`aiColor.opponent()`).
   - Pontua vitórias mais curtas com bônus de profundidade (`WIN_SCORE + depth`) para preferir vitórias rápidas e adiar derrotas inevitáveis.
   - Avalia colunas na ordem centralizada `[3, 2, 4, 1, 5, 0, 6]`, maximizando cortes Alfa-Beta e favorecendo controle estratégico do centro.
4. **Função de Avaliação Heurística (Folhas em `depth == 0`):**
   - Bônus posicional para fichas na coluna central (`col = 3`) e adjacentes (`col = 2, 4`).
   - Varredura das **69 janelas possíveis de 4 espaços** (24 horizontais, 21 verticais, 12 diagonais `\` e 12 diagonais `/`), pontuando positivamente trincas e duplas abertas da CPU e penalizando mais fortemente trincas abertas do humano (`3 humanas + 1 vazia`).

## 4. Critérios de Aceite e Testes (`./gradlew testDebugUnitTest`)
- `MinimaxStrategyTest` validando:
  - Escolha da coluna exata para completar 4 fichas azuis (horizontal, vertical e diagonal).
  - Bloqueio obrigatório quando o humano possui 3 fichas vermelhas alinhadas com espaço livre jogável.
  - Preferência pela coluna central (`3`) no início da partida.
  - Respeito estrito a colunas cheias (nunca retorna coluna inválida) e tempo de execução inferior a 100 ms por jogada nos testes.
