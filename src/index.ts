import { registerPlugin } from '@capacitor/core';
import type { FileDownloaderPlugin } from './definitions.js';

/** Kept in sync with @CapacitorPlugin(name = ...) on Android. */
const CapacitorFileDownloader = registerPlugin<FileDownloaderPlugin>(
  'CapacitorFileDownloader',
  {
    web: () =>
      import('./web.js').then((m) => new m.CapacitorFileDownloaderWeb()),
  },
);

export * from './definitions.js';
export {
  DEFAULT_MIME_TYPE,
  MAX_DOWNLOAD_BYTES,
  estimateDecodedBytes,
  normalizeBase64,
  normalizeMimeType,
  sanitizeFilename,
  sanitizeSubfolder,
} from './validation.js';
export { CapacitorFileDownloader };
