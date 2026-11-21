# Android

## Instalação no app host

```bash
npm install file:../capacitor-file-downloader
npx cap sync android
```

O Capacitor registra o módulo automaticamente via `capacitor.android.src` no `package.json`. O nome registrado é `CapacitorFileDownloader` e deve permanecer idêntico ao `@CapacitorPlugin` em Kotlin e ao `registerPlugin()` em TypeScript.

## Permissões

O manifesto do plugin declara apenas:

```xml
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" android:maxSdkVersion="28" />
```

Em Android 10+ (API 29+) o arquivo é gravado via `MediaStore.Downloads` com `IS_PENDING=1` durante a escrita e `0` ao finalizar — sem permissão de armazenamento. Em API 28 ou inferior, o fallback usa `Environment.DIRECTORY_DOWNLOADS` e dispara `MediaScannerConnection`.

## Comportamento

- `saveToDownloads()` é síncrono do ponto de vista do chamador: o `Promise` só resolve depois que o arquivo foi committed no MediaStore.
- `uri` retornado é um `content://` na API 29+ e pode ser usado por `ACTION_VIEW`/`ACTION_SEND`.
- O plugin não cria notificações de download e não gerencia filas; a UI decide quando e como chamar.
- O Web implementa o mesmo contrato apenas para falhar com mensagem explícita — o app host mantém o fluxo Blob/anchor no navegador.
