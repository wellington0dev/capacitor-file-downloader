import { WebPlugin } from '@capacitor/core';
import type {
  FileDownloaderPlugin,
  SavedDownload,
  SaveToDownloadsOptions,
} from './definitions.js';

/** Web has no Downloads collection; the host app keeps its Blob/anchor path. */
export class CapacitorFileDownloaderWeb
  extends WebPlugin
  implements FileDownloaderPlugin
{
  async saveToDownloads(
    _options: SaveToDownloadsOptions,
  ): Promise<SavedDownload> {
    throw new Error('Saving to Downloads is only available on Android.');
  }
}
