# SerpMaxEMU Wiki - Recursos Principais

## Visão Geral da Biblioteca

A tela principal do SerpMaxEMU é a **Biblioteca**, que oferece uma visão organizada de todos os jogos cadastrados. Os recursos centrais incluem:

### Busca em Tempo Real

- Digite qualquer texto na barra de busca no topo.
- O filtro é aplicado imediatamente enquanto digita, sem necessidade de apertar "Enter".
- A busca corresponde ao nome do título, então digitar "mario" encontrará "Super Mario World", "Mario Kart", etc.
- A busca não diferencia maiúsculas/minúsculas.

### Filtros por Plataforma

- **Lista horizontal** abaixo da barra de busca mostra todas as plataformas cadastradas mais os itens padrões:
  - `Todos` — mostra todos os jogos, independentemente da plataforma.
  - `Sem plataforma` — jogos que não tiveram plataforma identificada.
  - Nomes das plataformas cadastradas (ex: "Game Boy Advance", "NES", "Sega Genesis").
- Toque em qualquer plataforma para filtrar a lista apenas para jogos daquele sistema.
- Toque novamente em "Todos" para remover o filtro.

### Favoritos

- Cada jogo tem um botão de coração (★ / ☆) à direita do título.
- Toque para marcar como favorito (o coração enche de cor).
- Toque novamente para remover dos favoritos.
- Existe um filtro fixo "**★ Favoritos**" na lista horizontal — ao selecioná-lo, apenas os jogos marcados como favoritos são mostrados.
- A contagem de favoritos aparece no resumo superior: "X jogos · Y favoritos · ..."

### Ordenação (Ordering)

Três opções disponíveis, alterne tocando no botão "Ordem" na lista horizontal:

| Modo | Descrição |
|------|-----------|
| **A–Z** | Jogos ordenados alfabeticamente pelo título (de A a Z). |
| **Recentes** | Jogos ordenados pela data de importação — os mais recentes aparecem primeiro. |
| **Plataforma** | Jogos agrupados e ordenados pela plataforma, então alfabaticamente dentro de cada plataforma. |

### Limpar Filtros

- Um botão "Limpar filtros" aparece sempre que houver algum filtro ativo (plataforma selecionada, favoritos marcado, texto na busca).
- Toque nele para retornar à visão completa da biblioteca, removendo todos os filtros aplicados de uma vez.

### Contador de Jogos

No resumo superior, sempre aparece:
```
X jogos · Y favoritos · Z plataformas · W emuladores
```

Onde:
- **X** = total de jogos cadastrados na biblioteca.
- **Y** = total de jogos marcados como favoritos.
- **Z** = total de plataformas diferentes cadastradas.
- **W** = total de pacotes de emuladores cadastrados.

## Gerenciamento de Plataformas

### Cadastrar Nova Plataforma

1. Vá em **Configurações → Plataformas**.
2. Toque em **+ Cadastrar plataforma**.
3. Digite o nome do sistema (ex: "Atari 2600", "Sega Game Gear", "TurboGrafx-16").
4. O nome deve ter mais de 1 caractere e não pode ser "Todos" ou "Sem plataforma" (estes são reservados).
5. Toque fora do campo ou em "OK" para salvar.
6. O novo sistema aparecerá imediatamente na lista de filtros da biblioteca.

### Detecção Automática por Extensão

1. Na tela de **Configurações → Plataformas**, toque no botão **"Detectar plataformas por extensão"**.
2. O app analisará todos os jogos da sua biblioteca e sugerirá plataformas baseadas nas extensões dos arquivos.
   - Exemplo: arquivos `.gba` → sugerirá "Game Boy Advance".
   - Exemplo: arquivos `.nes` → sugerirá "NES".
3. Para cada sugestão, toque em "Sim" para confirmar ou "Não" para ignorar.
4. As plataformas confirmadas serão adicionadas ao catálogo e aplicadas aos jogos correspondentes.
5. Jogos sem extensão reconhecida permanecerão com "Sem plataforma".

### Remover Plataforma

1. Na lista de plataformas (Configurações → Plataformas ou filtros da biblioteca), deslize para a esquerda no sistema desejado ou toque no botão "Remover" ao lado.
2. Confirme a remoção.
3. **Efeito colateral**: Todos os jogos que tinham aquela plataforma voltarão para "Sem plataforma".
4. **Nota**: Os sistemas "Todos" e "Sem plataforma" não podem ser removidos, apenas oculta ou substitui conteúdo.

## Gerenciamento de Emuladores

### Cadastrar Emulador Manual

