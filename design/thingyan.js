// Thingyan scene + Myanmar emoji, drawn procedurally.
const TG = (() => {
  const R = s => { let x = s >>> 0 || 1; return () => { x = (x * 1664525 + 1013904223) >>> 0; return x / 4294967296; }; };
  function circ(c, x, y, r, f) { c.fillStyle = f; c.beginPath(); c.arc(x, y, r, 0, 7); c.fill(); }
  function drop(c, x, y, r, f) { c.fillStyle = f; c.beginPath(); c.moveTo(x, y - r * 1.6); c.quadraticCurveTo(x + r, y - r * .2, x + r * .8, y + r * .4); c.arc(x, y + r * .3, r * .8, 0, Math.PI); c.quadraticCurveTo(x - r, y - r * .2, x, y - r * 1.6); c.fill(); }
  function padaukCluster(c, x, y, r, seed) {
    const rnd = R(seed);
    for (let i = 0; i < 5; i++) { c.save(); c.translate(x + (rnd() - .5) * r * 1.6, y + (rnd() - .5) * r); c.rotate(rnd() * 6); c.fillStyle = i % 2 ? '#7CB342' : '#558B2F'; c.beginPath(); c.ellipse(r * .6, 0, r * .55, r * .22, 0, 0, 7); c.fill(); c.restore(); }
    for (let i = 0; i < 22; i++) {
      const a = rnd() * 6.28, d = rnd() * r, fx = x + Math.cos(a) * d, fy = y + Math.sin(a) * d * .8, fr = r * (.12 + rnd() * .08);
      c.fillStyle = rnd() < .5 ? '#FFC400' : '#FFD740';
      for (let k = 0; k < 5; k++) { c.beginPath(); c.arc(fx + Math.cos(k * 1.256) * fr * .6, fy + Math.sin(k * 1.256) * fr * .6, fr * .55, 0, 7); c.fill(); }
      circ(c, fx, fy, fr * .3, '#FF8F00');
    }
  }
  function branch(c, x0, y0, x1, y1, w) { c.strokeStyle = '#6D4C41'; c.lineWidth = w; c.lineCap = 'round'; c.beginPath(); c.moveTo(x0, y0); c.quadraticCurveTo((x0 + x1) / 2, (y0 + y1) / 2 + w * 3, x1, y1); c.stroke(); }
  function stream(c, x0, y0, cx, cy, x1, y1, w) {
    c.strokeStyle = 'rgba(255,255,255,.75)'; c.lineWidth = w; c.lineCap = 'round';
    c.beginPath(); c.moveTo(x0, y0); c.quadraticCurveTo(cx, cy, x1, y1); c.stroke();
    c.strokeStyle = 'rgba(129,212,250,.9)'; c.lineWidth = w * .45;
    c.beginPath(); c.moveTo(x0, y0); c.quadraticCurveTo(cx, cy, x1, y1); c.stroke();
  }
  function splash(c, x, y, r, seed) {
    const rnd = R(seed);
    c.fillStyle = 'rgba(255,255,255,.85)';
    c.beginPath(); c.ellipse(x, y, r * 1.2, r * .3, 0, 0, 7); c.fill();
    for (let i = 0; i < 9; i++) {
      const a = Math.PI + (i + .5) / 9 * Math.PI, l = r * (.6 + rnd() * .7);
      c.strokeStyle = i % 2 ? 'rgba(255,255,255,.9)' : 'rgba(129,212,250,.95)'; c.lineWidth = r * .14; c.lineCap = 'round';
      c.beginPath(); c.moveTo(x + Math.cos(a) * r * .3, y); c.lineTo(x + Math.cos(a) * l, y + Math.sin(a) * l); c.stroke();
      circ(c, x + Math.cos(a) * (l + r * .2), y + Math.sin(a) * (l + r * .2), r * .07, '#E1F5FE');
    }
  }
  function mandat(c, cx, by, W, H) {
    c.fillStyle = '#C62828'; c.fillRect(cx - W / 2, by - H * .32, W, H * .32);
    c.fillStyle = '#FFD54F'; c.fillRect(cx - W / 2, by - H * .35, W, H * .04);
    c.fillStyle = '#8E1B1B'; for (let i = 0; i < 5; i++) c.fillRect(cx - W / 2 + i * W / 4 - W * .015, by - H * .32, W * .03, H * .32);
    let y = by - H * .35;
    for (let i = 0; i < 5; i++) {
      const tw = W * (1.1 - i * .2), th = H * .1;
      c.fillStyle = i % 2 ? '#FFB300' : '#E53935';
      c.beginPath(); c.moveTo(cx - tw / 2, y); c.quadraticCurveTo(cx - tw * .32, y - th * .7, cx - tw * .28, y - th); c.lineTo(cx + tw * .28, y - th); c.quadraticCurveTo(cx + tw * .32, y - th * .7, cx + tw / 2, y); c.fill();
      y -= th + H * .02;
    }
    c.fillStyle = '#FFB300'; c.beginPath(); c.moveTo(cx - W * .03, y); c.lineTo(cx, by - H); c.lineTo(cx + W * .03, y); c.fill();
    c.strokeStyle = '#2E7D32'; c.lineWidth = W * .01;
    for (let g = 0; g < 2; g++) { const gy = by - H * (.28 - g * .1); c.beginPath(); c.moveTo(cx - W / 2, gy); c.quadraticCurveTo(cx - W / 4, gy + H * .06, cx, gy); c.quadraticCurveTo(cx + W / 4, gy + H * .06, cx + W / 2, gy); c.stroke();
      for (let k = 0; k <= 8; k++) { const t = k / 8, px = cx - W / 2 + W * t, py = gy + Math.sin(t * Math.PI * 2) ** 2 * H * .045; circ(c, px, py, W * .018, '#FFC400'); } }
  }
  function bowl(c, x, y, r) {
    const g = c.createLinearGradient(x - r, 0, x + r, 0); g.addColorStop(0, '#9E9E9E'); g.addColorStop(.45, '#F5F5F5'); g.addColorStop(1, '#8D8D8D');
    c.fillStyle = g; c.beginPath(); c.moveTo(x - r, y); c.quadraticCurveTo(x - r, y + r * .9, x, y + r * .9); c.quadraticCurveTo(x + r, y + r * .9, x + r, y); c.closePath(); c.fill();
    c.fillStyle = '#4FC3F7'; c.beginPath(); c.ellipse(x, y, r, r * .22, 0, 0, 7); c.fill();
    c.fillStyle = '#BDBDBD'; c.fillRect(x - r * .35, y + r * .85, r * .7, r * .15);
  }
  function scene(c, w, h) {
    const u = w / 360;
    let g = c.createLinearGradient(0, 0, 0, h * .75); g.addColorStop(0, '#29B6F6'); g.addColorStop(.55, '#B3E5FC'); g.addColorStop(1, '#FFF8E1');
    c.fillStyle = g; c.fillRect(0, 0, w, h);
    const sg = c.createRadialGradient(w * .78, h * .22, 0, w * .78, h * .22, w * .45); sg.addColorStop(0, 'rgba(255,248,200,.95)'); sg.addColorStop(1, 'rgba(255,248,200,0)');
    c.fillStyle = sg; c.beginPath(); c.arc(w * .78, h * .22, w * .45, 0, 7); c.fill();
    circ(c, w * .78, h * .22, 30 * u, '#FFF59D');
    c.fillStyle = 'rgba(255,255,255,.8)'; [[.2, .3, 18], [.55, .36, 13]].forEach(([fx, fy, s]) => { c.beginPath(); [[0, 0, 1], [-.9, .25, .7], [.9, .25, .75]].forEach(([dx, dy, r]) => { c.moveTo(w * fx + dx * s * u + r * s * u, h * fy + dy * s * u); c.arc(w * fx + dx * s * u, h * fy + dy * s * u, r * s * u, 0, 7); }); c.fill(); });
    c.fillStyle = '#80CBC4'; c.beginPath(); c.moveTo(0, h * .66); c.quadraticCurveTo(w * .3, h * .6, w * .6, h * .65); c.quadraticCurveTo(w * .85, h * .69, w, h * .63); c.lineTo(w, h * .8); c.lineTo(0, h * .8); c.fill();
    mandat(c, w * .5, h * .74, w * .62, h * .3);
    g = c.createLinearGradient(0, h * .74, 0, h); g.addColorStop(0, '#4FC3F7'); g.addColorStop(1, '#0277BD');
    c.fillStyle = g; c.fillRect(0, h * .74, w, h * .26);
    const rr = R(9); c.strokeStyle = 'rgba(255,255,255,.5)'; c.lineWidth = 1.4 * u;
    for (let i = 0; i < 40; i++) { const y = h * (.76 + rr() * .24), x = rr() * w; c.beginPath(); c.moveTo(x, y); c.lineTo(x + (10 + rr() * 30) * u, y); c.stroke(); }
    stream(c, -10 * u, h * .62, w * .3, h * .38, w * .55, h * .8, 9 * u);
    stream(c, w + 10 * u, h * .58, w * .7, h * .36, w * .42, h * .82, 9 * u);
    splash(c, w * .48, h * .82, 40 * u, 3);
    bowl(c, w * .2, h * .88, 30 * u); padaukCluster(c, w * .22, h * .855, 14 * u, 77);
    branch(c, -5 * u, h * .05, w * .45, h * .14, 6 * u); branch(c, w + 5 * u, h * .44, w * .7, h * .5, 5 * u);
    [[.08, .07, 30, 1], [.25, .1, 34, 2], [.42, .14, 26, 3], [.95, .45, 30, 4], [.78, .5, 26, 5]].forEach(([fx, fy, r, s]) => padaukCluster(c, w * fx, h * fy, r * u, s));
    const rd = R(31);
    for (let i = 0; i < 40; i++) drop(c, rd() * w, rd() * h * .95, (2 + rd() * 3.5) * u, `rgba(${rd() < .5 ? '255,255,255' : '179,229,252'},${.6 + rd() * .4})`);
    for (let i = 0; i < 18; i++) { const x = rd() * w, y = h * (.2 + rd() * .7), fr = (3 + rd() * 3) * u; c.fillStyle = '#FFC400'; for (let k = 0; k < 5; k++) { c.beginPath(); c.arc(x + Math.cos(k * 1.256) * fr * .6, y + Math.sin(k * 1.256) * fr * .6, fr * .55, 0, 7); c.fill(); } }
  }

  // ---- Myanmar emoji (s = size of square) ----
  function face(c, s, base) {
    const g = c.createRadialGradient(s * .4, s * .35, s * .05, s * .5, s * .5, s * .48);
    g.addColorStop(0, '#FFE57F'); g.addColorStop(1, base || '#FFC107');
    c.fillStyle = g; c.beginPath(); c.arc(s / 2, s / 2, s * .44, 0, 7); c.fill();
  }
  function thanaka(c, s) {
    [[.27, .6], [.73, .6]].forEach(([fx, fy]) => {
      c.fillStyle = 'rgba(245,230,190,.95)'; c.beginPath(); c.ellipse(s * fx, s * fy, s * .12, s * .09, 0, 0, 7); c.fill();
      c.strokeStyle = 'rgba(205,180,130,.9)'; c.lineWidth = s * .012;
      c.beginPath(); c.moveTo(s * fx, s * (fy - .07)); c.lineTo(s * fx, s * (fy + .07)); c.stroke();
      for (let k = -1; k <= 1; k += 2) { c.beginPath(); c.moveTo(s * fx, s * fy); c.lineTo(s * (fx + k * .06), s * (fy - .04)); c.stroke(); }
    });
  }
  function eyesArc(c, s) { c.strokeStyle = '#5D4037'; c.lineWidth = s * .04; c.lineCap = 'round'; [[.35], [.65]].forEach(([fx]) => { c.beginPath(); c.arc(s * fx, s * .43, s * .06, Math.PI * 1.1, Math.PI * 1.9); c.stroke(); }); }
  function smile(c, s, open) {
    if (open) { c.fillStyle = '#6D2E1E'; c.beginPath(); c.moveTo(s * .34, s * .63); c.quadraticCurveTo(s * .5, s * .86, s * .66, s * .63); c.closePath(); c.fill(); c.fillStyle = '#FF7A85'; c.beginPath(); c.ellipse(s * .5, s * .75, s * .07, s * .04, 0, 0, 7); c.fill(); }
    else { c.strokeStyle = '#5D4037'; c.lineWidth = s * .04; c.lineCap = 'round'; c.beginPath(); c.arc(s * .5, s * .58, s * .14, Math.PI * .15, Math.PI * .85); c.stroke(); }
  }
  function heartAt(c, x, y, r, f) { c.fillStyle = f; c.beginPath(); c.moveTo(x, y + r * .85); c.bezierCurveTo(x - r * 1.3, y - r * .1, x - r * .6, y - r * 1.1, x, y - r * .4); c.bezierCurveTo(x + r * .6, y - r * 1.1, x + r * 1.3, y - r * .1, x, y + r * .85); c.fill(); }
  const emoji = {
    thanaka_smile(c, s) { face(c, s); thanaka(c, s); eyesArc(c, s); smile(c, s, false); },
    thanaka_laugh(c, s) { face(c, s); thanaka(c, s); eyesArc(c, s); smile(c, s, true); drop(c, s * .2, s * .42, s * .05, '#4FC3F7'); drop(c, s * .8, s * .42, s * .05, '#4FC3F7'); },
    thanaka_love(c, s) { face(c, s); thanaka(c, s); heartAt(c, s * .35, s * .42, s * .08, '#E53935'); heartAt(c, s * .65, s * .42, s * .08, '#E53935'); smile(c, s, true); },
    thanaka_wink(c, s) { face(c, s); thanaka(c, s); c.fillStyle = '#5D4037'; c.beginPath(); c.arc(s * .35, s * .42, s * .045, 0, 7); c.fill(); c.strokeStyle = '#5D4037'; c.lineWidth = s * .04; c.lineCap = 'round'; c.beginPath(); c.moveTo(s * .58, s * .42); c.lineTo(s * .72, s * .42); c.stroke(); smile(c, s, false); c.fillStyle = '#FF6F91'; c.beginPath(); c.ellipse(s * .56, s * .7, s * .05, s * .06, 0, 0, 7); c.fill(); },
    wet_face(c, s) { face(c, s, '#FFB300'); c.fillStyle = 'rgba(79,195,247,.55)'; c.beginPath(); c.arc(s / 2, s * .2, s * .3, Math.PI * .05, Math.PI * .95, true); c.fill(); thanaka(c, s); c.fillStyle = '#5D4037'; [[.35], [.65]].forEach(([fx]) => { c.beginPath(); c.arc(s * fx, s * .44, s * .05, 0, 7); c.fill(); }); c.fillStyle = '#6D2E1E'; c.beginPath(); c.ellipse(s * .5, s * .7, s * .07, s * .08, 0, 0, 7); c.fill(); [[.15, .2], [.85, .25], [.5, .06], [.25, .05], [.78, .08]].forEach(([fx, fy]) => drop(c, s * fx, s * fy, s * .05, '#29B6F6')); },
    padauk(c, s) { padaukCluster(c, s / 2, s / 2, s * .32, 5); },
    silver_bowl(c, s) { bowl(c, s / 2, s * .48, s * .36); padaukCluster(c, s * .55, s * .42, s * .15, 8); drop(c, s * .2, s * .25, s * .05, '#29B6F6'); drop(c, s * .82, s * .3, s * .04, '#29B6F6'); },
    water_gun(c, s) {
      c.fillStyle = '#FF7043'; c.beginPath(); c.roundRect(s * .1, s * .38, s * .6, s * .2, s * .06); c.fill();
      c.fillStyle = '#29B6F6'; c.beginPath(); c.roundRect(s * .22, s * .25, s * .3, s * .16, s * .06); c.fill();
      c.fillStyle = '#FFCA28'; c.beginPath(); c.roundRect(s * .5, s * .55, s * .14, s * .28, s * .04); c.fill(); c.fillRect(s * .66, s * .44, s * .14, s * .08);
      for (let i = 0; i < 4; i++) drop(c, s * (.12 - i * 0) , s * (.47), s * .04, '#4FC3F7');
      c.strokeStyle = '#4FC3F7'; c.lineWidth = s * .05; c.lineCap = 'round'; c.beginPath(); c.moveTo(s * .08, s * .47); c.quadraticCurveTo(s * -.02, s * .4, s * .02, s * .3); c.stroke();
    },
    splash(c, s) { splash(c, s / 2, s * .7, s * .4, 12); drop(c, s * .5, s * .15, s * .06, '#29B6F6'); },
    pagoda(c, s) {
      const g = c.createLinearGradient(s * .3, 0, s * .7, 0); g.addColorStop(0, '#9C6B12'); g.addColorStop(.4, '#FFD966'); g.addColorStop(1, '#A8741A');
      c.fillStyle = g; c.fillRect(s * .25, s * .8, s * .5, s * .08); c.fillRect(s * .3, s * .74, s * .4, s * .07);
      c.beginPath(); c.moveTo(s * .32, s * .74); c.bezierCurveTo(s * .32, s * .58, s * .42, s * .5, s * .45, s * .47); c.lineTo(s * .55, s * .47); c.bezierCurveTo(s * .58, s * .5, s * .68, s * .58, s * .68, s * .74); c.fill();
      c.beginPath(); c.moveTo(s * .45, s * .47); c.quadraticCurveTo(s * .47, s * .3, s * .5, s * .1); c.quadraticCurveTo(s * .53, s * .3, s * .55, s * .47); c.fill();
    },
    mohinga(c, s) {
      c.fillStyle = '#FFFFFF'; c.beginPath(); c.moveTo(s * .1, s * .5); c.quadraticCurveTo(s * .12, s * .88, s * .5, s * .88); c.quadraticCurveTo(s * .88, s * .88, s * .9, s * .5); c.closePath(); c.fill();
      c.strokeStyle = '#4FC3F7'; c.lineWidth = s * .03; c.beginPath(); c.moveTo(s * .14, s * .64); c.quadraticCurveTo(s * .5, s * .74, s * .86, s * .64); c.stroke();
      c.fillStyle = '#D9A441'; c.beginPath(); c.ellipse(s * .5, s * .5, s * .4, s * .1, 0, 0, 7); c.fill();
      c.strokeStyle = '#FFF3D6'; c.lineWidth = s * .015; for (let i = 0; i < 6; i++) { c.beginPath(); c.arc(s * (.3 + i * .08), s * .5, s * .05, 0, Math.PI); c.stroke(); }
      circ(c, s * .62, s * .47, s * .07, '#FFFDE7'); circ(c, s * .62, s * .47, s * .035, '#FFB300');
      c.fillStyle = '#43A047'; [[.36, .46], [.42, .52], [.7, .53]].forEach(([fx, fy]) => { c.beginPath(); c.ellipse(s * fx, s * fy, s * .03, s * .015, .5, 0, 7); c.fill(); });
      c.strokeStyle = 'rgba(255,255,255,.8)'; c.lineWidth = s * .025; [.38, .5, .62].forEach(fx => { c.beginPath(); c.moveTo(s * fx, s * .36); c.quadraticCurveTo(s * (fx - .04), s * .27, s * fx, s * .18); c.stroke(); });
    },
    water_heart(c, s) {
      const g = c.createLinearGradient(0, s * .2, 0, s * .9); g.addColorStop(0, '#81D4FA'); g.addColorStop(1, '#0288D1');
      c.fillStyle = g; c.beginPath(); const x = s / 2, y = s * .55, r = s * .4; c.moveTo(x, y + r * .85); c.bezierCurveTo(x - r * 1.3, y - r * .1, x - r * .6, y - r * 1.1, x, y - r * .4); c.bezierCurveTo(x + r * .6, y - r * 1.1, x + r * 1.3, y - r * .1, x, y + r * .85); c.fill();
      c.fillStyle = 'rgba(255,255,255,.7)'; c.beginPath(); c.ellipse(s * .35, s * .42, s * .06, s * .1, -.5, 0, 7); c.fill();
      padaukCluster(c, s * .72, s * .3, s * .1, 4);
    },
    new_year(c, s) {
      c.fillStyle = '#E53935'; c.beginPath(); c.roundRect(s * .04, s * .26, s * .92, s * .48, s * .12); c.fill();
      c.strokeStyle = '#FFD54F'; c.lineWidth = s * .025; c.beginPath(); c.roundRect(s * .08, s * .3, s * .84, s * .4, s * .09); c.stroke();
      c.fillStyle = '#FFF8E1'; c.textAlign = 'center'; c.textBaseline = 'middle';
      c.font = `bold ${s * .13}px sans-serif`; c.fillText('မင်္ဂလာ', s / 2, s * .42); c.fillText('နှစ်သစ်', s / 2, s * .58);
      padaukCluster(c, s * .12, s * .26, s * .1, 2); padaukCluster(c, s * .88, s * .74, s * .1, 6);
    },
  };
  return { scene, emoji, padaukCluster, drop, splash, bowl };
})();
