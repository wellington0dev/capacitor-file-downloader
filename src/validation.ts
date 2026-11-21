export const DEFAULT_MIME_TYPE = 'application/octet-stream';
export const MAX_FILENAME_LENGTH = 180;
export const MAX_SUBFOLDER_LENGTH = 60;
export const MAX_DOWNLOAD_BYTES = 100 * 1024 * 1024;

const MIME_PATTERN = /^[a-z0-9!#&^_.+-]+\/[a-z0-9!#&^_.+-]+$/;
const CONTROL_PATTERN = /[\u0000-\u001f\u007f]/g;

/** Keeps a single file name: no traversal, no path separators, no control chars. */
export function sanitizeFilename(raw: string): string {
  const base = raw
    .trim()
    .split('/')
    .pop()
    ?.split('\\')
    .pop()
    ?.replace(CONTROL_PATTERN, '_')
    .trim()
    .replace(/^[. ]+|[. ]+$/g, '');
  return (base || 'download').slice(0, MAX_FILENAME_LENGTH);
}

/** Optional single folder segment; anything outside `[A-Za-z0-9_-]` is replaced. */
export function sanitizeSubfolder(raw: string | undefined): string | undefined {
  if (!raw?.trim()) return undefined;
  const cleaned = raw
    .trim()
    .replace(/[^A-Za-z0-9_-]/g, '_')
    .slice(0, MAX_SUBFOLDER_LENGTH);
  return cleaned || undefined;
}

/** Lowercase MIME validation with a conservative octet-stream fallback. */
export function normalizeMimeType(raw: string | undefined): string {
  const value = raw?.trim().toLowerCase() ?? '';
  return MIME_PATTERN.test(value) ? value : DEFAULT_MIME_TYPE;
}

/** Strips a data-URL prefix and whitespace before native base64 decoding. */
export function normalizeBase64(raw: string): string {
  const comma = raw.indexOf('base64,');
  const payload = comma >= 0 ? raw.slice(comma + 'base64,'.length) : raw;
  return payload.replace(/\s+/g, '');
}

/** Estimated decoded size, used to reject oversized payloads before decoding. */
export function estimateDecodedBytes(base64: string): number {
  const normalized = normalizeBase64(base64);
  if (!normalized) return 0;
  const padding = normalized.endsWith('==') ? 2 : normalized.endsWith('=') ? 1 : 0;
  return Math.floor((normalized.length * 3) / 4) - padding;
}
