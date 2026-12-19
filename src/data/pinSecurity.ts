export interface PinCredentialStore {
  saltHex: string;
  pinHashHex: string;
  securityQuestionIndex: number;
  answerSaltHex: string;
  answerHashHex: string;
  recoverySaltHex: string;
  recoveryHashHex: string;
}

const PBKDF2_ITERATIONS = 100_000;

function randomBytesHex(length = 16): string {
  const bytes = new Uint8Array(length);
  if (typeof globalThis !== 'undefined' && globalThis.crypto?.getRandomValues) {
    globalThis.crypto.getRandomValues(bytes);
  } else {
    for (let i = 0; i < length; i++) {
      bytes[i] = Math.floor(Math.random() * 256);
    }
  }
  return Array.from(bytes, (b) => b.toString(16).padStart(2, '0')).join('');
}

function hexToBytes(hex: string): Uint8Array {
  const out = new Uint8Array(hex.length / 2);
  for (let i = 0; i < out.length; i++) {
    out[i] = parseInt(hex.slice(i * 2, i * 2 + 2), 16);
  }
  return out;
}

function bytesToHex(bytes: Uint8Array): string {
  return Array.from(bytes, (b) => b.toString(16).padStart(2, '0')).join('');
}

function constantTimeEquals(a: string, b: string): boolean {
  if (a.length !== b.length || a.length === 0) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) {
    diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  }
  return diff === 0;
}

function normalizeSecret(input: string): string {
  return input.trim().toUpperCase().replace(/[\s-]+/g, '');
}

/**
 * Pure JS SHA-256 + HMAC-SHA256 fallback only when Web Crypto `crypto.subtle` is absent
 * (never used on normal modern browsers/Android WebView where Web Crypto executes PBKDF2 natively).
 */
function sha256Bytes(data: Uint8Array): Uint8Array {
  const K = new Uint32Array([
    0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
    0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
    0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
    0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
    0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
    0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
    0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
    0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2,
  ]);
  const H = new Uint32Array([
    0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a,
    0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19,
  ]);

  const bitLen = data.length * 8;
  const paddedLen = Math.ceil((data.length + 9) / 64) * 64;
  const padded = new Uint8Array(paddedLen);
  padded.set(data);
  padded[data.length] = 0x80;
  const view = new DataView(padded.buffer);
  view.setUint32(paddedLen - 4, bitLen >>> 0, false);
  view.setUint32(paddedLen - 8, Math.floor(bitLen / 0x100000000), false);

  const W = new Uint32Array(64);
  const rotr = (x: number, n: number) => (x >>> n) | (x << (32 - n));

  for (let offset = 0; offset < paddedLen; offset += 64) {
    for (let i = 0; i < 16; i++) {
      W[i] = view.getUint32(offset + i * 4, false);
    }
    for (let i = 16; i < 64; i++) {
      const s0 = rotr(W[i - 15], 7) ^ rotr(W[i - 15], 18) ^ (W[i - 15] >>> 3);
      const s1 = rotr(W[i - 2], 17) ^ rotr(W[i - 2], 19) ^ (W[i - 2] >>> 10);
      W[i] = (W[i - 16] + s0 + W[i - 7] + s1) >>> 0;
    }

    let [a, b, c, d, e, f, g, h] = H;
    for (let i = 0; i < 64; i++) {
      const S1 = rotr(e, 6) ^ rotr(e, 11) ^ rotr(e, 25);
      const ch = (e & f) ^ (~e & g);
      const temp1 = (h + S1 + ch + K[i] + W[i]) >>> 0;
      const S0 = rotr(a, 2) ^ rotr(a, 13) ^ rotr(a, 22);
      const maj = (a & b) ^ (a & c) ^ (b & c);
      const temp2 = (S0 + maj) >>> 0;

      h = g;
      g = f;
      f = e;
      e = (d + temp1) >>> 0;
      d = c;
      c = b;
      b = a;
      a = (temp1 + temp2) >>> 0;
    }
    H[0] = (H[0] + a) >>> 0;
    H[1] = (H[1] + b) >>> 0;
    H[2] = (H[2] + c) >>> 0;
    H[3] = (H[3] + d) >>> 0;
    H[4] = (H[4] + e) >>> 0;
    H[5] = (H[5] + f) >>> 0;
    H[6] = (H[6] + g) >>> 0;
    H[7] = (H[7] + h) >>> 0;
  }

  const out = new Uint8Array(32);
  const outView = new DataView(out.buffer);
  for (let i = 0; i < 8; i++) outView.setUint32(i * 4, H[i], false);
  return out;
}

