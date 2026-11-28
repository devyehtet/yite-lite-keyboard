// Myanmar festival scenes, emoji and card particles (requires scenes.js for Scenes.stupa).
const FV = (() => {
  const R = s => { let x = s >>> 0 || 1; return () => { x = (x * 1664525 + 1013904223) >>> 0; return x / 4294967296; }; };
  const circ = (c, x, y, r, f) => { c.fillStyle = f; c.beginPath(); c.arc(x, y, r, 0, 7); c.fill(); };
  const vg = (c, y0, y1, cols) => { const g = c.createLinearGradient(0, y0, 0, y1); cols.forEach((k, i) => g.addColorStop(i / (cols.length - 1), k)); return g; };
  function glow(c, x, y, r, rgb, a) { const g = c.createRadialGradient(x, y, 0, x, y, r); g.addColorStop(0, `rgba(${rgb},${a})`); g.addColorStop(1, `rgba(${rgb},0)`); c.fillStyle = g; c.beginPath(); c.arc(x, y, r, 0, 7); c.fill(); }
  function stars(c, w, h, n, seed) { const r = R(seed); for (let i = 0; i < n; i++) circ(c, r() * w, r() * h, (r() * 1.2 + .3) * w / 360, `rgba(255,255,255,${.3 + r() * .7})`); }
  function moon(c, x, y, r) { glow(c, x, y, r * 3, '255,240,200', .5); circ(c, x, y, r, '#FFF6D8'); c.fillStyle = 'rgba(220,200,150,.35)'; [[-.3, -.2, .18], [.25, .15, .14], [-.05, .35, .1]].forEach(([dx, dy, rr]) => { c.beginPath(); c.arc(x + dx * r, y + dy * r, rr * r, 0, 7); c.fill(); }); }

  // --- props ---
  function oilLamp(c, x, y, s) { // ဆီမီး: clay dish with flame
    glow(c, x, y - s * .9, s * 2.2, '255,190,80', .55);
    c.fillStyle = '#8D4A26'; c.beginPath(); c.ellipse(x, y, s, s * .38, 0, 0, Math.PI); c.fill();
    c.fillStyle = '#B5652F'; c.beginPath(); c.ellipse(x, y, s, s * .22, 0, 0, 7); c.fill();
    c.fillStyle = '#FFD54F'; c.beginPath(); c.moveTo(x, y - s * 1.3); c.quadraticCurveTo(x + s * .35, y - s * .5, x, y - s * .1); c.quadraticCurveTo(x - s * .35, y - s * .5, x, y - s * 1.3); c.fill();
    c.fillStyle = '#FFF8E1'; c.beginPath(); c.ellipse(x, y - s * .45, s * .1, s * .25, 0, 0, 7); c.fill();
  }
  function lantern(c, x, y, s, col) { // hanging paper lantern
    c.strokeStyle = 'rgba(60,40,20,.7)'; c.lineWidth = s * .05; c.beginPath(); c.moveTo(x, y - s * 1.6); c.lineTo(x, y - s * .8); c.stroke();
    glow(c, x, y, s * 2, '255,170,60', .5);
    c.fillStyle = col; c.beginPath(); c.ellipse(x, y, s * .75, s * .9, 0, 0, 7); c.fill();
    c.strokeStyle = 'rgba(120,30,0,.35)'; c.lineWidth = s * .05; for (let i = -1; i <= 1; i++) { c.beginPath(); c.ellipse(x, y, s * .75 * Math.abs(i * .55 + (i ? 0 : .01)), s * .9, 0, 0, 7); c.stroke(); }
    c.fillStyle = '#5D2E0B'; c.fillRect(x - s * .35, y - s * .98, s * .7, s * .16); c.fillRect(x - s * .35, y + s * .82, s * .7, s * .16);
    c.strokeStyle = '#FFC400'; c.lineWidth = s * .06; c.beginPath(); c.moveTo(x, y + s); c.lineTo(x, y + s * 1.5); c.stroke();
  }
  function starLantern(c, x, y, s, col) { // ကြယ်မီးအိမ်
    glow(c, x, y, s * 2.2, '255,200,90', .5);
    c.fillStyle = col; c.beginPath(); for (let i = 0; i < 10; i++) { const r = i % 2 ? s * .45 : s, a = Math.PI * i / 5 - Math.PI / 2; c.lineTo(x + Math.cos(a) * r, y + Math.sin(a) * r); } c.closePath(); c.fill();
    c.fillStyle = 'rgba(255,250,220,.75)'; c.beginPath(); c.arc(x, y, s * .3, 0, 7); c.fill();
  }
  function fireBalloon(c, x, y, s, col, col2) { // မီးပုံးပျံ: tall paper balloon with burner glow
    glow(c, x, y + s * .2, s * 2.2, '255,160,60', .55);
    c.fillStyle = col; c.beginPath(); c.moveTo(x - s * .4, y + s * 1.1); c.bezierCurveTo(x - s * .9, y + s * .3, x - s * .85, y - s * 1.2, x, y - s * 1.25); c.bezierCurveTo(x + s * .85, y - s * 1.2, x + s * .9, y + s * .3, x + s * .4, y + s * 1.1); c.closePath(); c.fill();
    c.save(); c.clip(); c.fillStyle = col2; for (let i = 0; i < 4; i++) c.fillRect(x - s, y - s * .9 + i * s * .55, s * 2, s * .14); c.restore();
    c.fillStyle = 'rgba(255,240,180,.55)'; c.beginPath(); c.ellipse(x - s * .25, y - s * .4, s * .15, s * .5, -.2, 0, 7); c.fill();
    circ(c, x, y + s * 1.2, s * .18, '#FFF3B0'); glow(c, x, y + s * 1.2, s * .5, '255,220,120', .9);
  }
  function bodhiLeaf(c, x, y, s, rot, col) {
    c.save(); c.translate(x, y); c.rotate(rot); c.fillStyle = col;
    c.beginPath(); c.moveTo(0, s * .9); c.bezierCurveTo(-s * 1.1, s * .2, -s * .7, -s * .9, 0, -s * .6); c.bezierCurveTo(s * .7, -s * .9, s * 1.1, s * .2, 0, s * .9); c.quadraticCurveTo(s * .05, s * 1.4, s * .1, s * 1.9); c.quadraticCurveTo(-s * .05, s * 1.3, 0, s * .9); c.fill();
    c.strokeStyle = 'rgba(255,255,255,.35)'; c.lineWidth = s * .06; c.beginPath(); c.moveTo(0, s * .85); c.lineTo(0, -s * .5); c.stroke(); c.restore();
  }
  function waterPot(c, x, y, s) { // clay water pot (ရေအိုး)
    c.fillStyle = '#A0522D'; c.beginPath(); c.ellipse(x, y, s, s * .85, 0, 0, 7); c.fill();
    c.fillStyle = '#8B4513'; c.fillRect(x - s * .45, y - s * 1.05, s * .9, s * .3);
    c.fillStyle = '#C46A3A'; c.beginPath(); c.ellipse(x, y - s * 1.05, s * .5, s * .12, 0, 0, 7); c.fill();
    c.fillStyle = 'rgba(255,220,180,.35)'; c.beginPath(); c.ellipse(x - s * .4, y - s * .2, s * .15, s * .45, .3, 0, 7); c.fill();
    c.strokeStyle = '#FFD54F'; c.lineWidth = s * .06; c.beginPath(); c.ellipse(x, y - s * .1, s * .92, s * .2, 0, 0, Math.PI); c.stroke();
  }
  function wasoFlower(c, x, y, s, seed) { // small white-yellow Waso flowers on a sprig
    const r = R(seed); c.strokeStyle = '#4E7D2E'; c.lineWidth = s * .08; c.beginPath(); c.moveTo(x, y + s * 1.2); c.quadraticCurveTo(x + s * .2, y, x, y - s * .6); c.stroke();
    for (let i = 0; i < 14; i++) { const fx = x + (r() - .5) * s * 1.4, fy = y - s * .5 + (r() - .5) * s * 1.1, fr = s * (.12 + r() * .06);
      c.fillStyle = r() < .6 ? '#FFFDF2' : '#FFE27A'; for (let k = 0; k < 5; k++) { c.beginPath(); c.arc(fx + Math.cos(k * 1.256) * fr * .6, fy + Math.sin(k * 1.256) * fr * .6, fr * .5, 0, 7); c.fill(); } circ(c, fx, fy, fr * .25, '#F2A900'); }
  }
  function robeTray(c, x, y, s) { // folded saffron robe on a tray (ဝါဆိုသင်္ကန်း)
    c.fillStyle = '#B8860B'; c.beginPath(); c.ellipse(x, y + s * .3, s * 1.2, s * .25, 0, 0, 7); c.fill();
    c.fillStyle = '#8B6508'; c.fillRect(x - s * .25, y + s * .3, s * .5, s * .5); c.beginPath(); c.ellipse(x, y + s * .8, s * .6, s * .12, 0, 0, 7); c.fill();
    const cols = ['#E8892B', '#D9731F', '#F09A3E'];
    for (let i = 0; i < 3; i++) { c.fillStyle = cols[i]; c.beginPath(); c.roundRect(x - s * .85 + i * s * .05, y - s * (.05 + i * .28), s * 1.7 - i * s * .1, s * .3, s * .08); c.fill(); }
    c.fillStyle = '#FFD54F'; c.fillRect(x - s * .08, y - s * .7, s * .16, s * .95);
  }
  function htamaneWok(c, x, y, s) { // big wok of sticky rice with two paddles
    glow(c, x, y + s * .5, s * 1.6, '255,120,30', .6);
    for (let i = -2; i <= 2; i++) { c.fillStyle = i % 2 ? '#FF7A1A' : '#FFC14D'; c.beginPath(); c.moveTo(x + i * s * .3 - s * .15, y + s * .7); c.quadraticCurveTo(x + i * s * .3, y + s * .2, x + i * s * .3 + s * .15, y + s * .7); c.fill(); }
    c.fillStyle = '#3B3B3B'; c.beginPath(); c.moveTo(x - s * 1.2, y); c.quadraticCurveTo(x, y + s * .9, x + s * 1.2, y); c.closePath(); c.fill();
    c.fillStyle = '#C9A15A'; c.beginPath(); c.ellipse(x, y, s * 1.15, s * .25, 0, 0, 7); c.fill();
    const r = R(3); for (let i = 0; i < 26; i++) circ(c, x + (r() - .5) * s * 2, y + (r() - .5) * s * .35, s * .03, r() < .5 ? '#FFF8E1' : '#5D4037');
    c.strokeStyle = '#7B4A1E'; c.lineWidth = s * .14; c.lineCap = 'round';
    c.beginPath(); c.moveTo(x - s * .3, y + s * .05); c.lineTo(x - s * .9, y - s * 1.3); c.stroke();
    c.beginPath(); c.moveTo(x + s * .3, y + s * .05); c.lineTo(x + s * .9, y - s * 1.3); c.stroke();
    c.fillStyle = '#7B4A1E'; c.beginPath(); c.ellipse(x - s * .25, y, s * .14, s * .2, .5, 0, 7); c.fill(); c.beginPath(); c.ellipse(x + s * .25, y, s * .14, s * .2, -.5, 0, 7); c.fill();
  }
  function pagodaLit(c, x, by, h) { // pagoda outlined with light bulbs
    Scenes.stupa(c, x, by, h, '#3A2A6E');
    c.fillStyle = '#FFE08A'; const W = h * .62;
    for (let i = 0; i <= 16; i++) { const t = i / 16; circ(c, x - W * .33 + W * .66 * t, by - h * .17, h * .008, '#FFE08A'); }
    for (let i = 0; i <= 18; i++) { const t = i / 18; const yy = by - h * .17 - t * h * .73, ww = W * .33 * (1 - t) ** 1.4; circ(c, x - ww, yy, h * .008, '#FFE08A'); circ(c, x + ww, yy, h * .008, '#FFE08A'); }
    glow(c, x, by - h * .45, h * .5, '255,210,120', .3);
  }
  function bodhiTree(c, x, by, h) {
    c.fillStyle = '#5D4037'; c.beginPath(); c.moveTo(x - h * .08, by); c.quadraticCurveTo(x - h * .04, by - h * .3, x - h * .03, by - h * .45); c.lineTo(x + h * .03, by - h * .45); c.quadraticCurveTo(x + h * .04, by - h * .3, x + h * .08, by); c.fill();
    const r = R(14); for (let i = 0; i < 120; i++) { const a = r() * 6.28, d = Math.sqrt(r()) * h * .38; bodhiLeaf(c, x + Math.cos(a) * d * 1.2, by - h * .62 + Math.sin(a) * d * .7, h * .035, r() * 6.28, r() < .5 ? '#2E7D32' : (r() < .5 ? '#43A047' : '#66BB6A')); }
  }

  // --- scenes ---
  const scenes = {
    thadingyut(c, w, h) { const u = w / 360;
      c.fillStyle = vg(c, 0, h, ['#0B0D2E', '#2A1B5C', '#5B2A6E', '#1A1033']); c.fillRect(0, 0, w, h); stars(c, w, h * .5, 90, 3); moon(c, w * .78, h * .14, 24 * u);
      c.strokeStyle = 'rgba(255,220,150,.6)'; c.lineWidth = 1.2 * u; [[.2, .07], [.28, .1]].forEach(([y0, sag]) => { c.beginPath(); c.moveTo(0, h * y0); c.quadraticCurveTo(w / 2, h * (y0 + sag), w, h * y0); c.stroke(); });
      const cols = ['#E53935', '#FFB300', '#EC407A', '#FB8C00', '#8E24AA', '#43A047'];
      for (let i = 0; i < 7; i++) { const t = (i + .5) / 7, yy = h * (.2 + .07 * 4 * t * (1 - t) * 1) + 16 * u; i % 2 ? starLantern(c, w * t, yy + 10 * u, 13 * u, cols[i % 6]) : lantern(c, w * t, yy + 14 * u, 12 * u, cols[i % 6]); }
      pagodaLit(c, w * .5, h * .7, h * .36);
      c.fillStyle = '#140D2A'; for (let i = 0; i < 6; i++) { const bx = i * w / 5 - 20 * u, bw = 70 * u, bh = h * (.08 + (i % 3) * .02); c.fillRect(bx, h * .74 - bh, bw, bh); c.beginPath(); c.moveTo(bx - 6 * u, h * .74 - bh); c.lineTo(bx + bw / 2, h * .74 - bh - 26 * u); c.lineTo(bx + bw + 6 * u, h * .74 - bh); c.fill();
        for (let k = 0; k < 4; k++) c.fillStyle = 'rgba(255,200,100,.9)', c.fillRect(bx + 10 * u + k * 15 * u, h * .74 - bh + 12 * u, 6 * u, 8 * u); c.fillStyle = '#140D2A'; }
      c.fillStyle = vg(c, h * .74, h, ['#2B1A44', '#120A24']); c.fillRect(0, h * .74, w, h * .26);
      for (let row = 0; row < 4; row++) for (let i = 0; i < 9; i++) oilLamp(c, w * (i + .5 + (row % 2) * .5) / 9, h * (.79 + row * .055), (7 + row * 1.6) * u);
    },
    tazaungdaing(c, w, h) { const u = w / 360;
      c.fillStyle = vg(c, 0, h, ['#060A24', '#141A4A', '#3B2160', '#6E2C4F']); c.fillRect(0, 0, w, h); stars(c, w, h * .6, 110, 9); moon(c, w * .2, h * .12, 22 * u);
      const r = R(6), cols = [['#E53935', '#FFCA28'], ['#FB8C00', '#FFF59D'], ['#D81B60', '#FFD54F'], ['#FFB300', '#E65100'], ['#C62828', '#FFE082']];
      for (let i = 0; i < 9; i++) { const s = (6 + r() * 16) * u, cc = cols[i % 5]; fireBalloon(c, w * (.08 + r() * .84), h * (.1 + r() * .45), s, cc[0], cc[1]); }
      fireBalloon(c, w * .55, h * .42, 40 * u, '#E53935', '#FFCA28');
      const sx = w * .55, sy = h * .42 + 52 * u; for (let i = 0; i < 40; i++) { const a = Math.PI * .2 + r() * Math.PI * .6, l = (10 + r() * 50) * u; c.strokeStyle = `rgba(255,${200 + r() * 55 | 0},120,${.5 + r() * .5})`; c.lineWidth = 1.2 * u; c.beginPath(); c.moveTo(sx, sy); c.lineTo(sx + Math.cos(a) * l, sy + Math.sin(a) * l); c.stroke(); }
      c.fillStyle = '#1B1235'; c.beginPath(); c.moveTo(0, h * .78); c.quadraticCurveTo(w * .25, h * .66, w * .5, h * .74); c.quadraticCurveTo(w * .8, h * .82, w, h * .7); c.lineTo(w, h); c.lineTo(0, h); c.fill();
      Scenes.stupa(c, w * .22, h * .73, h * .1, '#120B26'); glow(c, w * .22, h * .69, 30 * u, '255,210,120', .35);
      c.fillStyle = '#0D0820'; for (let i = 0; i < 40; i++) { const px = r() * w, ph = (14 + r() * 10) * u; c.beginPath(); c.arc(px, h * .9 - ph, 4.5 * u, 0, 7); c.fill(); c.beginPath(); c.roundRect(px - 5 * u, h * .9 - ph + 3 * u, 10 * u, ph + h * .1, 4 * u); c.fill(); }
    },
    kason(c, w, h) { const u = w / 360;
      c.fillStyle = vg(c, 0, h * .7, ['#FFB74D', '#FFE0A3', '#FFF6E0']); c.fillRect(0, 0, w, h);
      glow(c, w * .8, h * .12, w * .5, '255,240,180', .9); circ(c, w * .8, h * .12, 28 * u, '#FFFBEA');
      c.fillStyle = 'rgba(214,150,80,.35)'; c.beginPath(); c.moveTo(0, h * .62); c.quadraticCurveTo(w * .4, h * .55, w, h * .6); c.lineTo(w, h * .7); c.lineTo(0, h * .7); c.fill();
      Scenes.stupa(c, w * .84, h * .64, h * .16);
      c.fillStyle = vg(c, h * .66, h, ['#E9C38E', '#C99A5B']); c.fillRect(0, h * .66, w, h * .34);
      c.fillStyle = '#F5F1E6'; c.beginPath(); c.ellipse(w * .45, h * .8, w * .4, h * .045, 0, 0, 7); c.fill(); c.fillStyle = '#D9CDB5'; c.fillRect(w * .05, h * .8, w * .8, h * .03);
      bodhiTree(c, w * .45, h * .8, h * .62);
      c.strokeStyle = 'rgba(120,200,255,.85)'; c.lineWidth = 4 * u; c.lineCap = 'round'; c.beginPath(); c.moveTo(w * .78, h * .72); c.quadraticCurveTo(w * .62, h * .7, w * .52, h * .79); c.stroke();
      waterPot(c, w * .8, h * .72, 16 * u); for (let i = 0; i < 6; i++) waterPot(c, w * (.1 + i * .16), h * .92, (12 + (i % 2) * 3) * u);
      const r = R(4); for (let i = 0; i < 14; i++) bodhiLeaf(c, r() * w, h * (.05 + r() * .5), 6 * u, r() * 6, 'rgba(76,140,60,.75)');
    },
    waso(c, w, h) { const u = w / 360;
      c.fillStyle = vg(c, 0, h * .7, ['#5E7A8C', '#9FB8C4', '#DCE8E4']); c.fillRect(0, 0, w, h);
      [[.2, .1, 50], [.65, .07, 60], [.9, .16, 40], [.4, .2, 36]].forEach(([fx, fy, s]) => { c.fillStyle = 'rgba(80,100,115,.55)'; c.beginPath(); [[0, 0, 1], [-.9, .25, .7], [.9, .25, .75]].forEach(([dx, dy, rr]) => { c.moveTo(w * fx + dx * s * u + rr * s * u, h * fy + dy * s * u); c.arc(w * fx + dx * s * u, h * fy + dy * s * u, rr * s * u, 0, 7); }); c.fill(); });
      c.fillStyle = '#6E8F6A'; c.beginPath(); c.moveTo(0, h * .55); c.quadraticCurveTo(w * .5, h * .48, w, h * .55); c.lineTo(w, h * .62); c.lineTo(0, h * .62); c.fill();
      const mx = w * .62, my = h * .58; c.fillStyle = '#6D3B1F'; c.fillRect(mx - 60 * u, my - 30 * u, 120 * u, 30 * u);
      for (let i = 0; i < 4; i++) { const tw = (150 - i * 32) * u, th = 14 * u, yy = my - 30 * u - i * 18 * u; c.fillStyle = '#4A2511'; c.beginPath(); c.moveTo(mx - tw / 2, yy); c.quadraticCurveTo(mx - tw * .32, yy - th * .8, mx - tw * .28, yy - th); c.lineTo(mx + tw * .28, yy - th); c.quadraticCurveTo(mx + tw * .32, yy - th * .8, mx + tw / 2, yy); c.fill(); }
      Scenes.stupa(c, w * .2, h * .6, h * .14);
      c.fillStyle = vg(c, h * .62, h, ['#7FAF6A', '#3F7A3A']); c.fillRect(0, h * .62, w, h * .38);
      c.strokeStyle = 'rgba(200,230,170,.35)'; c.lineWidth = 1.5 * u; for (let i = 0; i < 8; i++) { c.beginPath(); c.moveTo(0, h * (.66 + i * .04)); c.lineTo(w, h * (.64 + i * .045)); c.stroke(); }
      robeTray(c, w * .5, h * .82, 40 * u);
      wasoFlower(c, w * .14, h * .82, 34 * u, 2); wasoFlower(c, w * .86, h * .84, 30 * u, 5); wasoFlower(c, w * .3, h * .93, 24 * u, 8); wasoFlower(c, w * .72, h * .94, 26 * u, 9);
      const r = R(8); c.strokeStyle = 'rgba(230,240,255,.55)'; c.lineWidth = 1.1 * u; for (let i = 0; i < 110; i++) { const x = r() * w, y = r() * h, l = (8 + r() * 12) * u; c.beginPath(); c.moveTo(x, y); c.lineTo(x - l * .25, y + l); c.stroke(); }
    },
    htamane(c, w, h) { const u = w / 360;
      c.fillStyle = vg(c, 0, h * .7, ['#1A1A3A', '#4A2C5A', '#C8705A']); c.fillRect(0, 0, w, h); stars(c, w, h * .4, 50, 12); moon(c, w * .72, h * .16, 30 * u);
      c.fillStyle = '#2A1830'; c.beginPath(); c.moveTo(0, h * .6); c.quadraticCurveTo(w * .3, h * .52, w * .55, h * .58); c.quadraticCurveTo(w * .8, h * .63, w, h * .56); c.lineTo(w, h * .7); c.lineTo(0, h * .7); c.fill();
      Scenes.stupa(c, w * .3, h * .6, h * .16); glow(c, w * .3, h * .52, 40 * u, '255,210,120', .3);
      c.fillStyle = vg(c, h * .66, h, ['#6B4226', '#3A2314']); c.fillRect(0, h * .66, w, h * .34);
      htamaneWok(c, w * .5, h * .8, 70 * u);
      const r = R(5); for (let i = 0; i < 40; i++) { const x = w * .5 + (r() - .5) * 160 * u, y = h * (.45 + r() * .3); circ(c, x, y, (1 + r() * 2) * u, `rgba(255,${150 + r() * 100 | 0},60,${.4 + r() * .6})`); }
      [[.12, .9, '#FFF3D6', 'နှမ်း'], [.88, .9, '#FFFDF5', 'အုန်း'], [.18, .78, '#D8A55A', 'မြေပဲ'], [.84, .76, '#E8C27A', 'ဂျင်း']].forEach(([fx, fy, col]) => { c.fillStyle = '#8D6E63'; c.beginPath(); c.ellipse(w * fx, h * fy, 26 * u, 9 * u, 0, 0, 7); c.fill(); c.fillStyle = col; c.beginPath(); c.ellipse(w * fx, h * fy - 3 * u, 21 * u, 6 * u, 0, 0, 7); c.fill(); });
    },
  };

  // --- emoji (s = square size) ---
  const emoji = {
    oil_lamp: (c, s) => oilLamp(c, s / 2, s * .7, s * .3),
    lantern: (c, s) => lantern(c, s / 2, s * .48, s * .28, '#E53935'),
    star_lantern: (c, s) => starLantern(c, s / 2, s / 2, s * .38, '#FFB300'),
    fire_balloon: (c, s) => fireBalloon(c, s / 2, s * .45, s * .3, '#E53935', '#FFCA28'),
    full_moon: (c, s) => moon(c, s / 2, s / 2, s * .3),
    bodhi_leaf: (c, s) => bodhiLeaf(c, s / 2, s * .42, s * .3, .3, '#43A047'),
    water_pot: (c, s) => { waterPot(c, s / 2, s * .58, s * .3); bodhiLeaf(c, s * .62, s * .2, s * .1, .6, '#43A047'); },
    waso_flower: (c, s) => wasoFlower(c, s / 2, s * .5, s * .5, 4),
    robe: (c, s) => robeTray(c, s / 2, s * .55, s * .32),
    htamane: (c, s) => htamaneWok(c, s / 2, s * .55, s * .3),
  };

  // --- card particles: kind decides what floats over the fortune card ---
  function particles(c, kind, w, h, t) {
    const u = w / 360, r = R(7);
    for (let i = 0; i < 26; i++) {
      const x0 = r() * w, sp = (.05 + r() * .1) * h, st = r() * h, sw = Math.sin((t + i) * 1.5) * 8 * u;
      const down = ((st + t * sp) % (h * 1.1)) - h * .05, up = h - down;
      if (kind == 'rise') { i % 4 == 0 ? fireBalloon(c, x0 + sw, up, (5 + i % 3 * 2) * u, '#E53935', '#FFCA28') : circ(c, x0 + sw, up, (1.5 + i % 3) * u, 'rgba(255,200,100,.85)'); }
      else if (kind == 'lights') { glow(c, x0 + sw, up, (6 + i % 4 * 2) * u, '255,210,120', .8); circ(c, x0 + sw, up, 1.6 * u, '#FFF3C4'); }
      else if (kind == 'leaves') bodhiLeaf(c, x0 + sw * 2, down, (5 + i % 3) * u, t + i, 'rgba(56,142,60,.85)');
      else if (kind == 'rain') { c.strokeStyle = 'rgba(230,240,255,.7)'; c.lineWidth = 1.2 * u; const y = ((st + t * h * .6) % (h * 1.1)) - h * .05; c.beginPath(); c.moveTo(x0, y); c.lineTo(x0 - 4 * u, y + 16 * u); c.stroke(); if (i % 5 == 0) wasoFlower(c, x0 + sw, down, 8 * u, i); }
      else if (kind == 'sparks') circ(c, x0 + sw, up, (1.2 + i % 3) * u, `rgba(255,${150 + i * 4},60,.9)`);
    }
  }
  return { scenes, emoji, particles };
})();
