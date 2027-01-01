# SerpMaxEMU Wiki - Primeiros Passos

## Instalação do APK de Depuração

```sh
# No diretório do projeto:
sh tools/test-catalog.sh

gradle assembleDebug

# O APK ficará em:
app/build/outputs/apk/debug/app-debug.apk
```

## Primeiro Uso no Aparelho

1. **Transfira o APK** para o seu aparelho Android 8.0+ (pode usar USB, email ou qualquer compartilhamento de arquivos).
2. **Toque no APK** para instalar. Se aparecer aviso de "fontes desconhecidas", vá em Configurações → Segurança e permita instalações de fontes desconhecidas (apenas para este instalador).
3. **Abra o SerpMaxEMU** pela gaveta de aplicativos ou pelo ícone na tela inicial.

## Primeiras Ações

### Tela Inicial

Ao abrir, você verá:
- Um cabeçalho "SERPMAXEMU · Android 8+ · v0.3.0"
- Texto explicativo: "Seus arquivos, sua escolha. Nada é baixado ou incluído."
- Botão flutuante "+ Importar jogos"

### Importando Seus Primeiros Jogos

1. Toque em **+ Importar jogos**.
2. O seletor de documentos do Android abrirá.
3. Navegue até a pasta onde seus arquivos de jogo estão (`.gba`, `.nes`, `.sfc`, `.chd`, etc.).
4. **Toque em selecionar** um ou vários arquivos.
5. Os arquivos serão processados e adicionados ao catálogo instantaneamente.
6. Você verá um toast: "1 jogo adicionado." ou "3 jogo(s) adicionado(s)."

### Navegando pela Biblioteca

Após a importação, você verá:

- **Resumo superior**: "X jogos · Y favoritos · Z plataformas · W emuladores"
- **Filtros horizontais**: "Todos", "Sem plataforma", nomes das plataformas cadastradas, "★ Favoritos", "Ordem: A–Z"
- **Área de lista**: Jogos cadastrados, cada um com:
  - Título do jogo
- **Botão de ação**: "Abrir" (se houver emulador compatível) ou "Catalogado"
- **Botão de estrela**: Para marcar/desmarcar favorito
- **Botão de três pontos (⋮)**: Menu com ver detalhes, renomear, escolher plataforma/emulador, remover

### Primeiro Jogo Aberto

1. Cadastrar um emulador: Em Configurações → Emuladores, digite o pacote (ex: `com.example.emulator`).
2. Certifique-se de que o emulador declare `ACTION_VIEW` para o tipo MIME do seu arquivo.
3. Toque em "Abrir" em qualquer jogo catalogado.
4. Se tudo estiver correto, o Android abrirá o arquivo com o emulador.
5. Se não, você verá: "Apenas catalogado: cadastre um emulador e confirme compatibilidade Android."

---

# 4. Perguntas Frequentes (FAQ)

## Posso usar o SerpMaxEMU sem emulador instalado?

Sim. Jogos sem emulador cadastrado são apenas catalogados. O app não abre o jogo e não simula uma inicialização. Quando você cadastrar um emulador depois, poderá tentar abrir novamente.

## Por que alguns jogos mostram "Apenas catalogado · sem integração confirmada"?

Isso significa que o app não conseguiu encontrar um emulador cadastrado para esse jogo, ou o emulador instalado não resolve `ACTION_VIEW` para o tipo MIME desse arquivo específico. O jogo continua seguro no catálogo — você pode cadastrar um emulador e tentar novamente.

## O app consome bateria ou dados móveis em segundo plano?

Não. O app não tem serviços rodando em segundo plano, não faz varredura de armazenamento e não transfere dados para servidores externos. Todo o processamento acontece quando você abre o app ou realiza uma ação explicitamente.

## O SerpMaxEMU roda em qualquer Android 8+?

Teoricamente, sim. O app foi desenvolvido e testado em Android 8.0 (API 26) até Android 14 (API 34). Algumas funcionalidades avançadas (Game Mode, immersive mode) exigem API 31+.

## Posso mover os arquivos de jogo após catalogá-los?

Não recomendo. O catálogo guarda a origem do arquivo (URI). Se você mover o arquivo para outra pasta, o catálogo pode perder o acesso dependendo do provedor de arquivos. O ideal é manter os arquivos no local original ou exportar/importar o catálogo se precisar reorganizar.

## O que fazer se o app travar?

