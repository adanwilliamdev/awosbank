// Recaptura os prints do README a partir da aplicação rodando (perfil dev).
//   docker compose up -d --build
//   npm i --no-save playwright && npx playwright install chromium
//   node tools/screenshots.mjs
import { chromium } from 'playwright';

const BASE = process.env.BASE_URL ?? 'http://localhost:8080';
const DIR = new URL('../docs/screenshots/', import.meta.url).pathname;

const browser = await chromium.launch();
const page = await browser.newPage({ viewport: { width: 1280, height: 800 }, deviceScaleFactor: 2 });

async function capturar(rota, nome, fullPage = false) {
    if (rota) await page.goto(BASE + rota);
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(1200); // animação do gráfico
    await page.screenshot({ path: `${DIR}${nome}.png`, fullPage });
}

await capturar('/login', 'login');
await page.fill('#inputEmail', 'cliente@carrancabank.com');
await page.fill('#inputSenha', '123456');
await page.click('#loginForm button[type=submit]');
await page.waitForURL('**/dashboard');
await capturar(null, 'dashboard', true);
const codigo = (await page.locator('.recibo-btn').first().getAttribute('onclick'))?.match(/CMP-\w+/)?.[0];
await capturar('/extrato', 'extrato');
await capturar('/pix', 'pix');
await capturar('/auditoria', 'atividade');
if (codigo) await capturar(`/comprovante/${codigo}`, 'comprovante');

await browser.close();
