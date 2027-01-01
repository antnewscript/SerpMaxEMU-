# SerpMaxEMU Wiki - Perguntas Frequentes

## Instalação e Configuração

### Como instalar o APK?

1. Baixe o arquivo `app-debug.apk` ou uma release do repositório.
2. No seu aparelho Android, abra o arquivo APK.
3. Se aparecer aviso, vá em **Configurações → Segurança** e ative "Fontes desconhecidas" (apenas para esta instalação).
4. Toque em "Instalar" e aguarde a conclusão.
5. O ícone SerpMaxEMU aparecerá na gaveta de aplicativos.

### O app está disponível na Play Store?

Não. O SerpMaxEMU é distribuído exclusivamente pelo GitHub para garantir que não haja versões modificadas ou maliciosas. As atualizações são feitas manualmente pelo desenvolvedor ou via sideload.

### Preciso de root para rodar?

Não. O SerpMaxEMU não requer root em nenhuma circunstância. Todas as operações de arquivo são feitas via Storage Access Framework (SAF) e intents normais do Android.

### O app funciona em qualquer Android?

Funciona em Android 8.0 (API 26) ou superior. Algumas funcionalidades avançadas (Game Mode report, immersive mode fullscreen) exigem Android 13+ (API 31), mas o app funcional sem elas.

## Uso Diário

### Como importar jogos?

1. Abra o SerpMaxEMU.
2. Toque no botão "+ Importar jogos" na tela inicial ou em "Biblioteca → Importar".
3. O seletor de documentos do Android abrirá.
4. Navegue até a pasta onde seus arquivos de jogo estão (.gba, .nes, .sfc, .chd, etc.).
5. Selecione um ou vários arquivos.
6. Os jogos serão catalogados instantaneamente e aparecerão na biblioteca.

### Como abrir um jogo?

1. Certifique-se de que tenha um emulador cadastrado (Configurações → Emuladores → + Cadastrar pacote).
2. Na biblioteca, toque no jogo desejado.
3. Se houver emulador compatível, o Android abrirá o arquivo com o emulador.
4. Se não houver, aparecerá a mensagem: "Apenas catalogado: cadastre um emulador e confirme compatibilidade Android."

### Como faço para marcar um jogo como favorito?

1. Na biblioteca, encontre o jogo desejado.
2. Toque no botão de coração (★/☆) ao lado do título.
3. O coração encherá (★) indicando que é favorito.
4. Para remarcar, toque novamente (voltará a ☆).
5. Você pode depois filtrar a biblioteca para ver apenas "★ Favoritos".

### Como renomear um jogo no catálogo?

1. Na biblioteca, toque no jogo desejado.
2. No menu (⋮) no canto superior direito ou no botão de ações, selecione "Renomear no catálogo".
3. Digite o novo nome.
4. O nome será alterado apenas no registro do catálogo — o arquivo de jogo permanece com o nome original.

### Como remover um jogo da biblioteca?

1. Na biblioteca, toque no jogo desejado.
2. No menu (⋮), selecione "Remover da biblioteca".
3. Confirme a remoção.
4. O registro do jogo será apagado, mas o arquivo original permanecerá no local onde está.
5. Se o jogo tinha permissão SAF persistente e era o único usuário, ela será liberada automaticamente.

## Funcionalidades

### O que significa "Detector de plataforma por extensão"?

Essa funcionalidade analisa os arquivos da sua biblioteca e sugere nomes de plataformas baseados nas extensões dos arquivos:
- `.gba` → Game Boy Advance
- `.nes` → NES
- `.sfc` / `.smc` → SNES
- `.md` / `.gen` / `.smd` → Mega Drive / Genesis
- E mais de 20 sistemas adicionais

Isso **não** afirma que o emulador suporta aquele arquivo — apenas organiza seu catálogo. Você ainda precisará cadastrar um emulador compatível para abrir os jogos.

### Como descobrir quais emuladores são compatíveis?

1. Importe jogos na biblioteca.
2. Vá em Configurações → Emuladores → "Descobrir candidatos instalados".
3. O app listará pacotes instalados que declaram `ACTION_VIEW` para os tipos de arquivo da sua biblioteca.
4. Marque os que deseja cadastrar.
5. Após cadastrar, teste abrindo um jogo — se o handler resolver, abrirá normalmente.

