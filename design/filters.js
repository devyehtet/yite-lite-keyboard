// Yite Lite Filter Studio: colour looks, festival frames and Myanmar face stickers. Needs TG (thingyan.js) and FV (festivals.js).
const FL = (() => {
  // ---- colour looks as 4x5 matrices (same maths as Android ColorMatrix) ----
  const I = () => [1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 1, 0];
  function cat(a, b) { // result = b · a (apply a first, then b)
    const o = new Array(20);
    for (let r = 0; r < 4; r++) for (let c = 0; c < 5; c++) {
      let v = c == 4 ? b[r * 5 + 4] : 0;
      for (let k = 0; k < 4; k++) v += b[r * 5 + k] * a[k * 5 + c];
      o[r * 5 + c] = v;
    }
    return o;
  }
  function sat(s) { const m = I(), R = .213 * (1 - s), G = .715 * (1 - s), B = .072 * (1 - s);
    [[R + s, G, B], [R, G + s, B], [R, G, B + s]].forEach((row, i) => { m[i * 5] = row[0]; m[i * 5 + 1] = row[1]; m[i * 5 + 2] = row[2]; }); return m; }
  function scale(r, g, b) { const m = I(); m[0] = r; m[6] = g; m[12] = b; return m; }
  function offset(r, g, b) { const m = I(); m[4] = r; m[9] = g; m[14] = b; return m; }
  function contrast(k) { const m = scale(k, k, k), o = 128 * (1 - k); m[4] = o; m[9] = o; m[14] = o; return m; }
  const chain = (...ms) => ms.reduce((a, b) => cat(a, b), I());

  const looks = [
    { id: 'none', name: 'မူရင်း', m: null },
    { id: 'fresh', name: 'ရေကြည်', m: chain(sat(1.2), contrast(1.05), scale(.95, 1.04, 1.15), offset(-4, 6, 16)) },
    { id: 'gold', name: 'ပုဂံရွှေ', m: chain(sat(1.1), scale(1.12, 1, .82), offset(10, 4, -6)) },
    { id: 'padauk', name: 'ပိတောက်', m: chain(sat(1.25), scale(1.08, 1.06, .8), offset(6, 8, -10)) },
    { id: 'film', name: 'ရုပ်ရှင်ဟောင်း', m: chain(sat(.6), contrast(.85), scale(1.08, 1, .88), offset(18, 12, 6)) },
    { id: 'night', name: 'ညမီး', m: chain(sat(1.1), contrast(1.2), scale(.85, .95, 1.2), offset(-10, -4, 14)) },
    { id: 'bw', name: 'အဖြူအမဲ', m: chain(sat(0), contrast(1.15)) },
  ];
  function applyLook(src, look) { // returns a canvas with the look baked in
    const out = document.createElement('canvas'); out.width = src.width; out.height = src.height;
    const c = out.getContext('2d'); c.drawImage(src, 0, 0);
    if (!look.m) return out;
    const d = c.getImageData(0, 0, out.width, out.height), p = d.data, m = look.m;
    for (let i = 0; i < p.length; i += 4) {
      const r = p[i], g = p[i + 1], b = p[i + 2];
      p[i] = m[0] * r + m[1] * g + m[2] * b + m[4];
      p[i + 1] = m[5] * r + m[6] * g + m[7] * b + m[9];
      p[i + 2] = m[10] * r + m[11] * g + m[12] * b + m[14];
    }
    c.putImageData(d, 0, 0); return out;
  }

  // ---- festival frames ----
  const FR = {
    thingyan: { kind: 'thingyan', corner: 'padauk', row: 'water_pot', band: ['#0277BD', '#29B6F6'] },
    tazaungdaing: { kind: 'rise', corner: 'fire_balloon', row: 'star_lantern', band: ['#311B92', '#7E57C2'] },
    thadingyut: { kind: 'lights', corner: 'lantern', row: 'oil_lamp', band: ['#BF360C', '#FFA000'] },
    kason: { kind: 'leaves', corner: 'bodhi_leaf', row: 'water_pot', band: ['#1B5E20', '#66BB6A'] },
    waso: { kind: 'rain', corner: 'waso_flower', row: 'robe', band: ['#E65100', '#FFB300'] },
    htamane: { kind: 'sparks', corner: 'htamane', row: 'htamane', band: ['#4E342E', '#A1887F'] },
  };
  function em(c, key, x, y, s, rot) {
    c.save(); c.translate(x, y); if (rot) c.rotate(rot); c.translate(-s / 2, -s / 2);
    if (key == 'padauk') TG.padaukCluster(c, s / 2, s / 2, s * .42, 5); else FV.emoji[key](c, s);
    c.restore();
  }
  const ease = x => 1 - Math.pow(1 - Math.min(1, Math.max(0, x)), 3);
  function frame(c, festId, w, h, t, greet, tag) {
    const f = FR[festId]; if (!f) return;
    const u = w / 360;
    FV.particles(c, f.kind == 'thingyan' ? 'thingyan' : f.kind, w, h, t);
    if (f.kind == 'thingyan') { const r = (s => () => (s = (s * 1664525 + 1013904223) >>> 0) / 4294967296)(3);
      for (let i = 0; i < 16; i++) { const x = r() * w, sp = .1 + r() * .1, y = ((r() * h + t * sp * h) % (h * 1.1)) - h * .05; TG.drop(c, x, y, (2.5 + i % 4) * u, 'rgba(225,245,255,.85)'); } }
    // corners swing a little
    const sw = Math.sin(t * 2) * .08, cs = 92 * u;
    em(c, f.corner, cs * .5, cs * .5, cs, -.2 + sw);
    em(c, f.corner, w - cs * .5, cs * .5, cs, .2 - sw);
    // ribbon slides up from the bottom
    const k = ease((t - .3) / .7), bh = 108 * u, by = h - bh * k;
    const g = c.createLinearGradient(0, by, w, by); g.addColorStop(0, f.band[0]); g.addColorStop(1, f.band[1]);
    c.globalAlpha = .92; c.fillStyle = g; c.fillRect(0, by, w, bh + 2); c.globalAlpha = 1;
    for (let i = 0; i < 5; i++) em(c, f.row, w * (i + .5) / 5, by - 6 * u + Math.sin(t * 3 + i) * 3 * u, 40 * u, 0);
    c.fillStyle = '#fff'; c.textAlign = 'center'; c.textBaseline = 'middle';
    c.font = `700 ${21 * u}px Padauk, "Noto Sans Myanmar", sans-serif`; c.fillText(greet, w / 2, by + bh * .46, w * .9);
    c.font = `600 ${13 * u}px system-ui, sans-serif`; c.globalAlpha = .9; c.fillText(tag + '  #YiteLiteFilter', w / 2, by + bh * .78, w * .9); c.globalAlpha = 1;
  }

  // ---- face stickers; anchor = the two eyes in image space ----
  function local(c, a, fn) {
    const dx = a.rx - a.lx, dy = a.ry - a.ly, d = Math.hypot(dx, dy) * (a.s || 1);
    c.save(); c.translate((a.lx + a.rx) / 2, (a.ly + a.ry) / 2); c.rotate(Math.atan2(dy, dx)); fn(d); c.restore();
  }
  function thanakaPatch(c, x, y, r, flip) {
    const g = c.createRadialGradient(x, y, r * .2, x, y, r);
    g.addColorStop(0, 'rgba(244,226,170,.78)'); g.addColorStop(.75, 'rgba(240,218,155,.6)'); g.addColorStop(1, 'rgba(240,218,155,0)');
    c.fillStyle = g; c.beginPath(); c.ellipse(x, y, r, r * .85, 0, 0, 7); c.fill();
    // leaf pattern drawn with a fingertip, the classic Myanmar look
    c.save(); c.translate(x, y); c.scale(flip, 1); c.rotate(-.5);
    c.strokeStyle = 'rgba(205,170,95,.75)'; c.lineWidth = r * .07; c.lineCap = 'round';
    c.beginPath(); c.moveTo(0, r * .55); c.quadraticCurveTo(r * .45, 0, 0, -r * .6); c.quadraticCurveTo(-r * .45, 0, 0, r * .55); c.stroke();
    c.beginPath(); c.moveTo(0, r * .55); c.lineTo(0, -r * .45);
    for (let i = 0; i < 3; i++) { const yy = r * (.25 - i * .25); c.moveTo(0, yy); c.lineTo(r * .22, yy - r * .14); c.moveTo(0, yy); c.lineTo(-r * .22, yy - r * .14); }
    c.stroke(); c.restore();
  }
  const stickers = [
    { id: 'thanaka', name: 'သနပ်ခါး', draw: (c, d) => { thanakaPatch(c, -.78 * d, .78 * d, .42 * d, -1); thanakaPatch(c, .78 * d, .78 * d, .42 * d, 1); } },
    { id: 'padauk', name: 'ပိတောက်ပန်း', draw: (c, d) => { TG.padaukCluster(c, 1.3 * d, -1.05 * d, .55 * d, 11); } },
    { id: 'glasses', name: 'နေကာမျက်မှန်', draw: (c, d) => {
      const lw = .82 * d, lh = .58 * d;
      [-1, 1].forEach(s => { const x = s * .52 * d;
        const g = c.createLinearGradient(0, -lh / 2, 0, lh / 2); g.addColorStop(0, 'rgba(20,40,70,.92)'); g.addColorStop(1, 'rgba(0,140,200,.82)');
        c.fillStyle = g; c.beginPath(); c.roundRect(x - lw / 2, -lh / 2, lw, lh, lh * .45); c.fill();
        c.strokeStyle = '#FFC400'; c.lineWidth = .06 * d; c.stroke();
        c.fillStyle = 'rgba(255,255,255,.55)'; c.beginPath(); c.ellipse(x - lw * .2, -lh * .18, lw * .12, lh * .1, -.4, 0, 7); c.fill();
        TG.drop(c, x + lw * .22, lh * .1, .06 * d, 'rgba(255,255,255,.8)'); });
      c.strokeStyle = '#FFC400'; c.lineWidth = .07 * d; c.beginPath(); c.moveTo(-.12 * d, -.08 * d); c.quadraticCurveTo(0, -.18 * d, .12 * d, -.08 * d); c.stroke();
      c.beginPath(); c.moveTo(-.93 * d, -.1 * d); c.lineTo(-1.15 * d, -.16 * d); c.moveTo(.93 * d, -.1 * d); c.lineTo(1.15 * d, -.16 * d); c.stroke(); } },
    { id: 'gaung', name: 'ခေါင်းပေါင်း', draw: (c, d) => {
      const w = 2.5 * d, y = -1.5 * d, h = .78 * d;
      const g = c.createLinearGradient(0, y - h / 2, 0, y + h / 2); g.addColorStop(0, '#F8BBD0'); g.addColorStop(1, '#EC407A');
      c.fillStyle = g; c.beginPath(); c.ellipse(0, y, w / 2, h / 2, 0, Math.PI, 0); c.lineTo(w / 2, y + h * .25); c.quadraticCurveTo(0, y + h * .55, -w / 2, y + h * .25); c.closePath(); c.fill();
      c.strokeStyle = 'rgba(255,255,255,.6)'; c.lineWidth = .05 * d;
      for (let i = -2; i <= 2; i++) { c.beginPath(); c.moveTo(i * w * .16 - w * .08, y - h * .42); c.quadraticCurveTo(i * w * .16, y, i * w * .16 + w * .06, y + h * .35); c.stroke(); }
      // the side knot and flap (gaung baung's ear)
      c.fillStyle = '#D81B60'; c.beginPath(); c.ellipse(w * .44, y - h * .05, .2 * d, .16 * d, 0, 0, 7); c.fill();
      c.fillStyle = '#F48FB1'; c.beginPath(); c.moveTo(w * .46, y - h * .1); c.quadraticCurveTo(w * .7, y - h * .9, w * .62, y - h * 1.1); c.quadraticCurveTo(w * .5, y - h * .6, w * .4, y - h * .2); c.fill(); } },
  ];
  function drawStickers(c, anchors, ids) {
    anchors.forEach(a => local(c, a, d => stickers.forEach(s => { if (ids.has(s.id)) s.draw(c, d); })));
  }

  // ---- whole frame: photo (cover-fit, slow zoom) + stickers + frame ----
  function render(c, st, w, h, t) {
    const img = st.photo, z = 1 + .07 * Math.min(1, t / 6), k = Math.max(w / img.width, h / img.height) * z;
    const dx = (w - img.width * k) / 2 + Math.sin(t * .5) * 4 * (w / 360), dy = (h - img.height * k) / 2;
    c.fillStyle = '#000'; c.fillRect(0, 0, w, h);
    c.save(); c.translate(dx, dy); c.scale(k, k); c.drawImage(img, 0, 0); drawStickers(c, st.anchors, st.stickers); c.restore();
    frame(c, st.fest, w, h, t, st.greet, st.tag);
  }

  // ---- built-in sample portrait so the preview works with no upload ----
  function samplePhoto(W, H) {
    const cv = document.createElement('canvas'); cv.width = W; cv.height = H; const c = cv.getContext('2d');
    TG.scene(c, W, H);
    c.fillStyle = 'rgba(255,255,255,.12)'; c.fillRect(0, 0, W, H);
    const cx = W * .5, cy = H * .44, r = W * .2;
    c.fillStyle = '#1B1B1B'; c.beginPath(); c.ellipse(cx, cy - r * .15, r * 1.2, r * 1.3, 0, 0, 7); c.fill(); // hair
    c.fillStyle = '#FFB74D'; c.beginPath(); c.moveTo(cx - r * 1.6, H); c.quadraticCurveTo(cx - r * 1.5, cy + r * 1.5, cx, cy + r * 1.45); c.quadraticCurveTo(cx + r * 1.5, cy + r * 1.5, cx + r * 1.6, H); c.fill(); // blouse
    c.fillStyle = '#C98B5E'; c.fillRect(cx - r * .3, cy + r * .8, r * .6, r * .7);
    c.fillStyle = '#D9A074'; c.beginPath(); c.ellipse(cx, cy + r * .1, r * .9, r * 1.08, 0, 0, 7); c.fill(); // face
    c.fillStyle = '#1B1B1B'; c.beginPath(); c.ellipse(cx, cy - r * .8, r * .95, r * .45, 0, Math.PI, 0); c.fill(); // fringe
    const ey = cy - r * .05, ex = r * .36;
    [-1, 1].forEach(s => { c.fillStyle = '#fff'; c.beginPath(); c.ellipse(cx + s * ex, ey, r * .16, r * .1, 0, 0, 7); c.fill();
      c.fillStyle = '#2B1A10'; c.beginPath(); c.arc(cx + s * ex, ey, r * .08, 0, 7); c.fill();
      c.strokeStyle = '#2B1A10'; c.lineWidth = r * .04; c.beginPath(); c.moveTo(cx + s * ex - r * .17, ey - r * .2); c.quadraticCurveTo(cx + s * ex, ey - r * .28, cx + s * ex + r * .17, ey - r * .2); c.stroke(); });
    c.strokeStyle = '#B5704A'; c.lineWidth = r * .05; c.beginPath(); c.moveTo(cx, ey + r * .1); c.lineTo(cx - r * .06, ey + r * .38); c.lineTo(cx + r * .04, ey + r * .4); c.stroke();
    c.fillStyle = '#C2185B'; c.beginPath(); c.moveTo(cx - r * .25, cy + r * .58); c.quadraticCurveTo(cx, cy + r * .82, cx + r * .25, cy + r * .58); c.quadraticCurveTo(cx, cy + r * .66, cx - r * .25, cy + r * .58); c.fill();
    return { canvas: cv, anchors: [{ lx: cx - ex, ly: ey, rx: cx + ex, ry: ey, s: 1 }] };
  }

  return { looks, applyLook, frame, stickers, drawStickers, render, samplePhoto, FR };
})();
