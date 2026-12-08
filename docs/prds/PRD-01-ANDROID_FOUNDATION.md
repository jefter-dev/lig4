# PRD-01 — Fundação do Projeto Android e Tema Base (Fase 2)

## 1. Objetivo
Configurar a estrutura base compilável do aplicativo Android nativo utilizando **Gradle Kotlin DSL**, **Jetpack Compose** e **Material 3**, estabelecendo a identidade visual (ícone adaptativo e paleta de cores) e um ponto de entrada (`MainActivity`) funcional.

## 2. Escopo da Entrega
- **Incluído:**
  - Arquivos de build Gradle (`settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `app/build.gradle.kts`, `proguard-rules.pro` e Gradle Wrapper).
  - Manifesto Android (`AndroidManifest.xml`), strings e tema XML *NoActionBar*.
  - Ícone adaptativo vetorial do Lig 4 (`mipmap-anydpi/ic_launcher`, `ic_launcher_round`, *foreground* e *background* com grade 2×2 vermelha e azul, e camada *monochrome* para ícones temáticos do Android 13+).
  - Sistema de cores e tema Compose (`ui/theme/Color.kt` e `ui/theme/Theme.kt`).
  - `MainActivity.kt` configurada em modo *Edge-to-Edge* renderizando um placeholder inicial limpo do Lig 4.
- **Fora do Escopo:** Regras de negócio do jogo, IA, persistência e tela interativa final (entregues nas Fases 3 a 7).

## 3. Especificações Técnicas
- **Application ID / Namespace:** `br.edu.ifpb.lig4`
- **Versões de SDK:** `minSdk = 26`, `targetSdk = 37`, `compileSdk = 37.1` (*revisão:* `targetSdk` atualizado de `35` para acompanhar o `compileSdk`; `compileSdk` na versão menor `37.1`, exigida pelo Compose `1.13`)
- **Java / Kotlin Target:** JVM 17
- **Stack UI:** Jetpack Compose + Material 3 (zero uso de React Native)

## 4. Critérios de Aceite e Validação Manual
1. Executar `./gradlew assembleDebug` sem erros ou avisos bloqueantes.
2. O APK gerado instala em emulador/dispositivo Android exibindo o ícone customizado do Lig 4 e a tela base com fundo escuro `#0B1120`.
3. Nenhum arquivo temporário de build aparece pendente no `git status` (validando o `.gitignore`).
