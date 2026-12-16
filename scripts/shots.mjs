// scripts/shots.mjs — usage: node scripts/shots.mjs <url-or-html-file> [outDir=design-shots]
import { chromium } from "playwright";
import fs from "fs";
import path from "path";
import { pathToFileURL } from "url";

const [target, out = "design-shots"] = process.argv.slice(2);
if (!target) { console.log("SHOTS: pass a URL or an .html file"); process.exit(2); }
const url = /^(https?|file):/i.test(target) ? target : pathToFileURL(path.resolve(target)).href;
fs.mkdirSync(out, { recursive: true });

const browser = await chromium.launch();
const res = [];
let bad = 0;
for (const w of [360, 768, 1024, 1440]) {
  const page = await browser.newPage({ viewport: { width: w, height: 900 } });
  await page.goto(url, { waitUntil: "networkidle" }).catch(() => {});
  const sw = await page.evaluate(() => document.documentElement.scrollWidth);
  if (sw > w) bad++;
  await page.screenshot({ path: path.join(out, `w${w}.png`), fullPage: true });
  res.push(`${w}:${sw > w ? `OVERFLOW(${sw}px)` : "ok"}`);
  await page.close();
}
await browser.close();
console.log(`SHOTS: ${res.join(" ")} -> ${out}/`);
process.exit(bad ? 1 : 0);