### Posso usar o app sem cadastrar nenhum emulador?

Sim. Jogos sem emulador cadastrado são apenas catalogados. O app não abre o jogo e não simula inicialização. Quando você cadastrar um emulador depois, poderá tentar abrir novamente.

## Privacidade e Dados

### O app envia dados para servidores?

Não. Todo o processamento acontece localmente no aparelho. Não há coleta de dados, Google Analytics, IDs de anunciamento ou transmissão de informações pessoais.

### O que fica armazenado no aparelho?

- Lista de jogos catalogados (título, plataforma, emulador, data de added).
- Lista de plataformas cadastradas.
- Lista de emuladores cadastrados.
- Preferências de perfil (tela imersiva, tela ligada).
- Configurações de backup/restauração (se o usuário exportar/importar).

### O que NÃO é armazenado?

- Conteúdo dos arquivos de jogo (ROMs, ISOs, BIOS).
- Histórico de aberturas de jogos.
- Dados de localização do aparelho.
- Dados de uso ou telemetria.

### O backup exporta meus arquivos de jogo?

Não. O backup exporta apenas o catálogo em formato JSON. Os arquivos de jogo em si permanecem no armazenamento do aparelho e não são movidos, copiados ou incluídos no backup. Em outro aparelho, os arquivos precisam ser selecionados novamente.

## Solução de Problemas

### O app travou (crash). O que fazer?

1. Tente exportar seu catálogo (Configurações → Exportar catálogo) para não perder os registros.
2. Desinstale o aplicativo.
3. Reinstale o app a partir do GitHub.
4. Use "Importar catálogo" para restaurar seus dados.
5. Selecione novamente seus arquivos de jogo.

### Alguns jogos não abrem. E agora?

1. Verifique se tem um emulador cadastrado para esse jogo específico.
2. Verifique se o pacote do emulador está escrito corretamente (ex: `com.example.emulator`, não `example.emulator`).
3. Use "Descobrir candidatos instalados" (Configurações → Emuladores) para encontrar pacotes compatíveis.
4. Se o problema persistir, abra uma Issue no GitHub descrevendo o tipo de arquivo e o emulador usado.

### Aparece a mensagem "App parou". E agora?

1. Isso geralmente ocorre por um erro inesperado no código.
2. Faça o mesmo procedimento do tópico "O app travou (crash)" acima.
3. Se o erro persistir em todas as tentativas, registre os detalhes (versão Android, tipo de arquivo) e abra uma Issue no GitHub.

### Eu apaguei acidentalmente o catálogo. Como recuperar?

1. Se tem um backup recente (exportado anteriormente), use "Importar catálogo" para restaurá-lo.
2. Se não tem backup, terá que importar os arquivos de jogo novamente e reconfigurar plataformas e emuladores.
3. No futuro, faça exportações periódicas do catálogo para não perder o trabalho.

## Compilação e Desenvolvimento

### Como compilar o app do source code?

```sh
# No diretório do projeto:
sh tools/test-catalog.sh    # roda testes unitários de CatRules
gradle assembleDebug        # compila o APK de depuração
# O APK ficará em: app/build/outputs/apk/debug/app-debug.apk
```

### Preciso de JDK 17 para compilar?

Sim. O projeto foi desenvolvido e testado com JDK 17 (Temurin/OpenJDK). Versões mais antigas do Java não são compatíveis com o Gradle 8.9 usado neste projeto.

### Posso contribuir com código?

Sim. Basta fork o repositório no GitHub, criar uma branch, fazer as alterações e enviar um Pull Request. Observe:
- Manter a compatibilidade com Android 8.0 (API 26).
- Manter os testes em `CatalogRulesTest.java` passando.
- Usar nomes em inglês para classes e métodos.
- Não adicionar dependências desnecessárias.

### O projeto aceita tradutores?

Sim. Entre em contato pelo GitHub Discussions ou email angeloherminio2014@gmail.com para colaborar com traduções da interface e da wiki. Créditos serão dados no arquivo `TRANSLATORS.md`.

## Licença

Este projeto está licenciado under a licença MIT. Veja o arquivo `LICENSE` no repositório para detalhes completos sobre uso, modificação e distribuição.

---

*Esta FAQ é atualizada junto com as releases do projeto. Para sugerir nova pergunta ou reportar incorreções, abra uma Issue no repositório etiquetando "faq".*