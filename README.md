# capacitor-file-downloader

Capacitor 8 plugin que grava **bytes já baixados pelo app** na coleção Downloads do Android via `MediaStore.Downloads` (API 29+) com fallback para `Environment.DIRECTORY_DOWNLOADS` em API 28 e inferior.

> **Status de distribuição:** repositório GitHub
> `https://github.com/wellington0dev/capacitor-file-downloader.git` privado.
> Licença MIT preparada localmente neste working tree, pendente de confirmação
> de direitos, commit/publicação e decisão de visibilidade do repositório.

O plugin **não faz requisições de rede**, não conhece tokens de download e não interpreta `Content-Disposition`: a aplicação resolve a URL autenticada, busca os bytes e entrega apenas `base64`, `filename`, `mimeType` e, opcionalmente, `subfolder`. Mantém-se separado de `capacitor-native-notifications`.

## API

```ts
import { CapacitorFileDownloader } from 'capacitor-file-downloader';

const saved = await CapacitorFileDownloader.saveToDownloads({
  base64,
  filename: 'relatorio.pdf',
  mimeType: 'application/pdf',
  subfolder: 'Helena',
});
// saved.uri -> content://... (API 29+) ou file://... (legado)
```

## Limites de segurança

- Nome de arquivo sanitizado: sem separadores de caminho, sem `..`, sem caracteres de controle.
- Subpasta opcional restrita a `[A-Za-z0-9_-]`.
- MIME validado por regex; fallback `application/octet-stream`.
- Payload limite de 100 MB (rejeitado antes e depois da decodificação).
- Nenhuma permissão concedida em tempo de execução: `WRITE_EXTERNAL_STORAGE` só é declarada com `maxSdkVersion="28"`.

Ver [docs/android.md](docs/android.md).