function hmacSha256(key: Uint8Array, message: Uint8Array): Uint8Array {
  const k = key.length > 64 ? sha256Bytes(key) : key;
  const oPad = new Uint8Array(64);
  const iPad = new Uint8Array(64);
  oPad.fill(0x5c);
  iPad.fill(0x36);
  for (let i = 0; i < k.length; i++) {
    oPad[i] ^= k[i];
    iPad[i] ^= k[i];
  }
  const inner = new Uint8Array(64 + message.length);
  inner.set(iPad);
  inner.set(message, 64);
  const innerHash = sha256Bytes(inner);
  const outer = new Uint8Array(64 + 32);
  outer.set(oPad);
  outer.set(innerHash, 64);
  return sha256Bytes(outer);
}

async function deriveSaltedHashHex(secret: string, saltHex: string): Promise<string> {
  const encoder = new TextEncoder();
  const secretBytes = encoder.encode(secret);
  const saltBytes = hexToBytes(saltHex);

  if (typeof globalThis !== 'undefined' && globalThis.crypto?.subtle) {
    try {
      const keyMaterial = await globalThis.crypto.subtle.importKey(
        'raw',
        secretBytes,
        'PBKDF2',
        false,
        ['deriveBits']
      );
      const derived = await globalThis.crypto.subtle.deriveBits(
        {
          name: 'PBKDF2',
          salt: saltBytes.buffer as ArrayBuffer,
          iterations: PBKDF2_ITERATIONS,
          hash: 'SHA-256',
        },
        keyMaterial,
        256
      );
      return bytesToHex(new Uint8Array(derived));
    } catch {
      // Fallback to synchronous PBKDF2 below if subtle fails in constrained context
    }
  }

  // Fallback iterated HMAC-SHA256 PBKDF2 (block 1)
  const block = new Uint8Array(saltBytes.length + 4);
  block.set(saltBytes);
  block[saltBytes.length + 3] = 1;
  let u = hmacSha256(secretBytes, block);
  const dk = new Uint8Array(u);
  const fallbackIters = 10_000;
  for (let i = 1; i < fallbackIters; i++) {
    u = hmacSha256(secretBytes, u);
    for (let j = 0; j < dk.length; j++) dk[j] ^= u[j];
  }
  return bytesToHex(dk);
}

export function generateOfflineRecoveryCode(): string {
  const chars = '23456789ABCDEFGHJKLMNPQRSTUVWXYZ';
  let code = '';
  for (let i = 0; i < 8; i++) {
    if (i === 4) code += '-';
    code += chars[Math.floor(Math.random() * chars.length)];
  }
  return code;
}

