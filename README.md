# SerpMaxEMU

Launcher/biblioteca retrô independente para Android. Esta primeira versão
organiza somente arquivos escolhidos pela pessoa e não inclui ROMs, BIOS,
jogos, emuladores ou assistente de IA.

## Requisitos

- Android 8.0 (API 26) ou superior; SDK de compilação 35.
- Java 17 e Gradle 8.9 ou superior para compilar.
- A abertura de jogos depende de um emulador já instalado que declare suporte
  Android `ACTION_VIEW` para o tipo de arquivo escolhido.

## Recursos da versão 0.1

- Biblioteca com busca, plataformas cadastráveis, filtros e favoritos.
- Configurações para ativar/desativar, no próprio perfil, tela ligada e modo
  imersivo; ambos são opcionais e não alteram outros apps.
- Importação pelo seletor SAF (`ACTION_OPEN_DOCUMENT`), com acesso somente aos
  documentos escolhidos e persistência da permissão somente quando o provedor
  permite.
- Importações repetidas não duplicam jogos. Remover um item tira somente o
  registro da biblioteca e libera a permissão SAF persistente correspondente;
  o arquivo original permanece intacto.
- Um jogo sem URI/tipo de arquivo, pacote de emulador escolhido e handler
  `ACTION_VIEW` anunciado pelo pacote para seu tipo MIME é apenas catalogado.
  O app não simula uma inicialização nem presume que o emulador aceitará todo
  conteúdo que anuncie esse tipo.
- Perfil com tela imersiva e tela ligada apenas enquanto o perfil está aberto.
  Exibe a versão real da API e, em API 31+, o Game Mode reportado para este app;
  não aplica modos ao emulador. Modos dependem do Android/fabricante. Nenhuma
  métrica de FPS ou aceleração é inventada.
- Sem root, varredura do armazenamento, download de conteúdo ou alteração de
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
publicado por este projeto.

## Integração em uma ROM AOSP

`Android.bp` declara o app como módulo AOSP comum, não privilegiado. Em uma
árvore AOSP que inclua este diretório, o mantenedor pode compilar o módulo com
`m SerpMaxEMU` e incluí-lo na imagem da ROM. Isso não desbloqueia nem grava um
telefone: instalar na partição do sistema exige uma ROM compilada e instalada
pelo usuário/mantenedor, procedimento específico do dispositivo. O app não
solicita permissões de sistema ou assinatura da plataforma.
