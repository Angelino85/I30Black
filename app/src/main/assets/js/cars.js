// ================= CATALOGO DE 26 CARROS (ELETRICOS ATUAIS + ESPORTIVOS + POPULARES) =================
window.CAR_CATALOG = [
  // --- REAL HD PHOTO ---
  { id: 'i30', name: 'Hyundai i30', brand: 'Hyundai', cat: 'hatch', ev: false, photo: true, desc: 'Hatch Esportivo · Fotos Reais HD' },

  // --- ELETRICOS ATUAIS (10 MODELOS EV) ---
  { id: 'byd_dolphin', name: 'BYD Dolphin', brand: 'BYD', cat: 'ev', ev: true, shape: 'ev_hatch', desc: '100% Elétrico · Urbano Moderno' },
  { id: 'byd_dolphin_mini', name: 'BYD Dolphin Mini', brand: 'BYD', cat: 'ev', ev: true, shape: 'ev_mini', desc: '100% Elétrico · Compacto Ágil' },
  { id: 'byd_seal', name: 'BYD Seal', brand: 'BYD', cat: 'ev', ev: true, shape: 'ev_coupe', desc: '100% Elétrico · Sedã Esportivo 531cv' },
  { id: 'byd_yuan', name: 'BYD Yuan Plus', brand: 'BYD', cat: 'ev', ev: true, shape: 'ev_suv', desc: '100% Elétrico · SUV Tecnológico' },
  { id: 'chery_icar', name: 'Caoa Chery iCar', brand: 'Caoa Chery', cat: 'ev', ev: true, shape: 'micro_ev', desc: '100% Elétrico · Subcompacto Urbano' },
  { id: 'gwm_ora', name: 'GWM Ora 03 GT', brand: 'GWM', cat: 'ev', ev: true, shape: 'retro_ev', desc: '100% Elétrico · Retrô Futurista' },
  { id: 'tesla_m3', name: 'Tesla Model 3', brand: 'Tesla', cat: 'ev', ev: true, shape: 'ev_sedan', desc: '100% Elétrico · Performance' },
  { id: 'cybertruck', name: 'Tesla Cybertruck', brand: 'Tesla', cat: 'ev', ev: true, shape: 'cybertruck', desc: '100% Elétrico · Aço Inox Futurista' },
  { id: 'volvo_ex30', name: 'Volvo EX30', brand: 'Volvo', cat: 'ev', ev: true, shape: 'ev_suv', desc: '100% Elétrico · SUV Escandinavo' },
  { id: 'taycan', name: 'Porsche Taycan', brand: 'Porsche', cat: 'ev', ev: true, shape: 'super_ev', desc: '100% Elétrico · Superesportivo' },

  // --- HATCHES, SEDAS, SUVS & ESPORTIVOS (15 MODELOS) ---
  { id: 'civic_g8', name: 'Honda Civic G8', brand: 'Honda', cat: 'sedan', ev: false, shape: 'sedan_low', desc: 'Sedã Rebaixado · Clássico' },
  { id: 'civic_typer', name: 'Honda Civic Type R', brand: 'Honda', cat: 'sport', ev: false, shape: 'sedan_wing', desc: 'Esportivo · Turbo VTEC' },
  { id: 'golf_gti', name: 'VW Golf GTI', brand: 'Volkswagen', cat: 'hatch', ev: false, shape: 'hot_hatch', desc: 'Hot Hatch · Friso GTI' },
  { id: 'jetta_gli', name: 'VW Jetta GLI', brand: 'Volkswagen', cat: 'sedan', ev: false, shape: 'sedan_low', desc: 'Sedã Turbo · 231cv' },
  { id: 'nivus_gts', name: 'VW Nivus GTS', brand: 'Volkswagen', cat: 'suv', ev: false, shape: 'suv_coupe', desc: 'SUV Cupê · Esportivo' },
  { id: 'corolla_gr', name: 'Toyota GR Corolla', brand: 'Toyota', cat: 'hatch', ev: false, shape: 'hot_hatch', desc: 'Rally Hatch · 304cv AWD' },
  { id: 'gtr_r35', name: 'Nissan GT-R R35', brand: 'Nissan', cat: 'sport', ev: false, shape: 'coupe_wing', desc: 'Godzilla · V6 Biturbo' },
  { id: 'lancer_evo', name: 'Mitsubishi Lancer Evo X', brand: 'Mitsubishi', cat: 'sport', ev: false, shape: 'sedan_wing', desc: 'Rally Legend · Turbo AWD' },
  { id: 'bmw_m3', name: 'BMW M3 Competition', brand: 'BMW', cat: 'sport', ev: false, shape: 'sedan_low', desc: 'Sedã M · 510cv' },
  { id: 'audi_rs6', name: 'Audi RS6 Avant', brand: 'Audi', cat: 'sport', ev: false, shape: 'wagon', desc: 'Perua V8 Biturbo · 600cv' },
  { id: 'porsche_911', name: 'Porsche 911 GT3', brand: 'Porsche', cat: 'sport', ev: false, shape: 'super_wing', desc: 'Cupê Pista · Aspirado' },
  { id: 'camaro_ss', name: 'Chevrolet Camaro SS', brand: 'Chevrolet', cat: 'sport', ev: false, shape: 'muscle', desc: 'Muscle Car · V8 6.2' },
  { id: 'mustang_gt', name: 'Ford Mustang GT', brand: 'Ford', cat: 'sport', ev: false, shape: 'muscle', desc: 'Fastback · V8 Coyote' },
  { id: 'pulse_abarth', name: 'Fiat Pulse Abarth', brand: 'Fiat', cat: 'suv', ev: false, shape: 'suv_compact', desc: 'SUV Esportivo · Turbo 270' },
  { id: 'compass', name: 'Jeep Compass', brand: 'Jeep', cat: 'suv', ev: false, shape: 'suv_boxy', desc: 'SUV Médio · Blackhawk' }
];

