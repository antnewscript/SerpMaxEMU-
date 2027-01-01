# SerpMaxEMU Wiki - Integração AOSP

## Compilando como Módulo AOSP

### Pré-requisitos

1. **Árvore AOSP**: Ter um ambiente de build AOSP funcionando (repo sync, lunch, make).
2. **Ferramentas**: `make`, `jack`, `apkid` (dependendo da versão do AOSP).
3. **Local do código**: Colocar o diretório `app/` dentro da árvore AOSP (pode estar em `packages/apps/SerpMaxEMU/` ou em um diretório customizado `packages/extra/SerpMaxEMU/`).

### Passo a Passo

#### 1. Copiar os arquivos do projeto

```sh
# No diretório da árvore AOSP:
mkdir -p packages/apps/SerpMaxEMU
cp -R /caminho/para/SerpMaxEMU/* packages/apps/SerpMaxEMU/
```

#### 2. Configurar o Android.bp

O arquivo `Android.bp` já incluso na raiz do projeto SerpMaxEMU foi desenvolvido para ser inclusivo. Copie-o para o local adequado:

```bash
cp Android.bp packages/apps/SerpMaxEMU/Android.bp
```

**Conteúdo do Android.bp** (já incluso):

```bp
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

#### 3. Compilar o módulo

```sh
# No diretório da árvore AOSP:
m SerpMaxEMU
```

#### 4. Local do APK gerado

```sh
out/target_product/system/app/SerpMaxEMU/SerpMaxEMU.apk
```

### Comportamento no AOSP

| Característica | Descrição |
|----------------|-----------|
| **Tipo de módulo** | `android_app` comum (não privilegiado) |
| **Acesso a sistema** | Nenhum — o app tem apenas as permissões que o usuário conceder via dialogs do Android. |
| **Integração de launcher** | Pode ser definido como launcher padrão nas configurações do sistema, se desejado (require modifier no Manifest). |
| **Game Mode report** | Em API 31+, o app pode reportar o Game Mode ativo, mas não o altera nem força modos no emulador. |
| **Atualizações** | Atualizado via Google Play Store ou sideloading de APKs, igual qualquer outro app. |

## Permissões no AOSP

### Permissões Declaradas no AndroidManifest.xml

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="dev.serpmaxemu">
    
    <queries>
        <intent>
            <action android:name="android.intent.action.VIEW" />
            <data android:mimeType="*/*" />
        </intent>
    </queries>
    
    <application
        android:allowBackup="false"
        android:icon="@drawable/serp_icon"
        android:label="@string/app_name"
        android:theme="@style/AppTheme">
        
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

### O que cada parte faz

| Elemento | Descrição |
|----------|-----------|
| `<queries>` | Declara que o app precisa interceptar intents do tipo `ACTION_VIEW` para qualquer MIME type (`*/*`). Isso garante que o app possa abrir arquivos com emuladores instalados. |
| `android:allowBackup="false"` | Impede que o usuário faça backup do app via Android Backup Service — o dado fica no armazenamento interno do app apenas. |
| `android:icon="@drawable/serp_icon"` | Ícone do app exibido no drawer e configurações. |
| `android:label="@string/app_name"` | Nome que aparece abaixo do ícone e nas configurações. |
| `android:theme="@style/AppTheme"` | Estilo visual definido em `res/values/styles.xml`. |
| `android:exported="true"` | Permite que o activity seja aberta de fora do app (necessário para que emuladores possam chamar o SerpMaxEMU via intent). |
| `<intent-filter>` MAIN + LAUNCHER | Faz o app aparecer no drawer de aplicativos e na tela inicial. |

### Permissões Solicitadas em Tempo de Execução

O app não solicita permissões no manifest amplo. Todas as permissões são solicitadas através do fluxo SAF (Storage Access Framework) quando o usuário realiza uma ação:

1. **Importar arquivos**: O sistema mostra a caixa de diálogo nativa de seleção de documentos.
2. **Exportar catálogo**: Igual ao acima, mas para saída.
3. **Abrir jogo**: O intent `ACTION_VIEW` é criado com `FLAG_GRANT_READ_URI_PERMISSION`, que o sistema concede temporariamente.

## Personalizando o AOSP Integration

### Como definir o SerpMaxEMU como launcher padrão

Em uma ROM AOSP customizada, é possível configurar o app como launcher padrão editando o `AndroidManifest.xml`:

```xml
<intent-filter>
    <action android:name="android.intent.action.MAIN" />
    <category android:name="android.intent.category.HOME" />
    <category android:name="android.intent.category.DEFAULT" />
</intent-filter>
```

Isso fará com que, ao pressionar o botão "Home", o usuário seja levado para o SerpMaxEMU em vez do launcher sistema. **Atenção**: Isso pode substituir o launcher usual do usuário; recomenda-se testar em dispositivo de desenvolvimento primeiro.

### Como integrar no menu de aplicativos

O `android:icon` e `android:label` no manifest já fazem o app aparecer no drawer de aplicativos automaticamente. Não é necessário código adicional.

### Problemas conhecidos no AOSP

| Problema | Causa | Solução |
|----------|-------|---------|
| App não aparece no drawer | `android:label` ou `android:icon` ausentes/incorretos no manifest. | Verificar o Android.bp e o manifest. |
| Crash ao tentar importar arquivos | Falta do `<queries>` no manifest para `ACTION_VIEW`. | Adicionar o bloco `<queries>` como mostrado acima. |
| Game Mode não reportado | `platform_apis: true` no Android.bp. | Manter `platform_apis: false` (padrão). |

## Diretrizes para Mantenedores de ROM

1. **Não modificar o Android.bp** a menos que necessário — ele foi desenhado para ser "out-of-the-box".
2. **Manter `minSdk 26` e `targetSdk 35`** —compatibilidade com Android 8.0 até 14.
3. **Não remover o bloco `<queries>`** — esse é essencial para o funcionamento do SAF e abertura de arquivos.
4. **Testar em dispositivo real** antes de incluir na ROM final — alguns emuladores podem não declarar `ACTION_VIEW` corretamente, fazendo jogos ficar apenas "catalogados".
5. **Assinatura**: O app pode ser compilado sem assinatura de plataforma (é um `android_app` comum). Se for necessário incluir na partição do sistema (`system/priv-app`), será necessário assinar com a chave da plataforma, o que não é obrigatório para o funcionamento básico.

## Exemplo de Integração Completa

Abaixo um exemplo de como ficaria a estrutura após integração em uma ROM AOSP:

```
/packages/apps/SerpMaxEMU/
├── Android.bp          # Módulo definido como acima
├── AndroidManifest.xml # Com <queries> e filters
├── build.gradle.kts    # Configuração de build (pode ser igual ao do repo original)
├── src/
│   └── main/
│       ├── AndroidManifest.xml (copiado ou linkado)
│       ├── java/
│       │   └── dev/serpmaxemu/
│       │       ├── MainActivity.java
│       │   ├── CatalogRules.java
│       │   └── CatalogRulesTest.java
│       └── res/
│           ├── drawable/serp_icon.xml
│           ├── values/strings.xml
│           └── values/colors.xml
└── ... (outros arquivos de suporte)
```

Ao compilar `m SerpMaxEMU`, o APK será instalado automaticamente na imagem da ROM (pasta `system/app/`), e o usuário poderá abri-lo a partir do drawer ou configurá-lo como launcher padrão.

---

*Esta seção do wiki é mantida atualizada junto com as releases do projeto. Para dúvidas sobre integração AOSP, abra uma Issue no repositório etiquetando "aosp".*