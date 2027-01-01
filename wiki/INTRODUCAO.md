# SerpMaxEMU Wiki

## About This Project

**SerpMaxEMU** is a retro game launcher and personal library for Android 8.0 (API 26+) that organizes only the files you choose. It does not include emulators, ROMs, BIOS, games, or any form of AI-assisted content. The app's core philosophy is: *your files, your choice — nothing is downloaded or included automatically.*

### Core Principles

- **No bundled content**: The app never downloads or includes ROMs, BIOS, games, emulators, or media.
- **User-owned files**: All games in the catalog are files you have already selected via the Android Storage Access Framework (SAF).
- **Transparency**: The app honestly reports when a game cannot be opened (no emulador cadastrado or handler ACTION_VIEW não resolves).
- **No root/storage scan**: The app does not require root access, does not scan your entire storage, and does not alter CPU/GPU settings or processes of other apps.
- **AOSP compatible**: Can be compiled as a regular app module (`Android.bp`) in an AOSP tree, without system privileges or special signatures.

---

# Índice da Wiki

1. [Introdução](wiki/INTRODUCAO.md)
2. [Primeiros Passos](wiki/GETTING_STARTED.md)
3. [Recursos Principais](wiki/FEATURES.md)
4. [Perguntas Frequentes](wiki/FAQ.md)
5. [Compilação e Contribuição](wiki/DEVELOPMENT.md)
6. [Permissões e Privacidade](wiki/PERMISSIONS.md)
7. [Integração AOSP](wiki/AOSP.md)
8. [Atualizações e Roadmap](wiki/ROADMAP.md)

---

# 1. Introdução

## What is SerpMaxEMU?

SerpMaxEMU é um **launcher e catálogo de jogos retrô para Android**. Ao contrário de emuladores tradicionais, ele não vem com nenhum jogo pré-instalado e não executa o próprio emulador. Em vez disso, ele:

- Organiza seus arquivos de jogo existentes
- Permite buscar, filtrar e marcar favoritos
- Detecta sugerências de plataforma pelo nome do arquivo ou extensão
- Catálogo de emuladores instalados no seu aparelho
- Abre jogos apenas quando um emulador compatível for detectado via `ACTION_VIEW`
- Faz backup do seu catálogo em JSON para restore em outro aparelho

### Filosofia de Design

| Princípio | Descrição |
|-----------|-----------|
| **Honestidade** | O app nunca finge que pode abrir um jogo que não tem handler compatível |
| **Sem root** | Não requer permissões de root nem altera configurações de sistema |
| **Sem varredura** | Acesso apenas aos documentos que você escolheu via SAF |
| **Leve** | O APK de depuração costuma ter menos de 50 KB |
| **AOSP friendly** | Pode ser integrado em ROMs AOSP como módulo comum |

### Licença

Este projeto é de código aberto. Consulte o arquivo `LICENSE` no repositório para detalhes.

---

# 2. Primeiros Passos

## Requisitos Mínimos

| Item | Requisito |
|------|-----------|
| **Android** | 8.0 (API 26) ou superior |
| **SDK** | Compilação com SDK 35 |
| **Java** | Java 17 e Gradle 8.9+ para compilar do source |
| **Armazenamento** | Permissão de acesso a documentos (SAF) — concedida na primeira importação |

## Instalando a Versão de Teste

```sh
# Compilar debug APK
sh tools/test-catalog.sh
gradle assembleDebug

# O APK ficará em:
app/build/outputs/apk/debug/app-debug.apk
```

## Primeiro Uso

1. **Instale o APK** no seu aparelho Android 8+.
2. **Abra o SerpMaxEMU** — a tela inicial pede para importar arquivos.
3. **Toque em "+ Importar jogos"** — isso abrirá o seletor de documentos do Android.
4. **Selecione um ou mais arquivos** (`.gba`, `.nes`, `.sfc`, `.chd`, `.pbp`, etc.).
5. **Os arquivos serão catalogados** com título, plataforma sugerida (pela extensão), tipo MIME e origem.
6. **Use a biblioteca**: visualize jogos, filtre por plataforma, marque favoritos, abra com emuladores cadastrados.