window.CAR_SHAPES = {
  ev_hatch: {
    body: 'M 86,252 L 116,196 L 204,174 L 310,118 L 535,118 L 622,158 L 664,218 L 664,254 L 615,262 L 574,262 A 60,60 0 0,0 454,262 L 260,262 A 60,60 0 0,0 140,262 L 94,260 Z',
    glass: 'M 228,172 L 318,128 L 522,128 L 594,172 Z',
    wing: '', hlX: 106, hlY: 214, w1: [200, 256], w2: [514, 256], wr: 52, ledBar: true
  },
  ev_mini: {
    body: 'M 122,252 L 146,196 L 222,174 L 308,118 L 508,118 L 584,158 L 624,218 L 624,254 L 582,262 L 552,262 A 56,56 0 0,0 440,262 L 284,262 A 56,56 0 0,0 172,262 L 130,260 Z',
    glass: 'M 244,172 L 316,128 L 496,128 L 560,172 Z',
    wing: 'M 508,118 L 562,114 L 558,126 L 508,128 Z', hlX: 138, hlY: 214, w1: [228, 258], w2: [496, 258], wr: 48, ledBar: true
  },
  micro_ev: {
    body: 'M 158,252 L 178,194 L 240,172 L 304,104 L 490,104 L 556,148 L 584,212 L 584,254 L 548,262 L 528,262 A 52,52 0 0,0 424,262 L 312,262 A 52,52 0 0,0 208,262 L 166,260 Z',
    glass: 'M 256,170 L 312,116 L 478,116 L 534,168 Z',
    wing: '', hlX: 170, hlY: 210, w1: [260, 260], w2: [476, 260], wr: 46, ledBar: true
  },
  retro_ev: {
    body: 'M 94,252 C 102,202 138,180 205,172 C 265,120 340,112 465,114 C 555,116 618,158 654,218 L 656,254 L 608,262 L 570,262 A 58,58 0 0,0 454,262 L 260,262 A 58,58 0 0,0 144,262 L 100,260 Z',
    glass: 'M 226,170 C 276,128 345,124 462,126 C 535,128 576,154 598,172 Z',
    wing: '', hlX: 118, hlY: 206, w1: [202, 256], w2: [512, 256], wr: 52, ledBar: false
  },
  ev_coupe: {
    body: 'M 64,250 L 114,200 L 222,174 L 348,118 L 508,118 L 628,170 L 688,194 L 692,250 L 636,262 L 580,262 A 62,62 0 0,0 456,262 L 258,262 A 62,62 0 0,0 134,262 L 74,260 Z',
    glass: 'M 244,172 L 352,126 L 496,126 L 594,172 Z',
    wing: '', hlX: 96, hlY: 218, w1: [196, 256], w2: [518, 256], wr: 54, ledBar: true
  },
  ev_sedan: {
    body: 'M 70,250 L 116,200 L 216,174 L 336,118 L 498,118 L 618,172 L 682,196 L 686,250 L 632,262 L 578,262 A 62,62 0 0,0 454,262 L 258,262 A 62,62 0 0,0 134,262 L 78,260 Z',
    glass: 'M 238,172 L 340,126 L 488,126 L 586,172 Z',
    wing: '', hlX: 98, hlY: 216, w1: [196, 256], w2: [516, 256], wr: 54, ledBar: true
  },
  ev_suv: {
    body: 'M 72,248 L 104,186 L 208,166 L 306,104 L 552,104 L 636,148 L 676,204 L 676,250 L 622,258 L 584,258 A 66,66 0 0,0 452,258 L 266,258 A 66,66 0 0,0 134,258 L 80,256 Z',
    glass: 'M 230,164 L 314,114 L 542,114 L 608,164 Z',
    wing: '', hlX: 96, hlY: 204, w1: [200, 254], w2: [518, 254], wr: 58, ledBar: true
  },
  cybertruck: {
    body: 'M 56,238 L 94,182 L 352,96 L 688,158 L 696,244 L 642,254 L 594,254 A 68,68 0 0,0 458,254 L 264,254 A 68,68 0 0,0 128,254 L 64,250 Z',
    glass: 'M 218,152 L 352,108 L 520,138 L 512,164 L 222,164 Z',
    wing: '', hlX: 84, hlY: 194, w1: [196, 252], w2: [526, 252], wr: 60, ledBar: true, angular: true
  },
  super_ev: {
    body: 'M 54,252 L 116,204 L 230,178 L 364,126 L 516,126 L 634,174 L 696,198 L 698,252 L 642,262 L 584,262 A 62,62 0 0,0 460,262 L 254,262 A 62,62 0 0,0 130,262 L 64,260 Z',
    glass: 'M 254,176 L 368,134 L 504,134 L 594,176 Z',
    wing: '', hlX: 92, hlY: 222, w1: [192, 258], w2: [522, 258], wr: 54, ledBar: true
  },
  sedan_low: {
    body: 'M 75,248 L 115,200 L 210,178 L 320,122 L 495,120 L 615,175 L 675,195 L 688,248 L 635,260 L 580,260 A 62,62 0 0,0 456,260 L 258,260 A 62,62 0 0,0 134,260 L 82,258 Z',
    glass: 'M 235,178 L 328,132 L 485,130 L 575,176 Z',
    wing: '', hlX: 98, hlY: 218, w1: [196, 256], w2: [518, 256], wr: 54, ledBar: false
  },
  sedan_wing: {
    body: 'M 75,248 L 115,200 L 210,178 L 320,122 L 495,120 L 615,175 L 675,195 L 688,248 L 635,260 L 580,260 A 62,62 0 0,0 456,260 L 258,260 A 62,62 0 0,0 134,260 L 82,258 Z',
    glass: 'M 235,178 L 328,132 L 485,130 L 575,176 Z',
    wing: 'M 632,175 L 684,148 L 692,158 L 644,186 Z', hlX: 98, hlY: 218, w1: [196, 256], w2: [518, 256], wr: 54, ledBar: false
  },
  hot_hatch: {
    body: 'M 88,248 L 118,195 L 212,176 L 312,114 L 545,112 L 620,145 L 664,210 L 666,252 L 620,260 L 578,260 A 62,62 0 0,0 454,260 L 260,260 A 62,62 0 0,0 136,260 L 92,258 Z',
    glass: 'M 236,174 L 320,124 L 534,122 L 594,174 Z',
    wing: 'M 545,112 L 605,108 L 600,120 L 545,122 Z', hlX: 108, hlY: 216, w1: [198, 256], w2: [516, 256], wr: 54, ledBar: false, gtiStripe: true
  },
  coupe_wing: {
    body: 'M 65,248 L 112,202 L 222,176 L 348,122 L 515,122 L 625,172 L 690,192 L 696,248 L 638,260 L 580,260 A 62,62 0 0,0 456,260 L 258,260 A 62,62 0 0,0 134,260 L 74,258 Z',
    glass: 'M 248,174 L 352,130 L 502,130 L 580,174 Z',
    wing: 'M 642,176 L 698,144 L 706,154 L 656,184 Z', hlX: 92, hlY: 220, w1: [196, 256], w2: [518, 256], wr: 54, ledBar: false
  },
  super_wing: {
    body: 'M 58,252 L 114,206 L 228,178 C 308,126 392,118 498,128 L 624,174 L 694,198 L 696,252 L 640,262 L 582,262 A 62,62 0 0,0 458,262 L 256,262 A 62,62 0 0,0 132,262 L 66,260 Z',
    glass: 'M 252,176 C 320,132 396,128 490,136 L 578,174 Z',
    wing: 'M 626,174 L 694,132 L 704,142 L 642,182 Z', hlX: 94, hlY: 222, w1: [194, 258], w2: [520, 258], wr: 54, ledBar: false
  },
  muscle: {
    body: 'M 60,248 L 88,194 L 252,176 L 356,122 L 518,124 L 632,174 L 692,186 L 694,248 L 638,260 L 580,260 A 62,62 0 0,0 456,260 L 258,260 A 62,62 0 0,0 134,260 L 68,258 Z',
    glass: 'M 272,174 L 364,132 L 506,132 L 588,174 Z',
    wing: 'M 656,178 L 702,168 L 704,178 L 662,186 Z', hlX: 84, hlY: 212, w1: [196, 256], w2: [518, 256], wr: 56, ledBar: false
  },
  wagon: {
    body: 'M 66,248 L 106,198 L 214,174 L 324,116 L 580,116 L 654,154 L 684,206 L 684,250 L 632,260 L 580,260 A 62,62 0 0,0 456,260 L 258,260 A 62,62 0 0,0 134,260 L 74,258 Z',
    glass: 'M 238,172 L 330,126 L 568,126 L 630,172 Z',
    wing: 'M 580,116 L 632,114 L 626,126 L 580,126 Z', hlX: 94, hlY: 216, w1: [196, 256], w2: [518, 256], wr: 54, ledBar: true
  },
  suv_coupe: {
    body: 'M 74,248 L 106,188 L 210,168 L 320,108 L 515,108 L 632,160 L 676,204 L 676,250 L 622,258 L 584,258 A 66,66 0 0,0 452,258 L 266,258 A 66,66 0 0,0 134,258 L 82,256 Z',
    glass: 'M 234,166 L 326,118 L 506,118 L 602,166 Z',
    wing: '', hlX: 98, hlY: 204, w1: [200, 254], w2: [518, 254], wr: 58, ledBar: true
  },
  suv_compact: {
    body: 'M 86,248 L 116,188 L 212,166 L 308,106 L 542,106 L 622,150 L 664,204 L 664,250 L 614,258 L 578,258 A 64,64 0 0,0 450,258 L 268,258 A 64,64 0 0,0 140,258 L 94,256 Z',
    glass: 'M 232,164 L 314,116 L 532,116 L 598,164 Z',
    wing: 'M 542,106 L 594,104 L 590,116 L 542,116 Z', hlX: 108, hlY: 204, w1: [204, 254], w2: [514, 254], wr: 56, ledBar: false
  },
  suv_boxy: {
    body: 'M 72,248 L 96,180 L 204,164 L 296,98 L 568,98 L 642,138 L 674,196 L 674,250 L 622,258 L 586,258 A 66,66 0 0,0 454,258 L 266,258 A 66,66 0 0,0 134,258 L 80,256 Z',
    glass: 'M 224,162 L 304,108 L 558,108 L 620,162 Z',
    wing: '', hlX: 90, hlY: 198, w1: [200, 254], w2: [520, 254], wr: 58, ledBar: false
  }
};

