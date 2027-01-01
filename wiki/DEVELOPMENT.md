# SerpMaxEMU Wiki - Desenvolvimento

## Requisitos de Ambiente de Desenvolvimento

### Sistema Operacional

| SO | Status |
|----|--------|
| **Windows 10/11** | Testado e funciona via WSL2 ou CMD/PowerShell normal |
| **Linux (Ubuntu 22.04+)** | Funciona nativamente | 
| **macOS 13+** | Funciona via Homebrew/JavaX |

### Ferramentas Obrigatórias

| Ferramenta | Versão Mínima | Como instalar |
|------------|----------------|---------------|
| **Git** | 2.30+ | `sudo apt install git` (Linux) <br> `choco install git` (Windows) <br> `brew install git` (macOS) |
| **Java JDK** | 17 (Temurin/OpenJDK) | `SDKMAN: sdk install java 17.0.21-hotspot` <br> Ou download em https://adoptium.net |
| **Gradle** | 8.9 (wrapper incluso) | Já incluso na pasta `gradle/wrapper/` do projeto |
| **Android SDK** | API 35 (compileSdk) | `smanager --install "platforms;android-35"` <br> `smanager --install "build-tools;35.0.0"` |
| **Python** (apenas para test-catalog) | 3.8+ | Geralmente já vem no sistema | 

### Variáveis de Ambiente Necessárias

```sh
# No Linux/macOS (adicionar ao .bashrc ou .zshrc):
export ANDROID_HOME=$HOME/Library/Android/sdk  # macOS
export ANDROID_HOME=$HOME/Android/Sdk           # Linux
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/tools

# No Windows: configurar via Painel de Controle → Sistema → Configurações avançadas → Variáveis de ambiente
```

## Estrutura do Projeto

```
SerpMaxEMU/
├── gradle/                   # Configurações do Gradle wrapper (gradle-wrapper.jar, properties)
├── app/                      # Módulo aplicação Android principal
│   ├── build.gradle.kts      # Plugins e configurações de build (versionCode, versionName, etc.)
│── src/
│   └── main/
│       ├── AndroidManifest.xml   # Activities, queries SAf, permissões, temas
│       ├── java/
│       │   └── dev/serpmaxemu/
│       │       ├── MainActivity.java     # Código da UI (6.000 linhas)
│       │   ├── CatalogRules.java       # Regras puras de catálogo (Java - rode soh com sh tools/test-catalog.sh)
│       │   └── CatalogRulesTest.java   # Testes unitários de CatRules (Java puro)
│       └── res/
│           ├── layout/           # Arquivos XML de layout (activity_main.xml, etc.)
│           ├── drawable/           # Ícones e imagens (serp_icon.xml)
│           ├── values/             # strings.xml, colors.xml, styles.xml
│           └── androidManifest.xml
├── docs/                     # Documentação para website/SEO (HTML, JSON-LD, robots, sitemap)
├── tools/                    # Ferramentas auxiliares
│   └── test-catalog.sh         # Teste puro de CatRules (roda com qualquer sh, sem Android)
├── Android.bp                # Módulo AOSP (compilável com `m SerpMaxEMU`)
├── LICENSE                   # Licença do projeto (MIT)
├── README.md                 # Visão geral rápida
└── wiki/                     # Esta wiki (documentação markdown)
```

## Como Executar os Testes de Catálogo (Sem Android)

O projeto inclui um teste unitário puro em Java que não requer dispositivo Android nem SDK compilado.

```sh
# No diretório do projeto:
sh tools/test-catalog.sh
```

### O que esse teste faz

Roda a classe `CatalogRulesTest` principal, que testa:

- `normalizeTitle`: limpeza de títulos (remover barras, espaços múltiplos, pontos iniciais/finais).
- `titleFromName`: extrair título removendo extensão (ex: "Super Game.ROM" → "Super Game").
- `extension`: extrair extensão do nome (ex: "disc.CHD" → "chd").
- `guessSystem`: detectar plataforma pela extensão (ex: "Pokemon Emerald.gba" → "Game Boy Advance").
- `systemHints`: tamanho do mapa de extensões (deve ter >= 20).
- `reservedSystem`: verificar nomes reservados ("Todos", "Sem plataforma").
- `cleanSystemName`: limpar nome de sistema (remover espaços extras, limitar tamanho).
- `matches`: busca em título (needle no haystack).
- `compareTitles`: comparação ordenada de títulos.
- `canOpen`: validar se todos os parâmetros (uri, mime, emulator, handlerResolve) são preenchidos.
- `validPackageName`: validar se string é um pacote Java válido (ex: `org.example.emulator`).
- `isNewDocument`: verificar se URI já foi importada.

### Esperado após rodar os testes

```
Testes do catálogo aprovados.
```

Se aparecer algum `AssertionError`, significa que alguma regra de catálogo foi alterada e os testes precisam ser atualizados.

## Como Adicionar Novas Regras em `CatalogRules.java`

1. Abra `app/src/main/java/dev/serpmaxemu/CatalogRules.java`.
2. O arquivo contém vários métodos estáticos — cada um corresponde a um teste na classe `CatalogRulesTest`.
3. Para adicionar uma nova funcionalidade:
   - Implemente o método no `CatalogRules.java`.
   - Adicione um teste correspondente em `CatalogRulesTest.java` na seção `main`.
   - Rode `sh tools/test-catalog.sh` para verificar.
4. **Importante**: Nunca mude a assinatura dos métodos existentes, pois isso quebra os testes.

### Exemplos de Métodos Principais

