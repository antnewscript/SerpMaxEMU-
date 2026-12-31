# SerpMaxEMU

[![Site do projeto](https://img.shields.io/badge/site-SerpMaxEMU-orange)](https://antnewscript.github.io/SerpMaxEMU-/)
[![Build SerpMaxEMU](https://github.com/antnewscript/SerpMaxEMU-/actions/workflows/build.yml/badge.svg)](https://github.com/antnewscript/SerpMaxEMU-/actions/workflows/build.yml)

**SerpMaxEMU** é um launcher e biblioteca de jogos retrô para Android (API 26+):
um catálogo pessoal para organizar seus próprios arquivos de ROM/jogos escolhidos
via SAF (`ACTION_OPEN_DOCUMENT`), classificar por plataforma e abrir com emuladores
já instalados que declarem `ACTION_VIEW` para o tipo de arquivo. Também pode ser
compilado como módulo comum em uma ROM AOSP (`Android.bp`).

> **O que NÃO é:** não é um emulador e não inclui ROMs, BIOS, jogos, emuladores ou
> assistente de IA. Não faz download de conteúdo, não pede root, não varre o
> armazenamento e não altera CPU/GPU nem processos de outros apps.

Palavras-chave: launcher retrô Android, biblioteca de jogos, gerenciador de
catálogo de ROMs, organização de jogos por plataforma, SAF, `ACTION_VIEW`, AOSP,
Android 8+, Java.

Site e documentação para usuários e buscadores:
**https://antnewscript.github.io/SerpMaxEMU-/**

## Perguntas frequentes

**O SerpMaxEMU é um emulador?**
Não. É um launcher/catálogo que organiza os arquivos escolhidos por você e delega
a abertura a um emulador externo compatível, verificado via `ACTION_VIEW`.

**Onde ficam meus jogos?**
Onde você já os guardou. O app acessa apenas os documentos selecionados via SAF;
o arquivo original nunca é movido, renomeado ou apagado.

**Precisa de root ou permissão de armazenamento total?**
Não. Sem root, sem varredura do armazenamento e sem permissões de sistema.

**Posso levar meu catálogo para outro aparelho?**
Sim: exporte/importe o JSON do catálogo em Configurações. Permissões SAF e
arquivos não são copiados — no outro aparelho, selecione os arquivos novamente.

## Requisitos

- Android 8.0 (API 26) ou superior; SDK de compilação 35.
- Java 17 e Gradle 8.9 ou superior para compilar.
- A abertura de jogos depende de um emulador já instalado que declare suporte
  Android `ACTION_VIEW` para o tipo de arquivo escolhido.

## Recursos da versão 0.2

- **Biblioteca organizada:** busca, filtros por plataforma/favoritos, contagem de
  itens, ordenação (A–Z, recentes ou plataforma) e botão para limpar filtros.
- **Detalhes e edição:** veja título, plataforma, emulador, tipo MIME e origem;
  renomeie o registro no catálogo (sem tocar no arquivo) e marque favoritos.
- **Plataformas:** cadastre/remova sistemas e detecte automaticamente a plataforma
  de jogos sem classificação a partir da extensão do arquivo (dica de organização,
  nunca promessa de compatibilidade).
- **Emuladores:** cadastre/remova pacotes, veja quantos jogos usam cada pacote e
  descubra candidatos instalados que declaram `ACTION_VIEW` para os tipos de
  arquivo da sua biblioteca. O app continua verificando o handler antes de abrir.
- **Backup do catálogo:** exporte e importe os registros (jogos, plataformas e
  emuladores) em JSON pelo seletor SAF. ROMs e permissões SAF não são exportados;
  em outro aparelho, os arquivos precisam ser escolhidos novamente.
- **Importação SAF (`ACTION_OPEN_DOCUMENT`):** acesso somente aos documentos
  escolhidos, persistência da permissão somente quando o provedor permite, e
  importações repetidas não duplicam jogos.
- **Remoção segura:** remover um item tira somente o registro da biblioteca e
  libera a permissão SAF persistente correspondente quando nenhum outro jogo usa
  o mesmo documento; o arquivo original permanece intacto.
- **Abertura honesta:** um jogo sem URI/tipo de arquivo, pacote de emulador
  escolhido e handler `ACTION_VIEW` anunciado pelo pacote para seu tipo MIME é
  apenas catalogado. O app não simula uma inicialização nem presume que o
  emulador aceitará todo conteúdo que anuncie esse tipo.
- **Perfil com tela imersiva e tela ligada** apenas enquanto o perfil está aberto.
  Exibe a versão real da API e, em API 31+, o Game Mode reportado para este app;
  não aplica modos ao emulador. Modos dependem do Android/fabricante. Nenhuma
  métrica de FPS ou aceleração é inventada.
- **Sem root**, varredura do armazenamento, download de conteúdo ou alteração de
  CPU/GPU/processos de outros apps.

## Compilar e testar

Com Android SDK instalado e `ANDROID_HOME` configurado:

```sh
sh tools/test-catalog.sh
gradle assembleDebug
```

APK de depuração: `app/build/outputs/apk/debug/app-debug.apk`. Verifique o
artefato local antes de distribuir:

```sh
sha256sum app/build/outputs/apk/debug/app-debug.apk
```

Uma compilação de depuração é para teste, não é uma release. Nenhum APK é
publicado automaticamente pela branch principal; o workflow
`.github/workflows/build.yml` roda os testes do catálogo e compila o APK de
depuração como artefato (e cria pré-lançamento apenas em tags `serpmaxemu-v*`).

## Integração em uma ROM AOSP

`Android.bp` declara o app como módulo AOSP comum, não privilegiado. Em uma
árvore AOSP que inclua este diretório, o mantenedor pode compilar o módulo com
`m SerpMaxEMU` e incluí-lo na imagem da ROM. Isso não desbloqueia nem grava um
telefone: instalar na partição do sistema exige uma ROM compilada e instalada
pelo usuário/mantenedor, procedimento específico do dispositivo. O app não
solicita permissões de sistema ou assinatura da plataforma.
