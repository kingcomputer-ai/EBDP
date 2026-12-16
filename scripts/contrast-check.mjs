// scripts/contrast-check.mjs — usage: node scripts/contrast-check.mjs <token-file.css>
import fs from "fs";

const file = process.argv[2] || process.env.TOKEN_FILE;
if (!file || !fs.existsSync(file)) { console.log("CONTRAST: pass the token CSS file path"); process.exit(2); }
const css = fs.readFileSync(file, "utf8").replace(/\/\*[\s\S]*?\*\//g, "");

const norm = (s) => s.replace(/\s+/g, "").replace(/'/g, '"');
const blocks = new Map();
for (const m of css.matchAll(/([^{}]+)\{([^}]*)\}/g)) {
  const vars = {};
  for (const d of m[2].matchAll(/(--[\w-]+)\s*:\s*([^;]+);/g)) vars[d[1]] = d[2].trim();
  const sel = norm(m[1]);
  blocks.set(sel, { ...(blocks.get(sel) || {}), ...vars });
}
const get = (sel) => blocks.get(norm(sel)) || {};
const ramps = [...blocks.keys()].map((k) => k.match(/^\[data-ramp="([\w-]+)"\]$/)).filter(Boolean).map((m) => m[1]);

const themes = [
  ["neutral light", { ...get(":root") }, false],
  ["neutral dark", { ...get(":root"), ...get('[data-theme="dark"]') }, true],
];
for (const r of ramps) {
  themes.push([`${r} light`, { ...get(":root"), ...get(`[data-ramp="${r}"]`) }, false]);
  themes.push([`${r} dark`, { ...get(":root"), ...get('[data-theme="dark"]'), ...get(`[data-ramp="${r}"]`), ...get(`[data-ramp="${r}"][data-theme="dark"]`) }, true]);
}

const hex = (v) => { const m = /^#([0-9a-f]{6})$/i.exec((v || "").trim()); return m ? [0, 2, 4].map((i) => parseInt(m[1].slice(i, i + 2), 16)) : null; };
const lum = ([r, g, b]) => { const f = (c) => ((c /= 255) <= 0.03928 ? c / 12.92 : ((c + 0.055) / 1.055) ** 2.4); return 0.2126 * f(r) + 0.7152 * f(g) + 0.0722 * f(b); };
const ratio = (a, b) => { const [x, y] = [lum(a), lum(b)].sort((p, q) => q - p); return (x + 0.05) / (y + 0.05); };

const SURF = ["--bg", "--surface-1", "--surface-2", "--surface-3"];
let fails = 0;
const report = [];
for (const [name, v, dark] of themes) {
  const rows = [];
  const need = (token, min, on = SURF) => {
    const fg = hex(v[token]);
    if (!fg) { fails++; return rows.push(`  FAIL ${token} missing or not #rrggbb`); }
    let worst = Infinity, where = "";
    for (const s of on) { const bg = hex(v[s]); if (!bg) continue; const r = ratio(fg, bg); if (r < worst) [worst, where] = [r, s]; }
    if (worst === Infinity) { fails++; return rows.push(`  FAIL ${token} target surface missing (${on.join(", ")})`); }
    const ok = worst >= min; if (!ok) fails++;
    rows.push(`  ${ok ? "ok  " : "FAIL"} ${token} ${v[token]} worst ${worst.toFixed(2)}:1 on ${where} (need ${min})`);
  };
  need("--text-1", 13); need("--text-2", 4.5); need("--text-3", 4.5); need("--border-control", 3);
  need("--danger", 4.5); need("--warning", 4.5);
  need("--text-1", 4.5, ["--selected"]); need("--text-2", 4.5, ["--selected"]);
  need("--brand", 3, ["--bg", "--surface-1"]); need("--on-brand", 4.5, ["--brand"]);
  const cap = name.startsWith("neutral") ? 0 : dark ? 12 : 16;
  for (const s of SURF) {
    const c = hex(v[s]); if (!c) continue;
    const spread = Math.max(...c) - Math.min(...c);
    if (spread > cap) { fails++; rows.push(`  FAIL ${s} ${v[s]} channel spread ${spread} > ${cap}`); }
  }
  report.push(`[${name}]`, ...rows);
}
console.log(report.join("\n"));
console.log(`\nCONTRAST: themes=${themes.length} failures=${fails}`);
process.exit(fails ? 1 : 0);