1. Vá em **Configurações → Emuladores**.
2. Toque em **+ Cadastrar pacote**.
3. Digite o nome do pacote Android do emulador (ex: `com.rpcs3.rpcs3`, `com.dolphinemu.dolphinemu`, `com.visualboyadvance.etc`).
4. O app validará se o nome segue o padrão de pacote Java (`com.example.nome`).
5. Se o pacote já existir na lista, aparecerá uma mensagem: "Pacote já cadastrado".
6. Toque em "Salvar" ou "OK".
7. O novo emulador aparecerá na lista.

### Descoberta de Candidatos Instalados

1. Certifique-se de ter pelo menos um jogo importado na biblioteca.
2. Vá em **Configurações → Emuladores**.
3. Toque no botão **"Descobrir candidatos instalados"**.
4. O app varrerá os tipos de arquivo da sua biblioteca e verificará quais pacotes instalados no aparelho declaram `ACTION_VIEW` para aqueles tipos.
5. Aparecerá uma lista de candidatos com nomes amigáveis (nome do app + nome do pacote).
6. Marque os que deseja cadastrar tocando nas caixas de seleção.
7. Toque em "Cadastrar selecionados" no rodapé.
8. Os pacotes escolhidos serão adicionados à lista de emuladores.

### Contar Jogos Vinculados

Ao lado de cada emulador na lista, aparece um número entre parênteses, ex: "RPCS3 (12)".
- Esse número indica quantos jogos da sua biblioteca têm esse emulador cadastrado.
- Para ver quais jogos são, toque no emulador ou vá em **Biblioteca**, filtre por plataforma e veja quais têm esse emulador selecionado.

### Remover Emulador

1. Na lista de emuladores (Configurações → Emuladores), deslize para a esquerda no pacote desejado ou toque no botão "Remover".
2. Confirme a remoção.
3. **Efeito colateral**: Todos os jogos que tinham esse emulador vinculado voltarão para "Nenhum (apenas catalogado)".
4. O pacote removido desaparece da lista, mas os jogos permanecem no catálogo.

## Abertura de Jogos

### Como um Jogo éaberto

Quando você toca no botão "Abrir" (ou no card do jogo) em bibliotheca:

1. O app verifica se há um emulador cadastrado para esse jogo específico.
   - Se não houver, o jogo permanece "catalogado" e você recebe a mensagem: *"Apenas catalogado: cadastre um emulador e confirme compatibilidade Android."*
2. Se houver emulador cadastrado, o app verifica se o pacote do emulador resolve `ACTION_VIEW` para o tipo MIME do arquivo.
   - **Se sim**: O Android abre o intent com o arquivo e o emulador escolhido. O jogo inicia normalmente.
   - **Se não**: O jogo permanece "catalogado" e você recebe a mensagem: *"Apenas catalogado: o emulador não resolve ACTION_VIEW para o tipo deste arquivo."* (Isso pode acontecer se o emulador declarar o tipo errado ou se o arquivo for de um tipo incompatível.)

### Estados de Status do Jogo

Cada jogo na biblioteca exibe um "badge" de status abaixo do título:

| Badge | Significado |
|-------|-------------|
| **Abrir** | Há emulador cadastrado e handler ACTION_VIEW resolves. Toque para jogar. |
| **Catalogado** | Não há emulador cadastrado ou handler não resolves. O jogo fica na biblioteca, mas não abre. |
| **Catalogado · sem integração confirmada** | Há emulador cadastrado, mas o app não conseguiu verificar o handler (pode ser devido a restrições do Android ou nome de pacote incorreto). |

### Histórico de Aberturas

O app não armazena histórico de aberturas — o foco é apenas o catálogo e a organização, não o rastreamento de uso.

## Backup e Restauração do Catálogo

### Exportar Catálogo

1. Vá em **Configurações → Exportar catálogo**.
2. O seletor de documentos do Android abrirá para você escolher onde salvar o arquivo.
3. Navegue até o local desejado (ex: Downloads, Documents, ou uma pasta específica).
4. Toque em "Salvar" ou "OK".
5. O arquivo `serpmaxemu-catalogo.json` será salvo no local escolhido.
6. Um toast confirma: "Catálogo exportado."

### Importar Catálogo

1. Vá em **Configurações → Importar catálogo**.
2. O seletor de documentos abrirá para você escolher o arquivo de backup.
3. Navegue até o local onde salvou o `serpmaxemu-catalogo.json` (podendo ser do próprio aparelho ou de um aparelho diferente, após transferência via USB, email, etc.).
4. Toque no arquivo para selecioná-lo.
5. O app processará o arquivo e perguntará se deseja sobrepor os dados atuais ou mesclar.
   - **Sobrepor**: Substituirá completamente o catálogo atual pelo do arquivo importado.
   - **Mesclar**: Somente adicionará jogos, plataformas e emuladores que nãoexistirem já no catálogo atual.