window.renderVectorCarSVG = function (carId, bodyHex, caliperHex, lightsOn, prefix) {
  const item = window.CAR_CATALOG.find(c => c.id === carId) || window.CAR_CATALOG[1];
  const p = window.CAR_SHAPES[item.shape] || window.CAR_SHAPES.sedan_low;
  const idPre = prefix || 'home';
  const fillHex = (item.id === 'cybertruck' && bodyHex === '#161b26') ? '#94a3b8' : bodyHex;

  const wheel = (cx, cy, r, wid) => `
    <g transform="translate(${cx},${cy})">
      <circle r="${r}" fill="#0b0f17" stroke="#1e293b" stroke-width="5"/>
      <circle r="${Math.round(r*0.72)}" fill="#162033" stroke="#94a3b8" stroke-width="2.5"/>
      <path d="M ${Math.round(r*0.26)},-${Math.round(r*0.44)} A ${Math.round(r*0.52)},${Math.round(r*0.52)} 0 0,1 ${Math.round(r*0.48)},${Math.round(r*0.25)} L ${Math.round(r*0.26)},${Math.round(r*0.18)} A ${Math.round(r*0.3)},${Math.round(r*0.3)} 0 0,0 ${Math.round(r*0.14)},-${Math.round(r*0.26)} Z" fill="${caliperHex}"/>
      <g id="${idPre}_${wid}">
        <line x1="0" y1="-${Math.round(r*0.66)}" x2="0" y2="${Math.round(r*0.66)}" stroke="#e2e8f0" stroke-width="4.5" stroke-linecap="round"/>
        <line x1="-${Math.round(r*0.56)}" y1="-${Math.round(r*0.33)}" x2="${Math.round(r*0.56)}" y2="${Math.round(r*0.33)}" stroke="#e2e8f0" stroke-width="4.5" stroke-linecap="round"/>
        <line x1="-${Math.round(r*0.56)}" y1="${Math.round(r*0.33)}" x2="${Math.round(r*0.56)}" y2="-${Math.round(r*0.33)}" stroke="#e2e8f0" stroke-width="4.5" stroke-linecap="round"/>
        <circle r="${Math.round(r*0.17)}" fill="#0f172a" stroke="#cbd5e1" stroke-width="2"/>
      </g>
    </g>`;

  const hlGlow = lightsOn ? `
    <polygon points="${p.hlX},${p.hlY} ${p.hlX-125},${p.hlY+42} ${p.hlX-105},${p.hlY+90} ${p.hlX+12},${p.hlY+14}" fill="url(#${idPre}_vBeam)"/>
    <ellipse cx="${p.hlX}" cy="${p.hlY}" rx="18" ry="10" fill="#ffffff" filter="url(#${idPre}_vGlow)"/>
    <line x1="${p.hlX-46}" y1="${p.hlY}" x2="${p.hlX+46}" y2="${p.hlY}" stroke="#e0f7ff" stroke-width="2.8" filter="url(#${idPre}_vGlow)"/>
  ` : `<ellipse cx="${p.hlX}" cy="${p.hlY}" rx="13" ry="7" fill="#cbd5e1" opacity="0.7"/>`;

  const evBadge = item.ev ? `<g transform="translate(310, 206)"><rect x="0" y="0" width="32" height="14" rx="7" fill="#00f0ff" opacity="0.22" stroke="#00f0ff" stroke-width="1"/><text x="16" y="10.5" text-anchor="middle" fill="#7dd3fc" font-size="9" font-weight="900">EV ⚡</text></g>` : '';
  const ledStrip = p.ledBar ? `<line x1="${p.hlX+18}" y1="${p.hlY+2}" x2="${p.hlX+58}" y2="${p.hlY-3}" stroke="${lightsOn ? '#e0f7ff' : '#94a3b8'}" stroke-width="3" stroke-linecap="round"/>` : '';

  return `
    <defs>
      <linearGradient id="${idPre}_vPaint" x1="0" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#ffffff" stop-opacity="${p.angular ? '0.62' : '0.45'}"/>
        <stop offset="30%" stop-color="${fillHex}"/>
        <stop offset="78%" stop-color="${fillHex}"/>
        <stop offset="100%" stop-color="#05070e"/>
      </linearGradient>
      <linearGradient id="${idPre}_vGlass" x1="0" y1="0" x2="1" y2="1">
        <stop offset="0%" stop-color="#38bdf8" stop-opacity="0.45"/>
        <stop offset="48%" stop-color="#0f172a" stop-opacity="0.92"/>
        <stop offset="100%" stop-color="#020617" stop-opacity="0.98"/>
      </linearGradient>
      <linearGradient id="${idPre}_vBeam" x1="1" y1="0" x2="0" y2="1">
        <stop offset="0%" stop-color="#ffffff" stop-opacity="0.68"/>
        <stop offset="100%" stop-color="#38bdf8" stop-opacity="0"/>
      </linearGradient>
      <filter id="${idPre}_vGlow" x="-60%" y="-60%" width="220%" height="220%">
        <feGaussianBlur stdDeviation="5.5" result="b"/><feMerge><feMergeNode in="b"/><feMergeNode in="SourceGraphic"/></feMerge>
      </filter>
    </defs>
    ${p.wing ? `<path d="${p.wing}" fill="${fillHex}" stroke="rgba(255,255,255,0.28)" stroke-width="2"/>` : ''}
    <path d="${p.body}" fill="${fillHex}"/>
    <path d="${p.body}" fill="url(#${idPre}_vPaint)" stroke="rgba(255,255,255,0.36)" stroke-width="2.2"/>
    <path d="${p.glass}" fill="url(#${idPre}_vGlass)" stroke="rgba(255,255,255,0.25)" stroke-width="1.8"/>
    <line x1="245" y1="214" x2="540" y2="214" stroke="rgba(255,255,255,0.22)" stroke-width="2"/>
    ${p.gtiStripe ? '<line x1="88" y1="232" x2="132" y2="232" stroke="#ef4444" stroke-width="4"/>' : ''}
    ${ledStrip}
    ${evBadge}
    ${hlGlow}
    ${wheel(p.w1[0], p.w1[1], p.wr, 'w1')}
    ${wheel(p.w2[0], p.w2[1], p.wr, 'w2')}
  `;
};