### Importando Múltiplos Arquivos

- O seletor permite escolher vários arquivos de uma vez (`ALLOW_MULTIPLE`).
- Arquivos já cadastrados são ignorados (não duplicam).
- Permissão de persistência é solicitada apenas se o provedor de arquivos permitir.

---

# 3. Recursos Principais

## Biblioteca

- **Busca**:Digite o nome do jogo para filtrar a lista.
- **Favoritos**: Marque/desmarque o coração em qualquer jogo para adicionar/remover da vista "Favoritos".
- **Filtros por plataforma**: Selecione uma plataforma na lista lateral para ver apenas jogos dessa categoria.
- **Ordenação**: A–Z, Mais recentes, ou Plataforma — alterne pelo botão "Ordem".
- **Limpar filtros**: Retorne à visão total da biblioteca a qualquer momento.

## Plataformas

- **Cadastrar manualmente**: Em Configurações → Plataformas, digite o nome de um sistema (ex: "Game Boy", "NES", "Sega Genesis").
- **Detectar por extensão**: Em Configurações → Plataformas, toque em "Detectar plataformas por extensão". O app sugerirá plataformas baseadas nas extensões dos arquivos que você tem (ex: `.gba` → Game Boy Advance).
- **Remover**: Selecione uma plataforma e confirme a remoção — os jogos dela voltam para "Sem plataforma".
- **Sistemas reservados**: "Todos" e "Sem plataforma" não podem ser removidos ou substituídos.

## Emuladores

- **Cadastrar pacote**: Em Configurações → Emuladores, digite o nome do pacote Android (ex: `com.rpcs3.rpcs3`).
- **Descobrir candidatos**: O app varre sua biblioteca de jogos e procura por pacotes instalados que declaram `ACTION_VIEW` para os tipos de arquivo que você tem.
- **Contar jogos vinculados**: Cada emulador mostra quantos jogos da sua biblioteca ele está configurado para abrir.
- **Remover**: Desvincula o pacote — jogos vinculados voltam para "Nenhum (apenas catalogado)".

## Abertura de Jogos

Quando você toca em "Abrir" em um jogo:

1. O app verifica se há um emulador cadastrado para esse jogo.
2. Se houver, ele verifica se o pacote do emulador resolve `ACTION_VIEW` para o tipo MIME do arquivo.
3. **Se sim**: O Android abre o arquivo com o emulador escolhido.
4. **Se não**: O jogo permanece "catalogado" e você recebe a mensagem: *"Apenas catalogado: cadastre um emulador e confirme compatibilidade Android."*
5. **Nenhum emulador cadastrado**: O jogo é apenas catalogado — você pode cadastrar um depois e tentar novamente.

## Backup e Restauração

- **Exportar**: Em Configurações → Exportar catálogo — escolhe um local no armazenamento para salvar `serpmaxemu-catalogo.json`.
- **Importar**: Em Configurações → Importar catálogo — seleciona o arquivo JSON gerado anteriormente.
- **O que é incluído**: Jogos, plataformas e emuladores catalogados.
- **O que NÃO é incluído**: Arquivos de jogo (ROMs), permissões SAF persistentes (em outro aparelho, os arquivos precisam ser escolhidos novamente).
- **Formato JSON**: Estrutura transparente, pode ser editado manualmente se necessário.

---

# 4. Perguntas Frequentes

## Posso usar o SerpMaxEMU sem emulador instalado?

Sim. Jogos sem emulador cadastrado são apenas catalogados. O app não abre o jogo e não simula uma inicialização. Quando você cadastrar um emulador depois, poderá tentar abrir novamente.

## O app consome bateria ou dados móveis em segundo plano?

Não. O app não tem serviços rodando em segundo plano, não faz varredura de armazenamento e não transfere dados para servidores externos. Todo o processamento acontece quando você abre o app ou realiza uma ação explicitamente.

## Por que alguns jogos mostram "Apenas catalogado · sem integração confirmada"?

