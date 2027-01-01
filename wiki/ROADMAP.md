# SerpMaxEMU Wiki - Roadmap

## Visão Geral

Este documento descreve o plano de desenvolvimento do SerpMaxEMU, dividido em versões incrementais. Cada versão foca em melhorias concretas sem perder a essência do projeto: um catálogo pessoal de jogos que respeita a privacidade do usuário, não inclui conteúdo bloqueado e funciona sem root.

## Versões Passadas e Atuais

| Versão | Data | Status | Principais Conquistas |
|--------|------|--------|----------------------|
| **0.1.0** | — | Lançada (base) | Funcionalidade core: importação via SAF, catálogo básico, tela de biblioteca. |
| **0.2.0** | — | Lançada | Busca, filtros, favoritos, detecção de plataforma por extensão, catálogo de emuladores, backup/restauração JSON, perfil focado. |
| **0.3.0** | Jan/2027 | **Atual** | Site oficial com JSON-LD e metadados, wiki completa, compatibilidade AOSP consolidada, melhorias de texto e UI, **controle na tela com setinhas** (esquema por console, turbo, vibração) e botão de configuração em todas as telas. |
| **0.4.0** | Em desenvolvimento | Capas/miniaturas de jogos, importação avançada, filtros adicionais, modo escuro consistente. |
| **0.5.0** | Planejado | Integração com periféricos (Bluetooth controladores), mapeamento de botões, múltiplos perfis de usuário. |
| **1.0.0** | Planejado | Release "production", suporte a múltiplos idiomas (i18n), API pública para desenvolvedores terceiros, sincronização opcional via Nextcloud/Drive. |

## Roadmap Detalhado

### Versão 0.4.0 (Próxima Release)

**Objetivos Principais:**

1. **Capas de Jogo (Thumbnails)**
   - Buscar imagens online baseadas no nome do jogo (fallback para capture de tela do emulador).
   - Permitir que o usuário escolha uma imagem da galeria ou faça upload de um arquivo `.png`/`.jpg` ao lado do arquivo de jogo.
   - Exibir a capa na biblioteca e na tela de detalhes do jogo.

2. **Importação Avançada**
   - Suporte a arrastar e soltar (drag-and-drop) de arquivos dentro do ecrã de importação (em tablets).
   - Seleção múltipla avançada: marcar "Selecionar todos da pasta" ao navegar por uma pasta de jogos.
   - Preview de miniaturas dos arquivos antes de selecionar.

3. **Filtros Adicionais**
   - Filtro por ano (se o nome do arquivo ou metadados incluírem o ano, ex: "Super Mario World (1990)").
   - Filtro por gênero (RPG, Plataforma, Luta, Puzzle, etc.) — o usuário pode marcar jogos com etiquetas.
   - Ordem personalizada: arrastar e soltar para reorganizar a ordem dos jogos na biblioteca.

4. **Modo Escuro Consistente**
   - Garantir que todas as telas (biblioteca, configurações, perfil, diálogos) respeitem a configuração do sistema (system dark mode / tema claro).
   - Corrigir casos de elementos com fundo duro-codado que não respeitam o tema.

**Critério de Conclusão:** Todas as funcionalidades acima estáveis, testes unitários passando e APK compilando sem erros.

---

### Versão 0.5.0 (Planejado)

**Objetivos Principais:**

1. **Integração com Periféricos**
   - Suporte a controladores Bluetooth compatíveis com Android (ex: controllers com suporte a HID over GATT).
   - Mostrar status do controle na tela de jogo (conectado/desconectado).
   - Mapeamento básico de botões (A/B/X/Y, direcionais, start/ select).

2. **Mapeamento de Botões em Games Abertos**
   - Permitir ao usuário configurar um mapeamento personalizado para cada jogo.
   - Salvar o mapeamento associado ao URI do jogo.
   - Utilizar a biblioteca `android.gameinput` (se disponível) ou `InputEvent` padrão.

3. **Múltiplos Perfis de Usuário**
   - Suporte a vários perfis de usuário no mesmo aparelho.
   - Cada perfil tem sua própria biblioteca, plataformas e emuladores cadastrados.
   - Mudança de perfil sem perder dados (backup por perfil).

**Critério de Conclusão:** Pelo menos 2 das 3 funcionalidades acima estáveis e testadas.

---

### Versão 1.0.0 (Release "Production")

**Objetivos Principais:**

1. **Release Estável**
   - Consolidar todas as funcionalidades das versões 0.3.x, 0.4.0 e 0.5.0.
   - Garantir que não haja crashes críticos em dispositivos Android 8.0 até 14.
   - Documentação final completa (todos os arquivos da wiki publicados).

