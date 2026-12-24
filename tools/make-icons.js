/*
 * Generator ikon launcher (PNG) tanpa dependensi eksternal.
 * Menghasilkan:
 *   - ic_launcher.png            (legacy, latar penuh)
 *   - ic_launcher_round.png      (legacy, bulat)
 *   - ic_launcher_foreground.png (adaptive, transparan)
 */
const fs = require("fs");
const path = require("path");
const zlib = require("zlib");

const OUT = path.join(__dirname, "..", "app", "src", "main", "res");

function crc32(buf) {
  let c, crc = 0xffffffff;
  for (let i = 0; i < buf.length; i++) {
    c = (crc ^ buf[i]) & 0xff;
    for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    crc = (crc >>> 8) ^ c;
  }
  return (crc ^ 0xffffffff) >>> 0;
}

function chunk(type, data) {
  const len = Buffer.alloc(4);
  len.writeUInt32BE(data.length, 0);
  const typeBuf = Buffer.from(type, "ascii");
  const body = Buffer.concat([typeBuf, data]);
  const crc = Buffer.alloc(4);
  crc.writeUInt32BE(crc32(body), 0);
  return Buffer.concat([len, body, crc]);
}

function encodePNG(width, height, rgba) {
  const sig = Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]);
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(width, 0);
  ihdr.writeUInt32BE(height, 4);
  ihdr[8] = 8;   // bit depth
  ihdr[9] = 6;   // RGBA
  ihdr[10] = 0;  // deflate
  ihdr[11] = 0;  // filter
  ihdr[12] = 0;  // no interlace
  const stride = width * 4;
  const raw = Buffer.alloc((stride + 1) * height);
  for (let y = 0; y < height; y++) {
    raw[y * (stride + 1)] = 0;
    rgba.copy(raw, y * (stride + 1) + 1, y * stride, y * stride + stride);
  }
  const idat = zlib.deflateSync(raw, { level: 9 });
  return Buffer.concat([sig, chunk("IHDR", ihdr), chunk("IDAT", idat), chunk("IEND", Buffer.alloc(0))]);
}

/* ---------- gambar (supersample 4x) ---------- */

const SS = 4;
const INK = [0x1c, 0x19, 0x17];
const GOLD = [0xe9, 0xb9, 0x49];

function insideRoundedRect(x, y, w, h, r) {
  const cx = Math.min(Math.max(x, r), w - r);
  const cy = Math.min(Math.max(y, r), h - r);
  const dx = x - cx, dy = y - cy;
  return dx * dx + dy * dy <= r * r;
}

function insideCircle(x, y, cx, cy, r) {
  const dx = x - cx, dy = y - cy;
  return dx * dx + dy * dy <= r * r;
}

function starPolygon(cx, cy, rOuter, rInner, points, rot) {
  const pts = [];
  for (let i = 0; i < points * 2; i++) {
    const r = i % 2 === 0 ? rOuter : rInner;
    const a = rot + (i * Math.PI) / points;
    pts.push([cx + r * Math.sin(a), cy - r * Math.cos(a)]);
  }
  return pts;
}

function insidePolygon(x, y, poly) {
  let inside = false;
  for (let i = 0, j = poly.length - 1; i < poly.length; j = i++) {
    const xi = poly[i][0], yi = poly[i][1];
    const xj = poly[j][0], yj = poly[j][1];
    if (yi > y !== yj > y && x < ((xj - xi) * (y - yi)) / (yj - yi) + xi) inside = !inside;
  }
  return inside;
}

// mode: "square" (latar penuh), "round" (latar bulat), "fg" (transparan)
function render(size, mode) {
  const W = size * SS;
  const acc = new Float32Array(W * W * 4);

  const fg = mode === "fg";
  // untuk adaptive icon, gambar dipusatkan (safe zone 66%); untuk legacy sedikit ke kiri
  const shift = fg ? 0.0 : -0.02 * W;
  const outerCx = 0.47 * W + shift, outerCy = 0.52 * W, outerR = 0.27 * W;
  const cutCx = 0.605 * W + shift, cutCy = 0.445 * W, cutR = 0.232 * W;
  const star = starPolygon(0.71 * W + shift, 0.30 * W, 0.07 * W, 0.029 * W, 5, 0);
  const bgR = 0.22 * W;

  for (let y = 0; y < W; y++) {
    for (let x = 0; x < W; x++) {
      const px = x + 0.5, py = y + 0.5;
      const i = (y * W + x) * 4;

      let r = 0, g = 0, b = 0, a = 0;

      if (mode === "square" || mode === "round") {
        const inBg = mode === "round"
          ? insideCircle(px, py, W / 2, W / 2, W / 2 - 1)
          : insideRoundedRect(px, py, W, W, bgR);
        if (inBg) {
          // gradien halus dari #262220 ke #14110F
          const t = py / W;
          r = Math.round(0x26 + (0x14 - 0x26) * t);
          g = Math.round(0x22 + (0x11 - 0x22) * t);
          b = Math.round(0x20 + (0x0f - 0x20) * t);
          a = 255;
        }
      }

      const inMoon = insideCircle(px, py, outerCx, outerCy, outerR) &&
        !insideCircle(px, py, cutCx, cutCy, cutR);
      const inStar = insidePolygon(px, py, star);

      if (inMoon || inStar) {
        r = GOLD[0]; g = GOLD[1]; b = GOLD[2]; a = 255;
      }

      acc[i] = r; acc[i + 1] = g; acc[i + 2] = b; acc[i + 3] = a;
    }
  }

  // downsample
  const out = Buffer.alloc(size * size * 4);
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      let r = 0, g = 0, b = 0, a = 0;
      for (let sy = 0; sy < SS; sy++) {
        for (let sx = 0; sx < SS; sx++) {
          const i = ((y * SS + sy) * W + (x * SS + sx)) * 4;
          const al = acc[i + 3] / 255;
          r += acc[i] * al;
          g += acc[i + 1] * al;
          b += acc[i + 2] * al;
          a += acc[i + 3];
        }
      }
      const n = SS * SS;
      const aa = a / n;
      const o = (y * size + x) * 4;
      const wsum = a / 255;
      out[o] = wsum > 0 ? Math.round(r / wsum) : 0;
      out[o + 1] = wsum > 0 ? Math.round(g / wsum) : 0;
      out[o + 2] = wsum > 0 ? Math.round(b / wsum) : 0;
      out[o + 3] = Math.round(aa);
    }
  }
  return encodePNG(size, size, out);
}

const DENSITIES = {
  "mipmap-mdpi": { launcher: 48, fg: 108 },
  "mipmap-hdpi": { launcher: 72, fg: 162 },
  "mipmap-xhdpi": { launcher: 96, fg: 216 },
  "mipmap-xxhdpi": { launcher: 144, fg: 324 },
  "mipmap-xxxhdpi": { launcher: 192, fg: 432 },
};

for (const [dir, cfg] of Object.entries(DENSITIES)) {
  const full = path.join(OUT, dir);
  fs.mkdirSync(full, { recursive: true });
  fs.writeFileSync(path.join(full, "ic_launcher.png"), render(cfg.launcher, "square"));
  fs.writeFileSync(path.join(full, "ic_launcher_round.png"), render(cfg.launcher, "round"));
  fs.writeFileSync(path.join(full, "ic_launcher_foreground.png"), render(cfg.fg, "fg"));
  console.log(dir, "ok");
}
console.log("Ikon selesai dibuat.");