1. Tente exportar seu catálogo (Configurações → Exportar catálogo) antes de qualquer coisa.
2. Desinstale e reinstale o app — seus arquivos ficarão intactos (são externos).
3. Ao reinstalar, use "Importar catálogo" para restaurar os registros, e depois "Selecionar arquivos" para reconectar os documentos.

## O SerpMaxEMU usa acesso de root?

Não. O app não requer root em nenhuma circunstância. Todas as operações de arquivo são feitas via Storage Access Framework (SAF) ou intents normais do Android.

## Posso usar o app em vários aparelhos?

Sim. Você pode exportar o catálogo em JSON em um aparelho e importir no outro. Porém, os arquivos de jogo em si não são copiados — em cada aparelho, você precisará selecionar os arquivos novamente pelo seletor de documentos.

## O que acontece se eu limpar os dados do app (Configurações → Aplicativos → SerpMaxEMU → Limpar dados)?

Todos os registros do catálogo (jogos, plataformas, emuladores) serão apagados do aparelho. Seus arquivos de jogo permanecerão onde estão. Você terá que importar tudo novamente do zero.

---

# 5. Compilação e Contribuição

## Requisitos para Compilar no Computador

| Componente | Versão Mínima |
|------------|----------------|
| **Sistema Operacional** | Qualquer com Java 17 e Gradle 8.9 (testado em Windows 10/11, Linux Ubuntu 22.04, macOS 13) |
| **Java Development Kit** | JDK 17 (OpenJDK ou Temurin) |
| **Gradle** | 8.9 (wrapper incluso no projeto) |
| **Android SDK** | SDK 35 (compileSdk), Build Tools 35.0.0 |
| **Git** | Para clonar o repositório e histórico |

## Passo a Passo para Compilar