6. Um toast confirma: "Importado: X jogo(s), Y plataforma(s), Z emulador(es). Os arquivos precisam ser escolhidos novamente para abrir."

### O que é Incluso/Excluído no Backup

| Incluso | Excluído |
|---------|----------|
| Lista de jogos (título, plataforma, emulador, MIME, URI, favorito, data de added) | Arquivos de jogo em si (ROMs/ISOs) — eles ficam no local original |
| Plataformas cadastradas | Permissões SAF persistentes (em outro aparelho, os arquivos precisam ser escolhidos novamente) |
| Emuladores cadastrados | Dados de associação jogo↔emulador (reconstruídos ao importar) |

### Formato do Arquivo JSON

O arquivo de backup tem esta estrutura simplificada:

```json
{
  "format": "serpmaxemu-catalog",
  "version": 2,
  "exportedAt": 1735689600000,
  "systems": ["NES", "Game Boy Advance", "Sega Genesis"],
  "emulators": ["com.rpcs3.rpcs3", "com.example.visualboy"],
  "games": [
    {
      "title": "Super Mario Bros.",
      "uri": "content://com.android.providers.media.documents/video:12345",
      "mime": "video/mpeg",
      "system": "NES",
      "emulator": "com.example.nes",
      "favorite": false,
      "added": 1735689600000
    }
  ]
}
```

As chaves `uri`, `mime` e `system` são obrigatórias em cada jogo. As chaves `favorite` e `added` têm valores padrão se ausentes.

## Controle na Tela

A aba **Controle** (e o botão "Controle" em cada jogo) abre um gamepad virtual
com botões redondos, no estilo de controle de verdade — nada de aparência de site.

### O que tem na tela

- **Direcional (setinhas)** – ▲ ▼ ◀ ▶ em grade 3×3 com botão central.
- **Botões de face** – mudam conforme o console: A/B (NES e Game Boy),
  losango A/B/X/Y (SNES e Completo), △ ○ × □ (PS1) ou grade de 6 botões (Arcade).
- **Start e Select** – no centro do controle.
- **Ombros L/R** – no topo (Snes/PS1/Completo); o PS1 mostra L1/R1 e L2/R2.
- **Botões ⚙ de configuração** – no cabeçalho de todas as telas.

### Esquema por console

Toque em um chip (NES, Game Boy, SNES, PS1, Arcade, Completo) para trocar o
layout. Ao abrir o controle a partir de um jogo, o esquema é escolhido
automaticamente pela plataforma cadastrada dele (ex.: jogo em "PlayStation"
abre com △ ○ × □). A escolha fica salva.

### Funções do controle

| Função | O que faz |
|--------|-----------|
| **Turbo** | Ao segurar A/B/X/Y, repete o botão em rajada (75 ms). |
| **Repetir** | Ao segurar as setas, repete a direção automaticamente (170 ms). |
| **Vibração** | Vibração curta a cada toque (permissão única do app). |
| **Som dos botões** | Clique sonoro ao tocar (pode ser desligado). |
| **Inverter lados** | Troca direcional e botões de lugar (para quem prefere a outra mão). |
| **Modo paisagem** | Ao abrir o controle, trava em paisagem e o layout vira em duas colunas. |
| **Histórico** | Mostra os últimos botões pressionados ("Últimos: ▲ ▲ A B"). |

### Como funciona por baixo

Cada botão envia o mesmo evento de teclado/gamepad do Android
(`KEYCODE_DPAD_UP`, `KEYCODE_BUTTON_A`, `KEYCODE_BUTTON_START`, etc.) que um
controle físico usaria. O controle roda **dentro do app** — o SerpMaxEMU não
desenha sobre outros apps nem injeta toques em emuladores, então não pede
permissão de "aparecer sobre outros apps".

Tela ligada e imersão seguem as opções de Configurações, iguais às do perfil.

---

## Perfil Focado (Focus Mode)

### Tela Imersiva

- Ao abrir o **Perfil** (botão "Perfil" na barra lateral inferior), a tela fica imersiva:
  - As barras de status e navegação ficam ocultas.
  - O conteúdo do jogo ocupa toda a tela.
- Essa configuração é aplicada automaticamente quando você entra no perfil e removida ao sair.

### Tela Ligada

- O perfil pode manter a tela ligada mesmo após o tempo de inatividade expirar.
- Útil para assistir a vídeos de gameplay ou exibir jogos em quiosque.
- Também é configurada automaticamente ao entrar no perfil e removida ao sair.

