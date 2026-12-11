'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const {
  serializeModelId,
  parseRemoteImageUrl,
  parseInlineImage,
  isBearerTokenMatch,
  buildInboundText
} = require('./index.js');

test('serializeModelId supports WhatsApp Web Wid layouts', () => {
  assert.equal(serializeModelId('919999999999@c.us'), '919999999999@c.us');
  assert.equal(serializeModelId({ _serialized: '123@g.us' }), '123@g.us');
  assert.equal(serializeModelId({ $1: '456@lid' }), '456@lid');
  assert.equal(serializeModelId({ user: '789', server: 'c.us' }), '789@c.us');
  assert.equal(serializeModelId(null), '');
});

test('isBearerTokenMatch uses constant-time matching and requires Bearer token', () => {
  const secret = 'abcdefghijklmnopqrstuvwxyz123456';
  assert.equal(isBearerTokenMatch(`Bearer ${secret}`, secret), true);
  assert.equal(isBearerTokenMatch(`bearer ${secret}`, secret), true);
  assert.equal(isBearerTokenMatch(`Bearer ${secret}x`, secret), false);
  assert.equal(isBearerTokenMatch('Bearer wrong-token', secret), false);
  assert.equal(isBearerTokenMatch('', secret), false);
  assert.equal(isBearerTokenMatch(`Bearer ${secret}`, ''), false);
});

test('parseRemoteImageUrl requires HTTPS and enforces length bounds', () => {
  assert.equal(parseRemoteImageUrl(''), null);
  assert.equal(parseRemoteImageUrl(' https://example.com/head.png '), 'https://example.com/head.png');
  assert.throws(() => parseRemoteImageUrl('http://example.com/head.png'), /HTTPS/);
  assert.throws(() => parseRemoteImageUrl(`https://example.com/${'a'.repeat(2040)}`), /too long/);
});

test('parseInlineImage validates MIME type, base64, size, and sanitizes filenames', () => {
  const validPngBase64 = Buffer.from([0x89, 0x50, 0x4e, 0x47]).toString('base64');
  const parsed = parseInlineImage({
    mediaData: validPngBase64,
    mediaMimeType: 'image/png; charset=utf-8',
    mediaFilename: '../../evil/status.png'
  });
  assert.equal(parsed.mimetype, 'image/png');
  assert.equal(parsed.filename, 'status.png');
  assert.equal(parsed.filesize, 4);

  assert.throws(
    () => parseInlineImage({ mediaData: validPngBase64, mediaMimeType: 'application/pdf' }),
    /mediaMimeType/
  );
  assert.throws(
    () => parseInlineImage({ mediaData: `data:image/png;base64,${validPngBase64}`, mediaMimeType: 'image/png' }),
    /base64/
  );
  const oversized = 'A'.repeat(Math.ceil((2 * 1024 * 1024) / 3) * 4 + 4);
  assert.throws(
    () => parseInlineImage({ mediaData: oversized, mediaMimeType: 'image/png' }),
    /2 MiB/
  );
});

test('buildInboundText formats text, captions, and media placeholders', () => {
  assert.equal(buildInboundText('chat', '', false, 'Hello MC!'), 'Hello MC!');
  assert.equal(buildInboundText('sticker', '', true, ''), '🧩 [Sticker]');
  assert.equal(buildInboundText('image', '', true, 'Look at this build'), '🖼️ [Image] Look at this build');
  assert.equal(buildInboundText('document', 'rules.pdf', true, ''), '📎 [Document: rules.pdf]');
  assert.equal(buildInboundText('unknown', '', false, ''), '');
});
