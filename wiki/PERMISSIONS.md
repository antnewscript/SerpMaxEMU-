# SerpMaxEMU Wiki - Permissões e Privacidade

## Permissões Solicitadas pelo Aplicativo

O SerpMaxEMU solicita apenas as permissões estritamente necessárias para suas funções principais. O app não solicita permissões de root, acesso total ao armazenamento ou permissões de sistema.

### Permissão AndroidManifest.xml

O manifesto declara **uma única permissão**:

| Permissão | Descrição | Nível Android | Quando é usada |
|-----------|-----------|---------------|----------------|
| `android.permission.VIBRATE` | Vibração do aparelho | Normal (concedida na instalação, sem diálogo) | Feedback háptico curto ao apertar os botões do controle na tela. Pode ser desligado em Configurações → "Vibração ao apertar os botões". |

### Permissões que o app NÃO declara

| Permissão | Motivo |
|-----------|--------|
| `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` | O app usa SAF (`ACTION_OPEN_DOCUMENT`), que não exige permissão de armazenamento. |
| `MANAGE_EXTERNAL_STORAGE` | Nunca solicitada; o app não varre nem gerencia o armazenamento. |
| `INTERNET` | O app não transmite dados; funciona 100% offline. |
| `SYSTEM_ALERT_WINDOW` (sobrepor janelas) | O controle roda dentro do próprio app, sem desenhar sobre outros apps. |

### Permissões SAF (Storage Access Framework) — Sempre Necessárias

Essas são as permissões efetivas concedidas pelo usuário nas caixas de diálogo do Android:

| Ação no App | Permissão Efetiva | Concedida pelo Usuário |
|-------------|-------------------|------------------------|
| **Importar arquivos** (`ACTION_OPEN_DOCUMENT`) | Acesso somente aos documentos selecionados pelo usuário na caixa de diálogo | ✅ Na primeira importação — o usuário toca "Allow" no seletor. |
| **Exportar catálogo JSON** | Acesso somente ao local de saída escolhido pelo usuário na caixa de diálogo | ✅ Ao clicar em "Exportar" — o usuário escolhe onde salvar. |
| **Abrir jogo com emulador** | `FLAG_GRANT_READ_URI_PERMISSION` — concedido no intent que abre o arquivo | ✅ No momento de tocar "Abrir" — o Android solicita temporariamente. |

### Por que o app não solicita `READ_EXTERNAL_STORAGE` em Android 11+?

A partir do Android 11, a Google substituiu `READ_EXTERNAL_STORAGE` por permissões mais específicas baseadas em Scoped Storage. O SerpMaxEMU foi desenhado desde o início para usar `ACTION_OPEN_DOCUMENT` (SAF), que funciona em todas as versões sem precisar da permissão ampla.

### Privacidade e Dados do Usuário

#### O que o app NÃO faz

- ✅ **Não envia dados para servidores**: Todo o processamento acontece localmente no aparelho. Não há Google Analytics, Firebase, coleta de telemetria ou IDs de anunciamento.
- ✅ **Não varre o armazenamento**: O app não faz varredura automática em busca de arquivos. Todo o conteúdo vem da escolha explícita do usuário via seletor de documentos.
- ✅ **Não coleta dados de localização**: Nem mesmo aproximado.
- ✅ **Não armazena histórico de aberturas**: O catálogo apenas registra jogos, não quando ou quantas vezes foram abertos.
- ✅ **Não solicita permissões de root**: O app funciona sem root em qualquer aparelho compatível.
- ✅ **Não coleta endereço de e-mail ou informações pessoais** exceto o que o usuário fornece voluntariamente (ex: ao abrir uma Issue no GitHub).

#### O que o app ARMAZENA localmente

| Dado | Onde fica | Exclusão |
|------|-----------|----------|
| Lista de jogos catalogados (título, plataforma, emulador, URI, favorito, data) | SharedPreferences do app (arquivo interno) | Ao desinstalar o app ("Limpar dados") ou exportar/importar backup. |
| Plataformas cadastradas | SharedPreferences do app | Mesmo acima. |
| Emuladores cadastrados | SharedPreferences do app | Mesmo acima. |
| Preferências de perfil (tela imersiva, tela ligada) | SharedPreferences do app | Mesmo acima. |
| Caminho do último backup | SharedPreferences do app | Mesmo acima. |

#### Backup e Privacy

- **Exportar catálogo**: Gera um arquivo JSON no armazenamento do usuário. Esse arquivo contém apenas metadados (título, plataforma, emulador, MIME, URI, favorito, data). **Não inclui** o conteúdo dos arquivos de jogo (ROMs/ISOs).
- **Importar catálogo**: Lê o arquivo JSON e restaura os metadados. Os arquivos de jogo precisam ser selecionados novamente — eles não são copiados automaticamente.
- **Ao desinstalar**: Se o usuário escolher "Limpar dados" nas configurações do aplicativo, todos os registros locais (jogos, plataformas, emuladores, preferências) são apagados. Os arquivos de jogo no armazenamento permanecem intactos, pois eles ficam fora do escopo do app.

