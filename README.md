# SerpMaxEMU

Launcher e biblioteca de jogos retrô para Android (API 26+).
Organiza somente os arquivos que você escolheu. Não inclui ROMs, BIOS,
jogos, emuladores ou assistente de IA. Não realiza download de conteúdo,
não solicita root e não varre o armazenamento do dispositivo.

## Descrição

SerpMaxEMU é um catálogo pessoal e launcher para Android que permite organizar
seus próprios arquivos de jogos via Storage Access Framework (SAF, `ACTION_OPEN_DOCUMENT`).
O usuário seleciona os arquivos, o catálogo registra metadados (título, plataforma,
tipo MIME, origem) e a abertura de jogo ocorre apenas quando um emulador instalado
declarar suporte a `ACTION_VIEW` para o tipo de arquivo escolhido.

### Capabilidades principais

- **Importação via SAF** – Seleção de documentos pelo seletor nativo do Android.
  O app não varre o armazenamento e não duplica registros.
- **Busca e filtros** – Busca por título, filtro por plataforma, contagem de
  itens, favoritos e ordenação (A–Z, recentes, plataforma).
- **Detecção de plataforma por extensão** – Sugestão de plataforma baseada na
  extensão do arquivo (ex: `.gba` → Game Boy Advance). Nunca afirma compatibilidade
  de emulador; apenas organiza.
- **Catálogo de emuladores** – Cadastro de pacotes de emuladores instalados.
  Descoberta de candidatos que declaram `ACTION_VIEW` para os tipos de arquivo
  da biblioteca. A verificação real do handler ocorre antes de tentar abrir.
- **Detalhes e edição** – Visualização de título, plataforma, emulador, MIME e
  origem. Renomeação no catálogo sem alterar o arquivo original. Marcação de
  favoritos.
- **Backup e restauração** – Exportação e importação do catálogo em JSON via SAF.
  ROMs e permissões SAF não são incluídas no backup; em outro aparelho, os
  arquivos precisam ser escolhidos novamente.
- **Remoção segura** – Remoção do registro da biblioteca e liberação da permissão
  SAF persistente quando nenhum outro jogo usa o mesmo documento. O arquivo
  original permanece intacto.
- **Perfil focado** – Tela imersiva e manutenção da tela ligada somente enquanto
  o perfil está ativo. Exibição da versão real da API e do Game Mode reportado
  (API 31+), sem alteração de modos no emulador.
- **Controle na tela** – Direcional com setas, botões de face (A/B/X/Y, símbolos
  da PS1 ou grade arcade), Start/Select e ombros L/R. O esquema muda por console
  (NES, Game Boy, SNES, PS1, Arcade, Completo) e é escolhido automaticamente
  pela plataforma do jogo. Botões redondos com toque, vibração e clique sonoro.
- **Funções do controle** – Turbo (rajada ao segurar), repetição automática nas
  setas, inversão dos lados (mão esquerda/direita), modo paisagem ao abrir o
  controle, tela ligada e imersão, e histórico dos últimos botões pressionados.
- **Botão de configuração** – O ícone ⚙ aparece no cabeçalho de todas as telas,
  além da aba "Config." na barra inferior.
- **Permissões mínimas** – Apenas `android.permission.VIBRATE` (feedback háptico
  do controle) é declarada no manifesto. Arquivos são acessados pelo SAF, sem
  permissão de armazenamento.
- **Compatível com AOSP** – Módulo `Android.bp` como app comum, não privilegiado.
  Compilável com `m SerpMaxEMU` em uma árvore AOSP, mas não solicita permissões
  de sistema ou assinatura da plataforma.

### O que NÃO é

- Não é um emulador.
- Não inclui ROMs, BIOS, jogos, emuladores ou assistente de IA.
- Não baixa conteúdo da internet.
- Não solicita permissões de root ou de acesso total ao armazenamento.
  A única permissão declarada é `VIBRATE`, para a vibração do controle.
- Não altera configurações de CPU, GPU ou processos de outros apps.
- Não simula inicialização nem presume que o emulador aceitará todo conteúdo
  que anuncie aquele tipo MIME.

### Requisitos

- Android 8.0 (API 26) ou superior.
- SDK de compilação 35.
- Java 17 e Gradle 8.9 ou superior para compilação.
- Abertura de jogos depende de emulador já instalado que declare `ACTION_VIEW`.

### Compilar e testar

Com Android SDK instalado e `ANDROID_HOME` configurado:

```sh
sh tools/test-catalog.sh
gradle assembleDebug
```

APK de depuração: `app/build/outputs/apk/debug/app-debug.apk`.
Verifique o artefato local antes de distribuir:

```sh
sha256sum app/build/outputs/apk/debug/app-debug.apk
```

Uma compilação de depuração é para teste, não é uma release. Nenhum APK é
publicado automaticamente pela branch principal. O workflow
`.github/workflows/build.yml` roda os testes do catálogo e compila o APK de
depuração como artefato (e cria pré-lançamento apenas em tags `serpmaxemu-v*`).

### Integração em uma ROM AOSP

`Android.bp` declara o app como módulo AOSP comum, não privilegiado. Em uma
árvore AOSP que inclua este diretório, o mantenedor pode compilar o módulo com
`m SerpMaxEMU` e incluí-lo na imagem da ROM. Isso não desbloqueia nem grava
um telefone: instalar na partição do sistema exige uma ROM compilada e instalada
pelo usuário/mantenedor, procedimento específico do dispositivo. O app não
solicita permissões de sistema ou assinatura da plataforma.

## Perguntas frequentes

**O SerpMaxEMU é um emulador?**
Não. SerpMaxEMU é um launcher e catálogo de jogos para Android que organiza
arquivos que o usuário já possui. A abertura de jogos delega a um emulador
externo instalado que declare suporte a `ACTION_VIEW` para o tipo de arquivo
selecionado.

**Onde ficam meus jogos?**
Os arquivos permanecem no local onde o usuário já os tem guardados. O app acessa
apenas os documentos selecionados via SAF; o arquivo original nunca é movido,
renomeado ou apagado.

**Precisa de root ou permissão de armazenamento total?**
Não. Não solicita root, não varre o armazenamento e não altera CPU, GPU ou
processos de outros apps. Acessa somente os documentos selecionados por você.

**Posso levar meu catálogo para outro aparelho?**
Sim. Exporte/importe o JSON do catálogo em Configurações. Permissões SAF e
arquivos não são copiados — no outro aparelho, selecione os arquivos novamente.

**O app funciona sem emulador instalado?**
Sim. Jogos sem emulador cadastrado ou sem handler `ACTION_VIEW` declarado são
apenas catalogados. O app não abre o jogo e não simula uma inicialização.

**Quais extensões de arquivo são suportadas?**
O catálogo inclui sugestões de plataforma para extensões comuns (NES, SNES,
Game Boy, Game Boy Advance, Sega Mega Drive, PlayStation, PlayStation Portable,
Atari, Arcade, etc.). A lista pode ser expandida nas configurações de plataformas.