Isso significa que o app não conseguiu encontrar um emulador cadastrado para esse jogo, ou o emulador instalado não resolve `ACTION_VIEW` para o tipo MIME desse arquivo específico. O jogo continua seguro no catálogo — você pode cadastrar um emulador e tentar novamente.

## O SerpMaxEMU roda em qualquer Android 8+?

Teoricamente, sim. O app foi desenvolvido e testado em Android 8.0 (API 26) até Android 14 (API 35). Algumas funcionalidades avançadas (Game Mode, immersive mode) exigem API 31+.

## Posso mover os arquivos de jogo após catalogá-los?

Não recomendo. O catálogo guarda a origem do arquivo (URI). Se você mover o arquivo para outra pasta, o catálogo pode perder o acesso dependendo do provedor de arquivos. O ideal é manter os arquivos no local original ou exportar/importar o catálogo se precisar reorganizar.

## O que fazer se o app travar?

1. Tente exportar seu catálogo (Configurações → Exportar catálogo) antes de qualquer coisa.
2. Desinstale e reinstale o app — seus arquivos ficarão intactos (são externos).
3. Ao reinstalar, use "Importar catálogo" para restaurar os registros, e depois "Selecionar arquivos" para reconectar os documentos.

---

# 5. Compilação e Contribuição

## Compilando a partir do Source

```sh
# Requisitos do host
- Android SDK (compileSdk 35)
- Java 17
- Gradle 8.9+

# Comandos
sh tools/test-catalog.sh   # roda os testes de catálogo (Java puro)
gradle assembleDebug       # compila o APK de depuração
```

## Estrutura de Pastas Importantes

```
SerpMaxEMU/
├── app/                    # Módulo Android application
│   ├── src/main/java/     # Código-fonte Java
│   ├── src/main/res/      # Recursos (layout, strings, cores)
│   ├── AndroidManifest.xml # Declaração de activities e queries
│   ├── build.gradle.kts   # Configuração de build
│   └── ...
├── docs/                   # Documentação para website/SEO
│   ├── index.html          # Site oficial (HTML com JSON-LD)
│   ├── robots.txt          # Para buscadores
│   └── sitemap.xml         # Mapa de site
├── tools/                  # Ferramentas auxiliares
│   └── test-catalog.sh     # Teste puro de CatRules (sem Android)
├── Android.bp              # Módulo AOSP (se compilado em ROM)
└── README.md               # Visão geral rápida
```

## Adicionando Novos Sistemas de Plataforma

1. Em Configurações → Plataformas, digite o nome do sistema.
2. O nome deve ter mais de 1 caractere e não pode ser "Todos" ou "Sem plataforma".
3. Sistemas cadastrados são salvos no armazenamento local do app (SharedPreferences em JSON).
4. Para adicionar sistematicamente via código: edite `CatalogRules.java` e adicione a extensão ao mapa `SYSTEM_BY_EXTENSION`.

## Adicionando Novos Mapeamentos de Extensão

O arquivo `CatalogRules.java` contém um mapa estático `SYSTEM_BY_EXTENSION` que associa extensões de arquife a nomes de sistemas. Para adicionar:

1. Abra `app/src/main/java/dev/serpmaxemu/CatalogRules.java`.
2. No bloco `static {`, adicione: `SYSTEM_BY_EXTENSION.put("nova-ext", "Nome do Sistema");`
3. Recompile e teste com `sh tools/test-catalog.sh`.

---

# 6. Permissões e Privacidade

## Permissões Solicitadas pelo App

| Permissão | Quando é usada | Necessária? |
|-----------|----------------|-------------|
| `android.permission.READ_EXTERNAL_STORAGE` | Android 10- (para compatibilidade legado) | Opcional via SAF |
| `android.permission.WRITE_EXTERNAL_STORAGE` | Android 9- (para compatibilidade legado) | Opcional via SAF |
| `android.permission.MANAGE_EXTERNAL_STORAGE` | Android 11+ (para gestão de arquivos) | Não solicitado |

### Permissões SAF (Storage Access Framework) — Always Required

