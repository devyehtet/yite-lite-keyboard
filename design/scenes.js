// Myanmar city wallpaper scenes, drawn procedurally. Coordinates scale with width (u = w/360).
const Scenes = (() => {
  function rng(seed) { let s = seed >>> 0 || 1; return () => { s = (s * 1664525 + 1013904223) >>> 0; return s / 4294967296; }; }
  function vgrad(c, w, y0, y1, stops) {
    const g = c.createLinearGradient(0, y0, 0, y1);
    stops.forEach((col, i) => g.addColorStop(i / (stops.length - 1), col));
    return g;
  }
  function fillRect(c, x, y, w, h, f) { c.fillStyle = f; c.fillRect(x, y, w, h); }
  function circle(c, x, y, r, f) { c.fillStyle = f; c.beginPath(); c.arc(x, y, r, 0, Math.PI * 2); c.fill(); }
  function glow(c, x, y, r, col) {
    const g = c.createRadialGradient(x, y, 0, x, y, r);
    g.addColorStop(0, col); g.addColorStop(1, col.replace(/,[^,]*\)$/, ',0)'));
    c.fillStyle = g; c.beginPath(); c.arc(x, y, r, 0, Math.PI * 2); c.fill();
  }
  function goldGrad(c, cx, W) {
    const g = c.createLinearGradient(cx - W / 2, 0, cx + W / 2, 0);
    g.addColorStop(0, '#9C6B12'); g.addColorStop(0.35, '#FFD966'); g.addColorStop(0.55, '#FFE9A3'); g.addColorStop(1, '#A8741A');
    return g;
  }
  // Burmese stupa (zedi): terraces, bell, rings, spire, hti umbrella.
  function stupa(c, cx, by, H, fill) {
    const W = H * 0.62;
    c.fillStyle = fill || goldGrad(c, cx, W);
    let y = by;
    [[1, .06], [.86, .055], [.74, .05]].forEach(([fw, fh]) => { c.fillRect(cx - W * fw / 2, y - H * fh, W * fw, H * fh); y -= H * fh; });
    const y0 = y;
    c.beginPath();
    c.moveTo(cx - .33 * W, y0);
    c.bezierCurveTo(cx - .34 * W, y0 - .16 * H, cx - .16 * W, y0 - .27 * H, cx - .1 * W, y0 - .32 * H);
    c.lineTo(cx + .1 * W, y0 - .32 * H);
    c.bezierCurveTo(cx + .16 * W, y0 - .27 * H, cx + .34 * W, y0 - .16 * H, cx + .33 * W, y0);
    c.closePath(); c.fill();
    let ry = y0 - .32 * H;
    [.2, .17, .14, .12].forEach(rw => { c.fillRect(cx - rw * W / 2, ry - .025 * H, rw * W, .025 * H); ry -= .028 * H; });
    c.beginPath();
    c.moveTo(cx - .07 * W, ry);
    c.quadraticCurveTo(cx - .05 * W, ry - .2 * H, cx, by - .9 * H);
    c.quadraticCurveTo(cx + .05 * W, ry - .2 * H, cx + .07 * W, ry);
    c.closePath(); c.fill();
    c.beginPath(); c.moveTo(cx - .06 * W, by - .885 * H); c.lineTo(cx, by - .93 * H); c.lineTo(cx + .06 * W, by - .885 * H); c.closePath(); c.fill();
    c.fillRect(cx - H * .004, by - H, H * .008, H * .08);
    c.beginPath(); c.arc(cx, by - H, H * .012, 0, 7); c.fill();
  }
  // Bagan-style temple with terraces and curved shikhara spire.
  function temple(c, cx, by, H, fill, door) {
    const W = H * 1.05;
    c.fillStyle = fill;
    c.fillRect(cx - W / 2, by - .26 * H, W, .26 * H);
    c.fillRect(cx - .4 * W, by - .4 * H, .8 * W, .14 * H);
    c.fillRect(cx - .3 * W, by - .5 * H, .6 * W, .1 * H);
    [[-.5, .26], [.5, .26], [-.4, .4], [.4, .4]].forEach(([fx, fy]) => {
      c.beginPath(); c.moveTo(cx + fx * W - .04 * W, by - fy * H); c.lineTo(cx + fx * W, by - fy * H - .1 * H); c.lineTo(cx + fx * W + .04 * W, by - fy * H); c.fill();
    });
    c.beginPath();
    c.moveTo(cx - .2 * W, by - .5 * H);
    c.quadraticCurveTo(cx - .17 * W, by - .78 * H, cx - .04 * W, by - .9 * H);
    c.lineTo(cx, by - H);
    c.lineTo(cx + .04 * W, by - .9 * H);
    c.quadraticCurveTo(cx + .17 * W, by - .78 * H, cx + .2 * W, by - .5 * H);
    c.closePath(); c.fill();
    if (door) {
      c.fillStyle = door;
      c.beginPath(); c.moveTo(cx - .07 * W, by); c.lineTo(cx - .07 * W, by - .14 * H); c.quadraticCurveTo(cx, by - .24 * H, cx + .07 * W, by - .14 * H); c.lineTo(cx + .07 * W, by); c.fill();
      [-.3, .3].forEach(fx => { c.fillRect(cx + fx * W - .025 * W, by - .17 * H, .05 * W, .08 * H); });
    }
  }
  // Tiered palace roof (pyatthat).
  function pyatthat(c, cx, by, H, roof, wall) {
    const W = H * .8;
    c.fillStyle = wall; c.fillRect(cx - .32 * W, by - .22 * H, .64 * W, .22 * H);
    let y = by - .22 * H, n = 7;
    for (let i = 0; i < n; i++) {
      const tw = W * (1 - i * .12), th = .085 * H;
      c.fillStyle = roof;
      c.beginPath(); c.moveTo(cx - tw / 2, y); c.quadraticCurveTo(cx - tw * .3, y - th * .6, cx - tw * .28, y - th); c.lineTo(cx + tw * .28, y - th); c.quadraticCurveTo(cx + tw * .3, y - th * .6, cx + tw / 2, y); c.fill();
      c.fillStyle = wall; c.fillRect(cx - tw * .22, y - th - .02 * H, tw * .44, .02 * H);
      y -= th + .02 * H;
    }
    c.fillStyle = roof; c.beginPath(); c.moveTo(cx - .04 * W, y); c.lineTo(cx, by - H); c.lineTo(cx + .04 * W, y); c.fill();
  }
  function balloon(c, x, y, r, a, b) {
    c.save(); c.beginPath(); c.moveTo(x - r * .55, y + r * .7);
    c.bezierCurveTo(x - r * 1.25, y + r * .1, x - r, y - r * 1.1, x, y - r * 1.05);
    c.bezierCurveTo(x + r, y - r * 1.1, x + r * 1.25, y + r * .1, x + r * .55, y + r * .7);
    c.closePath(); c.fillStyle = a; c.fill(); c.clip();
    c.fillStyle = b; for (let i = -2; i <= 2; i += 2) c.fillRect(x + i * r * .3 - r * .15, y - r * 1.2, r * .3, r * 2);
    c.restore();
    c.strokeStyle = 'rgba(60,40,30,.6)'; c.lineWidth = Math.max(.6, r * .04);
    c.beginPath(); c.moveTo(x - r * .5, y + r * .72); c.lineTo(x - r * .18, y + r * 1.05); c.moveTo(x + r * .5, y + r * .72); c.lineTo(x + r * .18, y + r * 1.05); c.stroke();
    c.fillStyle = '#6D4C41'; c.fillRect(x - r * .2, y + r * 1.03, r * .4, r * .26);
  }
  function hills(c, w, baseY, amp, seed, fill, bottom) {
    const R = rng(seed); c.fillStyle = fill; c.beginPath(); c.moveTo(0, bottom);
    let x = 0; c.lineTo(0, baseY - R() * amp);
    while (x < w) { const nx = x + w * (.15 + R() * .2); c.quadraticCurveTo((x + nx) / 2, baseY - amp - R() * amp * .6, nx, baseY - R() * amp); x = nx; }
    c.lineTo(w, bottom); c.closePath(); c.fill();
  }
  function stars(c, w, h, n, seed, a) {
    const R = rng(seed);
    for (let i = 0; i < n; i++) circle(c, R() * w, R() * h, (R() * 1.3 + .3) * w / 360, `rgba(255,255,255,${(a || 1) * (.3 + R() * .7)})`);
  }
  function birds(c, list, col, u) {
    c.strokeStyle = col; c.lineWidth = 1.4 * u; c.lineCap = 'round';
    list.forEach(([x, y, s]) => { c.beginPath(); c.moveTo(x - s, y - s * .4); c.quadraticCurveTo(x - s * .4, y - s * .5, x, y); c.quadraticCurveTo(x + s * .4, y - s * .5, x + s, y - s * .4); c.stroke(); });
  }
  function cloud(c, x, y, s, col) {
    c.fillStyle = col; c.beginPath();
    [[0, 0, 1], [-.9, .25, .7], [.9, .25, .75], [-.4, .35, .7], [.45, .4, .65]].forEach(([dx, dy, r]) => { c.moveTo(x + dx * s + r * s, y + dy * s); c.arc(x + dx * s, y + dy * s, r * s, 0, 7); });
    c.fill();
  }
  function palm(c, x, by, H, col) {
    c.strokeStyle = col; c.fillStyle = col; c.lineWidth = H * .04; c.lineCap = 'round';
    c.beginPath(); c.moveTo(x, by); c.quadraticCurveTo(x + H * .08, by - H * .5, x + H * .03, by - H); c.stroke();
    const tx = x + H * .03, ty = by - H;
    [-150, -110, -60, -20, 20, 200].forEach(a => {
      const r = a * Math.PI / 180, ex = tx + Math.cos(r) * H * .38, ey = ty + Math.sin(r) * H * .38 + H * .12;
      c.beginPath(); c.moveTo(tx, ty); c.quadraticCurveTo((tx + ex) / 2, Math.min(ty, ey) - H * .12, ex, ey); c.quadraticCurveTo((tx + ex) / 2, Math.min(ty, ey) - H * .02, tx, ty); c.fill();
    });
  }
  function reflect(c, w, h, y, drawFn, alpha) {
    c.save(); c.beginPath(); c.rect(0, y, w, h - y); c.clip();
    c.globalAlpha = alpha; c.translate(0, 2 * y); c.scale(1, -1); drawFn(); c.restore();
  }
  function ripples(c, w, y0, y1, seed, col, u) {
    const R = rng(seed); c.strokeStyle = col; c.lineWidth = 1.2 * u;
    for (let i = 0; i < 40; i++) { const y = y0 + R() * (y1 - y0), x = R() * w, l = (10 + R() * 40) * u; c.beginPath(); c.moveTo(x, y); c.lineTo(x + l, y); c.stroke(); }
  }

  const list = [
    { id: 'yangon', name: 'Shwedagon', my: 'ရွှေတိဂုံ', text: '#FFF4D6', draw(c, w, h) {
      const u = w / 360;
      fillRect(c, 0, 0, w, h, vgrad(c, w, 0, h * .75, ['#241645', '#6B2D5C', '#E8635A', '#FFC371']));
      stars(c, w, h * .3, 40, 7, .6);
      glow(c, w * .5, h * .5, w * .55, 'rgba(255,214,140,.55)');
      circle(c, w * .5, h * .5, w * .22, 'rgba(255,226,154,.55)');
      const scene = () => {
        hills(c, w, h * .7, h * .04, 3, '#3B2140', h * .78);
        stupa(c, w * .5, h * .7, h * .42);
        [[.2, .1], [.32, .13], [.68, .13], [.8, .1], [.09, .07], [.91, .07]].forEach(([fx, fh]) => stupa(c, w * fx, h * .7, h * fh));
        palm(c, w * .05, h * .78, h * .16, '#1E1230'); palm(c, w * .93, h * .78, h * .13, '#1E1230');
      };
      scene();
      fillRect(c, 0, h * .78, w, h * .22, vgrad(c, w, h * .78, h, ['#5A3360', '#1B1030']));
      reflect(c, w, h, h * .78, scene, .3);
      ripples(c, w, h * .8, h, 11, 'rgba(255,220,160,.35)', u);
      birds(c, [[w * .25, h * .25, 9 * u], [w * .3, h * .22, 6 * u], [w * .74, h * .3, 7 * u]], 'rgba(30,15,40,.8)', u);
    }},
    { id: 'bagan', name: 'Bagan', my: 'ပုဂံ', text: '#5A2E1E', draw(c, w, h) {
      const u = w / 360;
      fillRect(c, 0, 0, w, h, vgrad(c, w, 0, h * .78, ['#8EC5E8', '#F6C7B6', '#FBD38D']));
      glow(c, w * .7, h * .66, w * .45, 'rgba(255,240,190,.9)');
      const R = rng(21);
      [[.2, .26, 22, '#E53935', '#FFCA28'], [.72, .22, 16, '#FB8C00', '#FFF59D'], [.5, .32, 28, '#D84315', '#FFB300'], [.85, .3, 12, '#C62828', '#FFE082'], [.3, .44, 10, '#EF6C00', '#FFF176'], [.12, .36, 8, '#E64A19', '#FFE0B2']]
        .forEach(([fx, fy, r, a, b]) => balloon(c, w * fx, h * fy, r * u, a, b));
      hills(c, w, h * .7, h * .02, 5, 'rgba(160,130,160,.6)', h);
      for (let i = 0; i < 9; i++) temple(c, w * (i / 8) + R() * 20 * u, h * .705, h * (.04 + R() * .04), 'rgba(140,100,130,.7)');
      fillRect(c, 0, h * .7, w, h * .03, 'rgba(255,235,210,.5)');
      for (let i = 0; i < 6; i++) temple(c, w * (.08 + i * .18) + R() * 14 * u, h * .76, h * (.06 + R() * .05), '#9A5B4F');
      temple(c, w * .32, h * .86, h * .26, '#B5654A', '#6B2E22');
      fillRect(c, 0, h * .855, w, h * .145, vgrad(c, w, h * .855, h, ['#8D5A3B', '#4E2E1F']));
      [[.8, .9, 40], [.06, .88, 30], [.62, .95, 34]].forEach(([fx, fy, s]) => {
        c.fillStyle = '#3E4F2A'; c.fillRect(w * fx - 1.5 * u, h * fy - s * .5 * u, 3 * u, s * .5 * u);
        cloud(c, w * fx, h * fy - s * .6 * u, s * .35 * u, '#4F6B34');
      });
      birds(c, [[w * .6, h * .5, 6 * u], [w * .64, h * .48, 4 * u]], 'rgba(80,50,50,.7)', u);
    }},
    { id: 'mandalay', name: 'Mandalay', my: 'မန္တလေး', text: '#FFE7C2', draw(c, w, h) {
      const u = w / 360;
      fillRect(c, 0, 0, w, h, vgrad(c, w, 0, h * .72, ['#0D1638', '#2E2F6B', '#9A5A8A', '#F29E6B']));
      stars(c, w, h * .45, 90, 13);
      circle(c, w * .8, h * .24, 22 * u, '#FFF3C4'); circle(c, w * .8 + 9 * u, h * .24 - 5 * u, 20 * u, '#2A2B63');
      const scene = () => {
        c.fillStyle = '#2A2350'; c.beginPath(); c.moveTo(0, h * .62); c.quadraticCurveTo(w * .25, h * .62, w * .42, h * .5); c.quadraticCurveTo(w * .55, h * .44, w * .7, h * .55); c.quadraticCurveTo(w * .85, h * .62, w, h * .6); c.lineTo(w, h * .7); c.lineTo(0, h * .7); c.fill();
        glow(c, w * .52, h * .43, 30 * u, 'rgba(255,215,120,.7)');
        stupa(c, w * .52, h * .455, h * .06);
        c.fillStyle = '#7A2B2B'; c.fillRect(0, h * .655, w, h * .05);
        for (let x = 0; x < w; x += 12 * u) c.fillRect(x, h * .645, 7 * u, h * .012);
        pyatthat(c, w * .5, h * .66, h * .2, '#3B1F1A', '#B23A3A');
        pyatthat(c, w * .12, h * .66, h * .08, '#3B1F1A', '#B23A3A'); pyatthat(c, w * .88, h * .66, h * .08, '#3B1F1A', '#B23A3A');
        for (let x = w * .04; x < w; x += w * .08) { glow(c, x, h * .68, 7 * u, 'rgba(255,200,100,.9)'); }
      };
      scene();
      fillRect(c, 0, h * .705, w, h * .295, vgrad(c, w, h * .705, h, ['#3A3A72', '#0D1638']));
      reflect(c, w, h, h * .705, scene, .35);
      ripples(c, w, h * .72, h, 17, 'rgba(255,210,150,.3)', u);
    }},
    { id: 'inle', name: 'Inle Lake', my: 'အင်းလေး', text: '#14425A', draw(c, w, h) {
      const u = w / 360;
      fillRect(c, 0, 0, w, h, vgrad(c, w, 0, h * .6, ['#7CC8F0', '#CDEBF7', '#FFF1D0']));
      glow(c, w * .3, h * .5, w * .4, 'rgba(255,240,200,.9)'); circle(c, w * .3, h * .5, 26 * u, '#FFF6DC');
      cloud(c, w * .7, h * .18, 22 * u, 'rgba(255,255,255,.85)'); cloud(c, w * .2, h * .26, 16 * u, 'rgba(255,255,255,.75)');
      hills(c, w, h * .5, h * .06, 9, '#9DB4C8', h * .6);
      hills(c, w, h * .56, h * .04, 4, '#6F8BA6', h * .6);
      const scene = () => {
        [[.06, .6], [.16, .6]].forEach(([fx, fy]) => {
          c.fillStyle = '#6B4A35'; for (let i = 0; i < 4; i++) c.fillRect(w * fx + i * 8 * u, h * fy - 4 * u, 2 * u, 14 * u);
          c.fillStyle = '#8A6448'; c.fillRect(w * fx - 4 * u, h * fy - 22 * u, 34 * u, 18 * u);
          c.fillStyle = '#4E342E'; c.beginPath(); c.moveTo(w * fx - 8 * u, h * fy - 22 * u); c.lineTo(w * fx + 13 * u, h * fy - 38 * u); c.lineTo(w * fx + 34 * u, h * fy - 22 * u); c.fill();
        });
        const bx = w * .6, by = h * .7;
        c.fillStyle = '#2B2420';
        c.beginPath(); c.moveTo(bx - 70 * u, by - 4 * u); c.quadraticCurveTo(bx, by + 8 * u, bx + 70 * u, by - 6 * u); c.lineTo(bx + 66 * u, by); c.quadraticCurveTo(bx, by + 10 * u, bx - 66 * u, by); c.fill();
        c.strokeStyle = '#2B2420'; c.lineWidth = 3 * u; c.lineCap = 'round';
        const fx = bx + 30 * u, fy = by - 2 * u;
        c.beginPath(); c.moveTo(fx, fy); c.lineTo(fx + 2 * u, fy - 34 * u); c.lineTo(fx - 2 * u, fy - 60 * u); c.stroke();
        c.beginPath(); c.moveTo(fx + 2 * u, fy - 34 * u); c.lineTo(fx + 16 * u, fy - 26 * u); c.lineTo(fx + 6 * u, fy - 16 * u); c.stroke();
        c.beginPath(); c.moveTo(fx - 2 * u, fy - 50 * u); c.lineTo(fx - 20 * u, fy - 40 * u); c.stroke();
        circle(c, fx - 2 * u, fy - 66 * u, 6 * u, '#2B2420');
        c.lineWidth = 2 * u; c.beginPath(); c.moveTo(fx + 10 * u, fy - 80 * u); c.lineTo(fx + 14 * u, fy + 8 * u); c.stroke();
        c.lineWidth = 2 * u; c.beginPath(); c.moveTo(fx - 26 * u, fy - 74 * u); c.lineTo(fx - 50 * u, fy); c.lineTo(fx - 10 * u, fy); c.closePath(); c.stroke();
        c.lineWidth = .8 * u; c.strokeStyle = 'rgba(43,36,32,.7)';
        for (let i = 1; i < 6; i++) { c.beginPath(); c.moveTo(fx - 26 * u, fy - 74 * u); c.lineTo(fx - 50 * u + i * 40 / 6 * u, fy); c.stroke(); }
        for (let i = 1; i < 5; i++) { const t = i / 5; c.beginPath(); c.moveTo(fx - 26 * u - 24 * u * t, fy - 74 * u + 74 * u * t); c.lineTo(fx - 26 * u + 16 * u * t, fy - 74 * u + 74 * u * t); c.stroke(); }
      };
      fillRect(c, 0, h * .6, w, h * .4, vgrad(c, w, h * .6, h, ['#9FD3E6', '#3A86A8', '#164E6E']));
      [[.05, .78, .3], [.55, .86, .4], [.2, .93, .25]].forEach(([fx, fy, fw]) => {
        c.fillStyle = 'rgba(70,120,60,.75)'; c.beginPath(); c.ellipse(w * fx + w * fw / 2, h * fy, w * fw / 2, 5 * u, 0, 0, 7); c.fill();
        for (let i = 0; i < 8; i++) circle(c, w * fx + i * w * fw / 8 + 6 * u, h * fy - 3 * u, 4 * u, i % 3 ? '#5E9B4B' : '#F48FB1');
      });
      scene();
      reflect(c, w, h, h * .705, () => { c.save(); c.globalAlpha = 1; scene(); c.restore(); }, .25);
      ripples(c, w, h * .62, h, 23, 'rgba(255,255,255,.45)', u);
      birds(c, [[w * .55, h * .3, 7 * u], [w * .6, h * .27, 5 * u], [w * .66, h * .31, 6 * u]], 'rgba(40,60,80,.7)', u);
    }},
    { id: 'goldenrock', name: 'Golden Rock', my: 'ကျိုက်ထီးရိုး', text: '#FFF1F6', draw(c, w, h) {
      const u = w / 360;
      fillRect(c, 0, 0, w, h, vgrad(c, w, 0, h * .7, ['#3B2A78', '#8E5BB5', '#F2A7C3', '#FFD9C7']));
      stars(c, w, h * .25, 30, 31, .7);
      cloud(c, w * .2, h * .2, 20 * u, 'rgba(255,255,255,.3)'); cloud(c, w * .82, h * .28, 16 * u, 'rgba(255,255,255,.3)');
      c.fillStyle = '#4A3266'; c.beginPath(); c.moveTo(0, h); c.lineTo(0, h * .74); c.quadraticCurveTo(w * .25, h * .67, w * .44, h * .625); c.lineTo(w * .68, h * .615); c.quadraticCurveTo(w * .74, h * .7, w * .82, h); c.closePath(); c.fill();
      c.fillStyle = '#5E4282'; c.beginPath(); c.moveTo(w * .44, h * .625); c.lineTo(w * .68, h * .615); c.quadraticCurveTo(w * .6, h * .66, w * .4, h * .66); c.closePath(); c.fill();
      const rx = w * .57, rr = w * .17, ry = h * .617 - rr * .78;
      glow(c, rx, ry, w * .4, 'rgba(255,215,120,.6)');
      c.save(); c.translate(rx, ry); c.rotate(-.2);
      const g = c.createRadialGradient(-rr * .3, -rr * .4, rr * .1, 0, 0, rr * 1.1);
      g.addColorStop(0, '#FFF0A8'); g.addColorStop(.5, '#F2B829'); g.addColorStop(1, '#9A6410');
      c.fillStyle = g; c.beginPath(); c.ellipse(0, 0, rr, rr * .82, 0, 0, 7); c.fill(); c.restore();
      stupa(c, rx - 4 * u, ry - rr * .72, h * .09);
      for (let i = 0; i < 5; i++) cloud(c, w * (i * .25), h * (.84 + (i % 2) * .03), 44 * u, i % 2 ? 'rgba(255,230,240,.9)' : 'rgba(255,245,250,.95)');
      fillRect(c, 0, h * .88, w, h * .12, 'rgba(255,240,246,.95)');
    }},
    { id: 'sule', name: 'Yangon Night', my: 'ရန်ကုန်', text: '#FFE9B0', draw(c, w, h) {
      const u = w / 360;
      fillRect(c, 0, 0, w, h, vgrad(c, w, 0, h, ['#070B22', '#17204F', '#3A2A63', '#151633']));
      stars(c, w, h * .5, 120, 41);
      const R = rng(44);
      let x = 0;
      while (x < w) {
        const bw = (24 + R() * 40) * u, bh = h * (.12 + R() * .22), top = h * .74 - bh;
        fillRect(c, x, top, bw - 2 * u, bh, R() < .5 ? '#1F2552' : '#262C5E');
        for (let wy = top + 8 * u; wy < h * .72; wy += 9 * u) for (let wx = x + 4 * u; wx < x + bw - 8 * u; wx += 8 * u)
          if (R() < .45) fillRect(c, wx, wy, 4 * u, 5 * u, R() < .7 ? 'rgba(255,214,120,.9)' : 'rgba(170,220,255,.8)');
        x += bw;
      }
      glow(c, w * .5, h * .62, w * .4, 'rgba(255,200,90,.55)');
      stupa(c, w * .5, h * .76, h * .3);
      fillRect(c, 0, h * .755, w, h * .245, vgrad(c, w, h * .755, h, ['#232448', '#0A0C20']));
      c.lineCap = 'round';
      for (let i = 0; i < 14; i++) {
        const y = h * (.8 + i * .013), red = i % 2;
        c.strokeStyle = red ? `rgba(255,80,80,${.5 + R() * .4})` : `rgba(255,240,200,${.5 + R() * .4})`;
        c.lineWidth = (1 + R() * 1.6) * u;
        c.beginPath(); c.moveTo(-10, y + 20 * u); c.bezierCurveTo(w * .3, y - 16 * u, w * .7, y - 16 * u, w + 10, y + 20 * u); c.stroke();
      }
    }},
  ];
  return { list, stupa, rng };
})();
