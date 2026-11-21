/**
 * Contract for saving bytes that the host app has already downloaded.
 *
 * Deliberately narrow: this plugin never performs network I/O and never sees a
 * download token. The host app resolves the authenticated URL, fetches the
 * bytes and hands over only a display name, MIME type and base64 payload.
 */
export interface SaveToDownloadsOptions {
  /** Base64 payload (a `data:...;base64,` prefix and whitespace are accepted). */
  base64: string;
  /** Desired display name. Path separators and control characters are removed. */
  filename: string;
  /** Valid MIME type; falls back to `application/octet-stream`. */
  mimeType?: string;
  /** Optional single safe segment under Downloads (e.g. `Helena`). */
  subfolder?: string;
}

export interface SavedDownload {
  /** Content URI usable by ACTION_VIEW/ACTION_SEND after the file is committed. */
  uri: string;
  displayName: string;
  /** Human-readable path relative to the Downloads root. */
  relativePath: string;
  mimeType: string;
  sizeBytes: number;
}

export interface FileDownloaderPlugin {
  saveToDownloads(options: SaveToDownloadsOptions): Promise<SavedDownload>;
}