2. **Suporte a Múltiplos Idiomas (i18n)**
   - Extrair todas as strings do `strings.xml` para processamento de tradução.
   - Fornecer arquivos de linguagem em English (base) e Português (BR).
   - Permitir que usuários contribuam com novas traduções via GitHub.

3. **API Pública**
   - Expor uma API REST simples (ou arquivo JSON estático) que terceiros podem consultar para obter:
     - Lista de jogos catalogados.
     - Plataformas e emuladores configurados.
   - Documentação da API incluso na wiki.
   - Rate limiting e uso justo aplicados.

4. **Sincronização Opicional (Opt-in)**
   - Integrar com Nextcloud, Google Drive ou Dropbox para sincronizar o catálogo JSON entre aparelhos.
   - O usuário marca quais dados sincronizar (jogos, plataformas, emuladores).
   - Encriptação de ponta-a-ponta dos dados sincronizados.

**Critério de Conclusão:** Versão considerada "pronta para produção" — o app pode ser recomendado para uso geral sem medo de perdas de dados ou crashes significativos.

---

### Lista de Desejos (Backlog) — Itens para Versões Posteriores

- [ ] **Capas de jogo online** — buscar imagens de capas (box art) de bancos de dados como TheGamesDB, MobyGames via API (com consentimento do usuário).
- [ ] **Importação de arquivos .7z/.zip** — detectar e listar múltiplos jogos dentro de arquivos compactados, adicionando-os ao catálogo automaticamente.
- [ ] **Widget do launcher** — atalho direto para a biblioteca ou para "Importar novo jogo" na tela inicial.
- [ ] **Modo Kid/Kiosk** — bloqueio de saída do app, útil para quiosques ou crianças.
- [ ] **Estatísticas visuais** — gráficos de quantos jogos por plataforma, tendência de adição ao longo do tempo (eixos de tempo).
- [ ] **API Pública avançada** — filtros complexos, busca booleana, exportação de relatórios.
- [ ] **Integração com serviços de nuvem** — sincronização criptografada via OAuth2 com contas do Google/Nextcloud.

---

## Como Contribuir com o Roadmap

### 1. Votar em Funcionalidades

- Use as **Issues** no GitHub com a etiqueta `roadmap` para votar ou sugerir novas funcionalidades.
- Cada issue pode ter um comentário com o nível de interesse: `+1`, `+2`, `must-have`.

### 2. Contribuir com Código

- Siga as diretrizes de desenvolvimento no wiki `DEVELOPMENT.md`.
- Focus em funcionalidades de alta prioridade na tabela acima.
- Após conclusão, a funcionalidade é movida da coluna "Planejado" para "Concluído" no roadmap.

### 3. Feedback de Usabilidade

- Testar as novas funcionalidades em dispositivos reais (diferentes tamanhos de tela, versões do Android).
- Reportar bugs ou sugestões de UX nas Issues.
- Ajudar a definir os critérios de conclusão (Definition of Done) para cada versão.

---

## Calendário Aproximado (Baseado em Ritmo de Desenvolvimento Atual)

| Período | Marco |
|---------|-------|
| Jan/2027 | 0.3.0 lançada — site, wiki, metadados SEO, controle na tela. |
| Fev/Mar/2027 | 0.4.0 em desenvolvimento — capas, filtros avançados, modo escuro. |
| Abr/Jun/2027 | 0.5.0 em desenvolvimento — Bluetooth, perfis, mapeamento de botões. |
| Jul/2027 | Avaliação e planejamento da 1.0.0. |
| Late/2027 | Lançamento da 1.0.0 — release "production". |

---

## Como Acompanhar o Progresso

- **Issues no GitHub**: A fonte de verdade — filtre por labels `roadmap`, `in-progress`, `done`.
- **Wiki**: Esta página é atualizada sempre que um marco é concluído.
- **Changelog**: Cada release no GitHub contém um resumo do que mudou na versão.
- **Discussions**: Para conversas mais longas sobre o rumo do projeto.

---

*Este roadmap é orientado a metas e pode ser ajustado conforme o feedback da comunidade e a disponibilidade do desenvolvedor. O foco permanente continua sendo: **sem root, sem varredura, sem conteúdo bloqueado, transparência total**.*

---

*Última atualização: 1º de janeiro de 2027*

*Para sugerir novas funcionalidades ou reportar atrasos, abra uma Issue no repositório etiquetando "roadmap".*