```sh
# 1. Clone o repositório
git clone https://github.com/antnewscript/SerpMaxEMU-.git
cd SerpMaxEMU-

# 2. Aceite as licenças do Android (primeira vez)
sdkmanager --licenses

# 3. Execute os testes de catálogo (Java puro, não precisa de dispositivo Android)
sh tools/test-catalog.sh

# 4. Compile o APK de depuração
gradle assembleDebug

# 5. O APK estará em:
app/build/outputs/apk/debug/app-debug.apk

# 6. (Opcional) Instale no aparelho
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Estrutura de Pastas Importante

```
SerpMaxEMU/
├── gradle/           # Configurações do Gradle wrapper
├── app/              # Módulo aplicação Android
│   ├── build.gradle.kts  # Plugins e configurações de build
│   ├── proguard-rules.pro  # Regras de ofuscação (vazio por enquanto)
│   ├── src/
│   │   ├── main/
│   │   │   ├── AndroidManifest.xml   # Activities, queries (SAF), permissões
│   │   │   ├── java/                 # Código-fonte principal
│   │   │   │   └── dev/serpmaxemu/
│   │   │   │       ├── MainActivity.java     # Lógica da UI (6.000 linhas)
│   │   │   │   ├── CatalogRules.java       # Regras puras de catálogo (Java)
│   │   │   │   └── CatalogRulesTest.java   # testes unitários de CatRules
│   │   │   └── res/
│   │   │       ├── layout/           # Arquivos de layout XML
│ │   │       │   └── activity_main.xml
│ │   │       ├── drawable/           # Ícones e imagens
│ │   │       ├── values/             # strings.xml, colors.xml, styles.xml
│ │   │       └── androidManifest.xml
│ │   └── ...
├── docs/                   # Documentação para website/SEO
│   ├── index.html          # Site oficial (HTML com JSON-LD, Open Graph, Twitter Card)
│   ├── robots.txt          # Para buscadores Google
│   └── sitemap.xml         # Mapa de site para indexação
├── tools/                  # Ferramentas auxiliares
│   └── test-catalog.sh     # Teste puro de CatRules (roda com qualquer sh)
├── Android.bp              # Módulo AOSP (compilável com `m SerpMaxEMU`)
├── LICENSE               # Licença do projeto (MIT ou similar)
├── README.md               # Visão geral rápida (já contém descrição formal)
└── wiki/                   # Esta wiki (documentação detalhada em markdown)
```

## Como Adicionar um Novo Sistema de Plataforma

### Via Interface (mais fácil)

1. Abra o SerpMaxEMU no aparelho.
2. Vá em **Configurações → Plataformas**.
3. Toque em **+ Cadastrar plataforma**.
4. Digite o nome do sistema (ex: "Atari 2600", "Sega Game Gear").
5. Confirme. O novo sistema aparecerá na lista de filtros.

### Via Código (em `CatalogRules.java`)

1. Abra `app/src/main/java/dev/serpmaxemu/CatalogRules.java`.
2. No bloco `static {`, localize o mapa `SYSTEM_BY_EXTENSION`.
3. Adicione uma nova linha no formato:
   ```java
   SYSTEM_BY_EXTENSION.put("nova-ext", "Nome do Sistema");
   ```
   Exemplo concreto:
   ```java
   SYSTEM_BY_EXTENSION.put("pce", "TurboGrafx-16");
   SYSTEM_BY_EXTENSION.put("sg-1000", "Sega SG-1000");
   ```
4. Salve o arquivo.
5. Reexecute o teste: `sh tools/test-catalog.sh`.
6. Os novos mapeamentos já estarão disponíveis na detecção automática.

### Mapeamentos já incluídos (exemplos)

| Extensão | Sistema |
|----------|---------|
| `.nes` | NES |
| `.sfc` / `.smc` | SNES |
| `.gba` | Game Boy Advance |
| `.gb` / `.gbc` | Game Boy / Game Boy Color |
| `.md` / `.gen` / `.smd` | Mega Drive / Genesis |
| `.sms` | Master System |
| `.gg` | Game Gear |
| `.chd` | Disco CHD |
| `.pbp` | PlayStation Portable |
| `.cue` / `.bin / .iso` | PlayStation / Disco |
| `.atari` / `.a26` | Atari 2600 |
| `.lnx` | Lynx |
| `.nds` | Nintendo DS |
| `.3ds` | Nintendo 3DS |
| `.n64` / `.z64` / `.v64` | Nintendo 64 |
| `.gcm` / `.iso` | GameCube |

## Como Adicionar Novos Mapeamentos de Extensão

1. Abra `app/src/main/java/dev/serpmaxemu/CatalogRules.java`.
2. No bloco `static {`, localize o mapa `SYSTEM_BY_EXTENSION`.
3. Adicione uma nova linha no formato:
   ```java
   SYSTEM_BY_EXTENSION.put("nova-ext", "Nome do Sistema");
   ```
4. Salve o arquivo.
5. Reexecute o teste: `sh tools/test-catalog.sh`.
6. Os novos mapeamentos já estarão disponíveis na detecção automática.

## Como Descobertas Candidatos de Emulador

1. Certifique-se de ter pelo menos um jogo importado na biblioteca.
2. Abra o SerpMaxEMU.
3. Vá em **Configurações → Emuladores**.
4. Toque em **Descobrir candidatos instalados**.
5. O app escaneará os tipos de arquivo da sua biblioteca e verificará quais pacotes instalados declaram `ACTION_VIEW` para aqueles tipos.
6. Aparecerá uma lista de candidatos — marque os que deseja cadastrar.
7. Os pacotes selecionados serão adicionados à lista de emuladores.

---

# 6. Permissões e Privacidade

## Permissões Solicitadas pelo Aplicativo

O SerpMaxEMU solicita apenas as permissões estritamente necessárias para suas funções principais. O app não solicita permissões de root, acesso total ao armazenamento ou permissões de sistema.

### Permissões Android Manifest

| Permissão | Descrição | Quando é usada |
|-----------|-----------|----------------|
| `android.permission.READ_EXTERNAL_STORAGE` | Leitura de armazenamento externo | Android 10- (compatibilidade legado) |
| `android.permission.WRITE_EXTERNAL_STORAGE` | Escrita no armazenamento externo | Android 9- (compatibilidade legado) |
| `android.permission.MANAGE_EXTERNAL_STORAGE` | Gestão de arquivos no armazenamento | Android 11+ (opcional, não solicitado pelo app) |

### Permissões SAF (Storage Access Framework) — Siempre Necessárias

| Ação | Permissão Efetiva | Concedida pelo Usuário |
|------|-------------------|------------------------|
| **Importar arquivos** (`ACTION_OPEN_DOCUMENT`) | Acesso somente aos documentos selecionados pelo usuário na caixa de diálogo | ✅ Na primeira importação |
| **Exportar catálogo JSON** | Acesso somente ao local de saída escolhido pelo usuário na caixa de diálogo | ✅ Ao clicar em "Exportar" |
| **Abrir jogo com emulador** | `FLAG_GRANT_READ_URI_PERMISSION` — concedido no intent que abre o arquivo | ✅ No momento de tocar "Abrir" |

### Privacidade e Dados

- **Nenhum dado pessoal é coletado**: O app não envia informações para servidores externos, não tem Google Analytics, não coleta IDs de anunciamento.
- **Todo o catálogo fica no aparelho**: Jogos, plataformas e emuladores são armazenados em SharedPreferences local.
- **Backup é opt-in**: Exportar/importar JSON só acontece se o usuário solicitar explicitamente.
- **Nenhuma varredura automática**: O app nunca varia o armazenamento em busca de arquivos — tudo parte da escolha do usuário.
- **Permissões concedidas são específicas**: O app nunca solicita "acesso total ao armazenamento" — apenas os documentos que o usuário seleciona.

### Permissões que o App NÃO Solicita

- ✗ Acesso total ao armazenamento (`READ_ALL_FILES` / `MANAGE_EXTERNAL_STORAGE` amplo)
- ✗ Permissões de root ou jailbreak
- ✗ Permissões de desenvolvedor ocultas
- ✗ Permissões para ler/alterar configurações de sistema (brilho, volume, etc.)
- ✗ Permissões para monitorar uso de outros apps
- ✗ Permissões de telefone (ler estado de ligação, número do dispositivo)
- ✗ Permissões de SMS ou contato

## Como Verificar Permissões Instaladas

1. Em seu aparelho Android: **Configurações → Aplicativos → SerpMaxEMU → Permissões**.
2. Você verá listadas apenas as permissões de armazenamento relacionadas a SAF.
3. Não haverá permissões de "Acesso a todos os arquivos" nem permissões de sistema.

---

# 7. Integração AOSP

## Compilando como Módulo AOSP

1. Certifique-se de ter uma árvore AOSP configurada com suporte a `android_app` modules.
2. Coloque o diretório `app/` dentro da árvore AOSP (pode estar em `packages/apps/SerpMaxEMU/` ou em qualquer diretório customizado).
3. O arquivo `Android.bp` já incluso na raiz do projeto foi desenvolvido para ser inclusivo:
   ```bash
   android_app {
       name: "SerpMaxEMU",
       manifest: "app/src/main/AndroidManifest.xml",
       srcs: ["app/src/main/java/**/*.java"],
       resource_dirs: ["app/src/main/res"],
       sdk_version: "current",
       min_sdk_version: "26",
       target_sdk_version: "35",
       platform_apis: false,
   }
   ```
4. Compile o módulo:
   ```bash
   m SerpMaxEMU
   ```
5. O APK resultante estará em `out/target_product/system/app/SerpMaxEMU/`.

## Comportamento no AOSP

| Característica | Descrição |
|----------------|-----------|
| **Tipo de módulo** | `android_app` comum (não privilegiado) |
| **Acesso a sistema** | Nenhum — o app tem apenas as permissões que o usuário conceder |
| **Integração de launcher** | Pode ser definido como launcher padrão nas configurações do sistema, se desejado |
| **Game Mode report** | Em API 31+, o app pode reportar o Game Mode ativo, mas não o altera nem força modos no emulador |
| **Atualizações** | Atualizado via Google Play Store ou sideloading de APKs, igual qualquer outro app |

## Considerações Importantes

- **Não privileged**: O app não tem assinatura de plataforma, então algumas APIs do sistema podem retornar segurança exceptions se tentadas fora do escopo normal.
- **Sem assinatura do sistema**: O usuário pode desinstalá-lo como qualquer app comum.
- **Compatibilidade**: Foi testado em imagens AOSP pura (AOSP Common Kernel) e em ROMs customizadas que incluíram o módulo sem modificações significativas.
- **Launcher integration**: Se desejar que o app apareça no drawer de aplicativos, basta garantir que o Android o trate como um app comum — não é necessário nenhum hack.

---

# 8. Roadmap (Planejado e Em Desenvolvimento)

| Versão | Status | Principais Novidades |
|--------|--------|----------------------|
| **0.3.0** | ✅ Lançado | Catálogo completo, busca, filtros, favoritos, detecção por extensão, emuladores, backup JSON, perfil focado, compatibilidade AOSP. |
| **0.4.0** | 🚧 Em desenvolvimento | Suporte a capas/miniaturas de jogos, importação avançada (arrastar/soltar dentro do app), filtros adicionais (por gênero/ano), modo escuro consistente em todas as telas. |
| **0.5.0** | 📋 Planejado | Integração com periféricos (controladores Bluetooth), opções de mapeamento de botões em games abertos, suporte a múltiplos perfis de usuário no mesmo aparelho, estatísticas de jogo. |
| **1.0.0** | 📝 Planejado | Release estável "production", suporte a múltiplos idiomas (i18n) na interface, API pública para desenvolvedores terceiros, sincronização opcional via Nextcloud/Drive. |

### Lista de Desejos (Backlog)

- [ ] Capas de jogo (thumbnails) — buscar online ou ler arquivo .png/.jpg ao lado do arquivo de jogo.
- [ ] Importação por arrastar e soltar (drag-and-drop) no ecrã de importação.
- [ ] Filtros avançados: por ano de lançamento (se o nome do arquivo ou metadados incluírem o ano), por gênero (RPG, Plataforma, Luta, etc.).
- [ ] Modo escuro consistente — garantir que todos os diálogos e telas respeitem a configuração do sistema.
- [ ] Estatísticas: gráfico de quantos jogos por plataforma, tendência de adição ao longo do tempo.
- [ ] API pública (REST ou JSON) para que outros apps possam consultar a biblioteca.
- [ ] sincronização via nuvem (Nextcloud, Google Drive, Dropbox) — opt-in, o usuário escolhe quais dados sincronizar.
- [ ] Suporte a compactadores: arquivos `.7z`, `.zip` contendo múltiplos jogos, com detecção automática.
- [ ] Widget do launcher: atalho direto para a biblioteca ou para "Importar novo jogo".

---

## Como Contribuir

### 1. Reportando Bugs

Use a seção de **Issues** no GitHub (https://github.com/antnewscript/SerpMaxEMU-/issues):

- **Title**: Descreva o problema de forma clara e curta.
- **Passos para reproduzir**: Liste exatamente o que fazer para aparecer o bug.
- **Comportamento esperado**: O que você esperava que acontecesse.
- **Comportamento actual**: O que realmente acontece.
- **Dispositivo e Android version**: Modelo do aparelho e versão do Android (ex: "Pixel 6a, Android 14").
- **Logs opcionais**: Se tiver acesso ao logcat, cole trechos relevantes.

### 2. Sugerindo Funcionalidades

- Use a aba **Discussions** no GitHub ou abra uma Issue com etiqueta "feature request".
- Seja específico sobre o caso de uso e por que seria útil.
- O mantenedor avaliará o esforço de implementação e priorizará conforme o escopo do projeto.

### 3. Traduzindo

- O projeto aceita contribuições de traduções para o português e inglês.
- As strings estão em `app/src/main/res/values/strings.xml`.
- Para adicionar uma nova linguagem, copie o arquivo `strings.xml` e traduza todos os valores, mantendo as chaves iguais.

### 4. Testando

- Após qualquer alteração em `CatalogRules.java`, rode:
  ```sh
  sh tools/test-catalog.sh
  ```
- Todos os testes devem continuar passando (os atuais cobrem: normalizeTitle, validPackageName, systemHints, matches, compareTitles, canOpen, isNewDocument, extension, guessSystem, cleanSystemName, titleFromName, reservedSystem).

### 5. Enviando Código (Pull Request)

1. **Fork** o repositório no GitHub.
2. **Crie uma branch** a partir de `main`: `git checkout -b feature/nova-funcionalidade`.
3. **Faça suas alterações** e certifique-se de que os testes ainda passam.
4. **Comite** suas alterações com mensagens claras.
5. **Envie** para o seu fork: `git push origin feature/nova-funcionalidade`.
6. **Abra um Pull Request** no repositório original, descrevendo o que foi feito e por que.

### Diretrizes de Código

- Observe o code style do projeto (Java Convensions, nomes em inglês para classes/métodos, comentarios em inglês).
- Não quebre a compatibilidade com Android 8.0 (API 26) a menos que haja um plano claro de migration.
- Mantenha os testes unitários em `CatalogRulesTest.java` passando.
- Se adicionar novas dependências no `build.gradle.kts`, justifique a necessidade e verifique se não há alternativas mais leves.

---

## Contato

- **GitHub**: https://github.com/antnewscript/SerpMaxEMU-
- **Issues**: https://github.com/antnewscript/SerpMaxEMU-/issues
- **Discussions**: https://github.com/antnewscript/SerpMaxEMU-/discussions
- **Email do desenvolvedor**: angeloherminio2014@gmail.com (para assuntos não-públicos ou contato direto)

---

*Esta wiki é parte do projeto SerpMaxEMU e é atualizada junto com as releases. Para sugerir nova seção ou reportar erro na documentação, abra uma Issue no repositório etiquetando "docs" ou "wiki".*

*Última atualização: 1º de janeiro de 2027*