| Método | Descrição | Teste Correspondente |
|--------|-----------|----------------------|
| `normalizeTitle(String)` | Remove barras, espaços múltiplos, pontos iniciais/finais | `equal("Super Mario", CatalogRules.normalizeTitle("  Super   Mario  "));` |
| `extension(String)` | Extrair extensão do nome (último . e o que vem depois) | `equal("chd", CatalogRules.extension("disc.CHD"));` |
| `guessSystem(String)` | Retornar nome do sistema pela extensão | `equal("Game Boy Advance", CatalogRules.guessSystem("Pokemon Emerald.gba"));` |
| `validPackageName(String)` | Validar se é um pacote Java | `equal(true, CatalogRules.validPackageName("org.example.emulator"));` |
| `isNewDocument(String, Set)` | Verificar se URI já foi importada | `equal(false, CatalogRules.isNewDocument("content://already-imported", imported));` |
| `compareTitles(String, String)` | Comparação ordenada (usado para sort) | `equal(true, CatalogRules.compareTitles("A", "b") < 0);` |
| `matches(String title, String search)` | Busca de substring em título normalize | `equal(true, CatalogRules.matches("Super Mario World.sfc", "mario"));` |

## Como Compilar o APK de Depuração

```sh
# No diretório do projeto:
gradle assembleDebug
```

### Local do APK gerado

```
app/build/outputs/apk/debug/app-debug.apk
```

### Assinatura e Versionamento

O `build.gradle.kts` contém:

```kotlin
defaultConfig {
    applicationId = "dev.serpmaxemu"
    minSdk = 26
    targetSdk = 35
    versionCode = 2   # Incrementa a cada upload/new release
    versionName = "0.2.0"  # Versão semântica visível ao usuário
}
```

- **versionCode**: Número interno, deve ser incrementado a cada upload na Play Store ou sideload.
- **versionName**: Versão visível ao usuário (ex: "0.3.0").

### Compilação para AOSP

```sh
# No diretório raiz do projeto (dentro de uma árvore AOSP):
m SerpMaxEMU
```

O resultado ficará em `out/target_product/system/app/SerpMaxEMU/`.

## Convenções de Código

### Java Code Style

- Nomes de classes e métodos em **camelCase**.
- Namespaces de classes em **lowercase** (ex: `dev.serpmaxemu.CatalogRules`).
- Comentários em **inglês** (apesar do projeto ser descrito em português na wiki/readme).
- Linhas não devem ultrapassar 120 caracteres.
- As chaves `{` devem estar no final da linha anterior.
- Espaços em volta de operadores binários (`+`, `-`, `&&`, `||`).

### Commit Messages

- Use voz passada: "Adicionar suporte a Atari 2600" (não "Adicionado suporte").
- Se corrigir bug: "Corrigir validação de pacote nulo" (não "Fix null package validation").
- Se refatorar: "Refatorar método normalizeTitle para usar regex" (não "Mudei o normalizeTitle").

### Pull Request Guidelines

1. Fork o repositório.
2. Crie uma branch: `git checkout -b feature/nova-funcionalidade`.
3. Faça as alterações.
4. Rode `sh tools/test-catalog.sh` — todos os testes devem passar.
5. Comite: `git commit -m "Adicionar suporte a Atari 2600"`.
6. Envie: `git push origin feature/nova-funcionalidade`.
7. Abra Pull Request no GitHub, descrevendo o que foi feito e por que.

## Depuração (Debug)

### No Android Studio

1. Abra o projeto em `Android Studio`.
2. Configure um dispositivo virtual ou conecte um aparelho físico.
3. Toque em "Run 'app'" (triângulo verde).
4. Use o logcat para ver mensagens de erro: `adb logcat -s MainActivity`.

### Via Linha de Comando

```sh
# Ver erros de tempo de execução:
adb logcat *:E MainActivity:V | head -50

# Instalar APK novo:
adb install app/build/outputs/apk/debug/app-debug.apk

# Desinstalar:
adb uninstall dev.serpmaxemu
```

## Problemas Conhecidos

| Problema | Causa | Workaround |
|----------|-------|------------|
| `AssertionError: Esperado <Super Mario>, obtido <Super Mario>` | Teste antigo com espaços extras — já foi corrigido em `4623070`. | Atualizar `CatalogRulesTest.java`. |
| Build falha no GitHub Actions | Stubs do Android desatualizados após atualização do Gradle. | Revisar e atualizar `gen_stubs.py` e `split_stubs.py`. |
| "App parou" ao abrir jogo específico | Emulador não resolve `ACTION_VIEW` para o MIME do arquivo. | Cadastrar emulador correto ou verificar manifest do emulador. |
| Detecção de plataforma não funciona para extensão rara | Extensão não está no mapa `SYSTEM_BY_EXTENSION` em `CatalogRules.java`. | Adicionar nova linha no bloco `static {`. |

## Próximos Passos para Desenvolvedores

1. **Explorar o código**: Clone o repositório, rode `sh tools/test-catalog.sh` para garantir que tudo passa.
2. **Experimente alterações**: Mude algo pequeno em `CatalogRules.java` e rode os testes para ver o efeito.
3. **UI changes**: Edite os arquivos em `app/src/main/res/layout/` e `MainActivity.java` — recompile com `gradle assembleDebug`.
4. **AOSP integration**: Tente compilar com `m SerpMaxEMU` em uma árvore AOSP limpa.
5. **Contribuir**: Abra Issues no GitHub para discutir novas funcionalidades ou correções de bugs.

---

*Este documento faz parte da wiki do SerpMaxEMU e é atualizado junto com as releases. Para sugestões ou correções, abra uma Issue no repositório etiquetando "development".*