### Game Mode Report (API 31+)

- Em dispositivos com Android 13+ (API 31), o app pode reportar o Game Mode atual.
- Isso **não altera** o modo do emulador — apenas informa qual modo está ativo no sistema.
- Exemplos de modos reportados: "padrão", "desempenho", "economia de bateria", "personalizado".
- O usuário pode ver essa informação na tela do Perfil, na linha "Game Mode deste app:".

### Como Entrar/Sair do Perfil

1. Na biblioteca, toque no botão **"Perfil"** na barra lateral inferior (ícone de persona ou "PERFIL").
2. A tela mudará para o modo focado, com barras ocultas e mensagem "Não fecha outros apps, não altera CPU/GPU e não acelera o aparelho."
3. Para sair do perfil, toque no botão **"Voltar à biblioteca"** no rodapé da tela do perfil, ou pressione a seta "Back" do dispositivo.

---

# 9. Perguntas Frequentes Adicionais

## Posso usar o SerpMaxEMU em um tablet?

Sim. A interface é responsiva e se adapta tanto a smartphones quanto a tablets. No tablets, os layouts podem ser mais amplos, mostrando mais informações simultaneamente.

## O que acontece se eu mudar o nome de um jogo?

Ao renomear um jogo no catálogo, apenas o metadado é alterado — o arquivo de jogo permanece com o nome original. Se você renamed o arquivo no sistema de arquivos, o catálogo pode perder a associação e você precisará reimportar ou selecionar o arquivo novamente.

## Posso deletar jogos do sistema de arquivos pelo app?

Não. O SerpMaxEMU não tem a intenção de deletar arquivos. Ele apenas catálogo-os. Se você deseja remover um arquivo, faça-o pelo gerenciador de arquivos do sistema ou do aplicativo de arquivos.

## O app funciona sem conexão com a internet?

Sim. Todo o processamento acontece localmente no aparelho. Não há requisitos de conexão à internet para funcionalidades básicas. A única exceção é a descoberta de candidatos de emulador, que requer acesso à lista de pacotes instalados (já disponível offline no Android).

## Posso definir o SerpMaxEMU como aplicativo padrão para abrir arquivos de jogo?

Não diretamente. O app foi desenhado para ser um catálogo e delegar a abertura a emuladores já instalados. Porém, você pode usar a função "Abrir" para escolher um arquivo e o emulador fará a abertura padrão daquele tipo de arquivo no futuro (dependendo das configurações do Android).

## Como faço para atualizar o app?

Se instalado via Google Play Store, as atualizações ocorrem automaticamente. Se instalado via sideload (APK), basta baixar o novo APK e instalá-lo em cima da versão anterior — seus dados de catálogo serão preservados (SharedPreferences).

---

# 10. Contatos e Suporte

## Canais de Comunicação

- **GitHub Issues**: https://github.com/antnewscript/SerpMaxEMU-/issues — Use para reportar bugs, sugerir funcionalidades ou perguntas gerais.
- **GitHub Discussions**: https://github.com/antnewscript/SerpMaxEMU-/discussions — Para conversas mais longas, tutoriais ou ajuda da comunidade.
- **Email direto**: angeloherminio2014@gmail.com — Para assuntos privados que não devem ser públicos.

## Como Reportar um Bug

Preencha o modelo padrão do GitHub:

```
### Título do bug
[Descrição curta, ex: "App trava ao tentar abrir jogo .gba"]

### Passos para reproduzir
1. Importar um arquivo .gba
2. Cadastrar um emulador fictício
3. Tentar abrir o jogo
4. Observar o crash

### Comportamento esperado
O jogo deveria abrir com o emulador ou mostrar mensagem de "apenas catalogado".

### Comportamento atual
O app trava e retorna para a tela principal.

### Dispositivo
[Modelo do aparelho, ex: "Pixel 6a"]
### Android version
[14]

### Logcat (opcional)
[snippets de log relevantes]
```

## Traduções

Se você deseja ajudar a traduzir o aplicativo ou esta wiki para outro idioma:

1. Entre em contato pelo email ou GitHub Discussions.
2. O projeto mantém arquivos de strings em `strings.xml` (English como base).
3. Tradutores recebem crédito no arquivo `TRANSLATORS.md` (será criado caso haja contribuições).

## Licença

Este projeto está licenciado sob a licença MIT. Veja o arquivo `LICENSE` no repositório para detalhes completos.

---

*Esta seção do wiki é mantida em sincronia com as releases do projeto. Para sugestões de novas seções ou reportar incorreções, abra uma Issue no repositório etiquetando "docs" ou "faq".*