## Permissões que o App NÃO Solicita

| Permissão | Motivo |
|-----------|--------|
| `android.permission.READ_ALL_FILES` (Android 11+) | O app usa SAF seleto; não precisa de acesso amplo. |
| `android.permission.WRITE_EXTERNAL_STORAGE` (Android 11+) | O app não grava arquivos de jogo; apenas catálogo. |
| `android.permission.INTERNET` | O app não transmite dados para servidores e funciona offline. |
| `android.permission.ACCESS_FINE_LOCATION` | O app não precisa de localização. |
| `android.permission.ACCESS_COARSE_LOCATION` | O app não precisa de localização. |
| `android.permission.CALL_PHONE` | O app não faz ligações. |
| `android.permission.READ_SMS` / `WRITE_SMS` | O app não lê ou escreve SMS. |
| `android.permission.SYSTEM_ALERT_WINDOW` | O controle não é desenhado sobre outros apps. |
| `android.permission.CAMERA` / `RECORD_AUDIO` | O app não usa câmera nem microfone. |
| `com.android.vending.BILLING` | O app é gratuito; não há compras internas. |

## Como Verificar Permissões Instaladas

1. No aparelho Android: **Configurações → Aplicativos → SerpMaxEMU → Permissões**.
2. Você verá listada apenas a permissão **Vibração** (usada pelos botões do controle).
3. **Não haverá** permissões de armazenamento, localização, internet nem permissões de sistema (brilho, volume, aparecer sobre outros apps, etc.).
4. O acesso aos arquivos acontece pelo seletor nativo do Android (SAF) e é concedido documento a documento, a cada importação.

## Perguntas Frequentes sobre Permissões

### Por que o app pede permissão de leitura de armazenamento se eu só quero catalogar jogos?

A permissão `READ_EXTERNAL_STORAGE` (em versões antigas do Android) ou o fluxo SAF (em versões novas) é necessário para **selecionar** os arquivos de jogo. Sem essa permissão, o seletor de documentos não abriria e o usuário não poderia importar nenhum jogo.

### Eu revoguei a permissão de armazenamento. Como restaurá-la?

1. Vá em **Configurações → Aplicativos → SerpMaxEMU → Permissões**.
2. Ative novamente "Armazenamento" ou "Acesso a arquivos".
3. Abra o SerpMaxEMU e toque em "Importar jogos" novamente — a caixa de diálogo reaparecerá pedindo permissão.
4. Após conceder, seus dados permanecerão intactos (estão em SharedPreferences, não no armazenamento sistêmico).

### O app funciona se eu negar a permissão de armazenamento?

Não. As funcionalidades básicas (importar jogos, abrir jogos, exportar backup) dependem do acesso a documentos. Se a permissão for negada, o app exibirá a mensagem: "Este aparelho não oferece um seletor de documentos SAF." e as funções correspondentes serão desabilitadas.

## Segurança

### O código é de código aberto?

Sim. O repositório no GitHub contém todo o código-fonte, incluindo:
- `MainActivity.java` — lógica da UI.
- `CatalogRules.java` — regras puras de catálogo (Java).
- `CatalogRulesTest.java` — testes unitários.
- `build.gradle.kts` — configuração de build.
- `AndroidManifest.xml` — declarações de permissões.

### Houve alguma vulnerabilidade de segurança reportada?

Até a versão 0.3.0, não foram reportadas vulnerabilidades de segurança conhecidas. O projeto segue boas práticas de:
- Não inserir segredos (chaves, tokens) no código-fonte.
- Usar intents padrão do Android para ações seguras (abrir arquivos).
- Validar todas as entradas do usuário antes de processar.

### O app contém malware ou adware?

Não. O projeto é mantido por um desenvolvedor individual com o objetivo de fornecer uma ferramenta de catálogo de jogos sem fins lucrativos. Não há código malicioso, adware ou criptominerador.

## Relatório de Permissões (Exemplo para o Usuário)

Ao instalar o app, o usuário verá algo como:

```
Permissões solicitadas:
- Vibração (apertar os botões do controle)

Essa permissão permite:
- Vibrar rapidamente ao tocar nas setas e botões do controle na tela.

Arquivos:
- Sem permissão de armazenamento: você escolhe os arquivos pelo seletor
  nativo do Android (SAF), um por um.
```

---

*Esta seção do wiki é mantida atualizada junto com as releases do projeto. Para dúvidas específicas sobre permissões, abra uma Issue no repositório etiquetando "permissions".*