| Ação | Permissão Efetiva |
|------|-------------------|
| Importar arquivos (`ACTION_OPEN_DOCUMENT`) | Acesso somente aos documentos selecionados pelo usuário |
| Exportar catálogo JSON | Acesso somente ao local de saída escolhido pelo usuário |
| Abrir jogo com emulador | `FLAG_GRANT_READ_URI_PERMISSION` concedido no momento da abertura |

### Privacidade

- **Nenhum dado é enviado para servidores**: Todo o catálogo fica no seu aparelho.
- **Nenhuma varredura automática**: O app não varia o armazenamento em busca de jogos.
- **Nenhum rastreamento**: Não há IDs de anunciamento, Google Analytics ou coleta de dados de uso.
- **Backup é local**: O export/import de JSON acontece apenas entre aparelhos que você escolhe.

### Permissões que o App NÃO Solicita

- ✗ Acesso total ao armazenamento (`READ_ALL_FILES` ou `MANAGE_EXTERNAL_STORAGE` em modo amplo)
- ✗ Permissões de root
- ✗ Permissões de desenvolvedor
- ✗ Permissões de leitura de sistema
- ✗ Permissões de alteração de configurações de CPU/GPU

---

# 7. Integração AOSP

## Compilando como Módulo AOSP

1. Coloque o diretório `app/` em uma árvore AOSP que suporte módulos `android_app`.
2. Adicione a referência no `Android.bp` já incluso no repositório:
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
3. Compile com: `m SerpMaxEMU`
4. O APK resultante pode ser instalado como qualquer app comum (não privileged).

## Características no AOSP

- **Não privilegiado**: Não tem acesso a APIs restritas do sistema.
- **Não assinado com a chave da plataforma**: Alguns comportamentos de sistema podem ser limitados.
- **Sem permissões extras**: O app solicita apenas o que o usuário conceder (via SAF).
- **Game Mode**: Em API 31+, o app pode reportar o Game Mode ativo, mas não o altera.

## Considerações

- O app não foi projetado para ser um sistema privilegiado.
- Funciona como qualquer app de catálogo/launcher da Play Store.
- Em uma ROM AOSP, o ícone e o launcher podem ser configurados para aparecer no menu de aplicativos.

---

# 8. Roadmap (Planejado)

| Versão | Principais Novidades |
|--------|----------------------|
| **0.3.0** (atual) | Catálogo completo, busca, filtros, favoritos, detecção por extensão, emuladores, backup JSON, perfil focado, compatibilidade AOSP. |
| **0.4.0** | Suporte a capas/miniaturas de jogos, importação por arrastar-soltar (file system), filtros avançados (por ano/gênero), modo escuro consistente. |
| **0.5.0** | Integração com periféricos (controladores Bluetooth), opções de mapeamento de botões em games abertos, suporte a múltiplos perfis de usuário no mesmo aparelho. |
| **Futuro** | API pública para outros apps consultarem a biblioteca, sincronização via Nextcloud/Drive (opt-in), suporte a arquivos .7z/.zip dentro de arquivos de disco (.chd, .iso). |

---

## Como Contribuir

1. **Reportar bugs**: Use a seção de Issues no GitHub, descreva o passo a passo para reproduzir.
2. **Sugerir funcionalidades**: Discos na discussão do projeto, etiquetando como "feature request".
3. **Traduzir**: O projeto aceita contribuições de traduções para o português e inglês.
4. **Testes**: Rode `sh tools/test-catalog.sh` após quaisquer alterações em `CatalogRules.java` e certifique-se de que todos os testes continuam passando.
5. **Código**: Fork o repositório, crie uma branch, faça suas alterações e envie um Pull Request. Observe o código style e os testes existentes.

---

### Contato

- **GitHub**: https://github.com/antnewscript/SerpMaxEMU-
- **Issues**: https://github.com/antnewscript/SerpMaxEMU-/issues
- **Email do desenvolvedor**: angeloherminio2014@gmail.com (para assuntos não-públicos)

---

*Esta wiki é parte do projeto SerpMaxEMU e é atualizada junto com as releases. Para sugestões de nova seção, abra uma Issue no repositório.*
