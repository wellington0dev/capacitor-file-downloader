import assert from 'node:assert/strict';
import test from 'node:test';
import {
  estimateDecodedBytes,
  normalizeBase64,
  normalizeMimeType,
  sanitizeFilename,
  sanitizeSubfolder,
} from '../dist/validation.js';

test('sanitizeFilename removes traversal and path separators', () => {
  assert.equal(sanitizeFilename('../../etc/passwd'), 'passwd');
  assert.equal(sanitizeFilename('C:\\tmp\\arquivo.pdf'), 'arquivo.pdf');
  assert.equal(sanitizeFilename('  ..  '), 'download');
  assert.equal(sanitizeFilename('a\u0000b.csv'), 'a_b.csv');
});

test('sanitizeSubfolder keeps a single safe segment', () => {
  assert.equal(sanitizeSubfolder('Helena'), 'Helena');
  assert.equal(sanitizeSubfolder('../segredo'), '___segredo');
  assert.equal(sanitizeSubfolder('   '), undefined);
});

test('normalizeMimeType falls back to octet-stream', () => {
  assert.equal(normalizeMimeType(' Application/PDF '), 'application/pdf');
  assert.equal(normalizeMimeType('texto sem barra'), 'application/octet-stream');
  assert.equal(normalizeMimeType(undefined), 'application/octet-stream');
});

test('normalizeBase64 strips data prefix and whitespace', () => {
  assert.equal(normalizeBase64('data:application/pdf;base64,YQ=='), 'YQ==');
  assert.equal(normalizeBase64(' Y Q = = '), 'YQ==');
});

test('estimateDecodedBytes accounts for padding', () => {
  assert.equal(estimateDecodedBytes('YQ=='), 1);
  assert.equal(estimateDecodedBytes('YWJj'), 3);
  assert.equal(estimateDecodedBytes(''), 0);
});