// ================= MODO ROBO FUTURISTA (10s PARADO) =================
window.renderRobotSVG = function (bodyHex, accentHex) {
  return `
    <defs>
      <linearGradient id="rbMetal" x1="0" y1="0" x2="1" y2="1">
        <stop offset="0%" stop-color="#ffffff" stop-opacity="0.5"/>
        <stop offset="35%" stop-color="${bodyHex}"/>
        <stop offset="100%" stop-color="#090d18"/>
      </linearGradient>
      <filter id="rbGlow" x="-50%" y="-50%" width="200%" height="200%">
        <feGaussianBlur stdDeviation="5" result="b"/><feMerge><feMergeNode in="b"/><feMergeNode in="SourceGraphic"/></feMerge>
      </filter>
    </defs>
    <!-- Pernas / base mecha -->
    <polygon points="315,235 352,235 342,335 292,335" fill="url(#rbMetal)" stroke="rgba(255,255,255,0.3)" stroke-width="2"/>
    <polygon points="388,235 425,235 448,335 398,335" fill="url(#rbMetal)" stroke="rgba(255,255,255,0.3)" stroke-width="2"/>
    <!-- Joelheiras neon -->
    <rect x="306" y="276" width="32" height="8" rx="4" fill="${accentHex}" filter="url(#rbGlow)"/>
    <rect x="402" y="276" width="32" height="8" rx="4" fill="${accentHex}" filter="url(#rbGlow)"/>
    <!-- Torso / capô blindado -->
    <polygon points="285,108 455,108 430,235 310,235" fill="url(#rbMetal)" stroke="rgba(255,255,255,0.4)" stroke-width="2.5"/>
    <!-- Reator peitoral (core energético) -->
    <polygon points="344,142 396,142 384,186 356,186" fill="#050b18" stroke="${accentHex}" stroke-width="3"/>
    <circle cx="370" cy="164" r="14" fill="${accentHex}" filter="url(#rbGlow)"/>
    <circle cx="370" cy="164" r="6" fill="#ffffff"/>
    <!-- Ombros + Braços -->
    <polygon points="222,112 288,96 286,162 238,172" fill="url(#rbMetal)" stroke="rgba(255,255,255,0.35)" stroke-width="2"/>
    <polygon points="518,112 452,96 454,162 502,172" fill="url(#rbMetal)" stroke="rgba(255,255,255,0.35)" stroke-width="2"/>
    <polygon points="236,174 274,174 256,262 220,256" fill="#1e293b" stroke="${accentHex}" stroke-width="2"/>
    <polygon points="466,174 504,174 520,256 484,262" fill="#1e293b" stroke="${accentHex}" stroke-width="2"/>
    <!-- Cabeça + Visor LED -->
    <polygon points="338,44 402,44 412,96 328,96" fill="url(#rbMetal)" stroke="rgba(255,255,255,0.45)" stroke-width="2"/>
    <polygon points="342,66 365,72 342,78" fill="${accentHex}" filter="url(#rbGlow)"/>
    <polygon points="398,66 375,72 398,78" fill="${accentHex}" filter="url(#rbGlow)"/>
    <text x="370" y="346" text-anchor="middle" fill="${accentHex}" font-size="13" font-weight="900" letter-spacing="3">MODO ROBÔ ATIVO</text>
  `;
};