export async function createPinCredentialStore(
  pin: string,
  securityQuestionIndex: number,
  securityAnswer: string
): Promise<{ store: PinCredentialStore; recoveryCode: string }> {
  const cleanPin = pin.trim();
  const cleanAnswer = normalizeSecret(securityAnswer);
  if (cleanPin.length < 4) {
    throw new Error('PIN must be at least 4 digits');
  }
  if (cleanAnswer.length < 2) {
    throw new Error('Security answer must be at least 2 characters');
  }

  const recoveryCode = generateOfflineRecoveryCode();
  const saltHex = randomBytesHex(16);
  const answerSaltHex = randomBytesHex(16);
  const recoverySaltHex = randomBytesHex(16);

  const [pinHashHex, answerHashHex, recoveryHashHex] = await Promise.all([
    deriveSaltedHashHex(cleanPin, saltHex),
    deriveSaltedHashHex(cleanAnswer, answerSaltHex),
    deriveSaltedHashHex(normalizeSecret(recoveryCode), recoverySaltHex),
  ]);

  return {
    store: {
      saltHex,
      pinHashHex,
      securityQuestionIndex: Math.max(0, Math.min(2, securityQuestionIndex)),
      answerSaltHex,
      answerHashHex,
      recoverySaltHex,
      recoveryHashHex,
    },
    recoveryCode,
  };
}

export async function verifyManagementPin(
  store: PinCredentialStore | null,
  candidatePin: string
): Promise<boolean> {
  if (!store || !store.saltHex || !store.pinHashHex) return false;
  const cleanPin = candidatePin.trim();
  if (cleanPin.length < 4) return false;
  const actualHash = await deriveSaltedHashHex(cleanPin, store.saltHex);
  return constantTimeEquals(actualHash, store.pinHashHex);
}

export async function changeManagementPin(
  store: PinCredentialStore,
  currentPin: string,
  newPin: string
): Promise<PinCredentialStore | null> {
  const valid = await verifyManagementPin(store, currentPin);
  if (!valid) return null;
  const cleanNew = newPin.trim();
  if (cleanNew.length < 4) return null;
  const newSalt = randomBytesHex(16);
  const newHash = await deriveSaltedHashHex(cleanNew, newSalt);
  return {
    ...store,
    saltHex: newSalt,
    pinHashHex: newHash,
  };
}

export async function resetPinWithSecurityAnswer(
  store: PinCredentialStore,
  answer: string,
  newPin: string
): Promise<PinCredentialStore | null> {
  const cleanAnswer = normalizeSecret(answer);
  const cleanNew = newPin.trim();
  if (cleanAnswer.length < 2 || cleanNew.length < 4) return null;
  const ansHash = await deriveSaltedHashHex(cleanAnswer, store.answerSaltHex);
  if (!constantTimeEquals(ansHash, store.answerHashHex)) return null;
  const newSalt = randomBytesHex(16);
  const newHash = await deriveSaltedHashHex(cleanNew, newSalt);
  return {
    ...store,
    saltHex: newSalt,
    pinHashHex: newHash,
  };
}

export async function resetPinWithRecoveryCode(
  store: PinCredentialStore,
  recoveryCode: string,
  newPin: string
): Promise<PinCredentialStore | null> {
  const cleanCode = normalizeSecret(recoveryCode);
  const cleanNew = newPin.trim();
  if (cleanCode.length < 6 || cleanNew.length < 4) return null;
  const recHash = await deriveSaltedHashHex(cleanCode, store.recoverySaltHex);
  if (!constantTimeEquals(recHash, store.recoveryHashHex)) return null;
  const newSalt = randomBytesHex(16);
  const newHash = await deriveSaltedHashHex(cleanNew, newSalt);
  return {
    ...store,
    saltHex: newSalt,
    pinHashHex: newHash,
  };
}

export async function regenerateRecoveryCodeWithPin(
  store: PinCredentialStore,
  currentPin: string
): Promise<{ store: PinCredentialStore; recoveryCode: string } | null> {
  const valid = await verifyManagementPin(store, currentPin);
  if (!valid) return null;
  const recoveryCode = generateOfflineRecoveryCode();
  const recoverySaltHex = randomBytesHex(16);
  const recoveryHashHex = await deriveSaltedHashHex(
    normalizeSecret(recoveryCode),
    recoverySaltHex
  );
  return {
    store: {
      ...store,
      recoverySaltHex,
      recoveryHashHex,
    },
    recoveryCode,
  };
}
