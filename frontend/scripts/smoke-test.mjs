import { chromium } from "playwright";

const browser = await chromium.launch({ headless: true });
const page = await browser.newPage({ viewport: { width: 1365, height: 900 } });
const errors = [];
page.on("pageerror", (error) => errors.push(error.message));

await page.route("**/api/public/home", (route) => route.fulfill({
  status: 200,
  contentType: "application/json",
  body: JSON.stringify({
    stats: { customers: 120, verifiedTechnicians: 18, completedRepairs: 76, categories: 9 },
    categories: [{ id: 1, name: "Computer & Laptop Repair", description: "Computer services", iconClass: "bi-laptop", imageUrl: "/images/cat-computer.jpg" }],
    sidebarCategoryCounts: { "1": 5 },
    technicians: [{ id: 4, fullName: "Demo Technician", workshopName: "Demo Workshop", serviceArea: "Kebele 03", experienceYears: 5, rating: 4.8, completedJobs: 12 }],
    recentReviews: [{ id: 8, rating: 5, comment: "Excellent service", customerName: "Demo Customer", technicianName: "Demo Technician" }],
    featuredListings: [{ id: 2, technicianId: 4, technicianName: "Demo Technician", workshopName: "Demo Workshop", campaignTitle: "Laptop repair promotion" }],
    homeAds: [{ id: 3, advertiserName: "Demo Partner", title: "Partner offer", imageUrl: "/images/partner.webp", clickUrl: "/ads/click/3" }]
  })
}));

await page.route(/https:\/\/(fonts\.googleapis\.com|fonts\.gstatic\.com)\//, (route) => route.abort());
await page.goto("http://127.0.0.1:4173", { waitUntil: "domcontentloaded" });
try { await page.locator(".ebdp-hero-title").waitFor({ state: "attached", timeout: 10000 }); } catch { throw new Error(`Homepage failed to render hero. Page text: ${(await page.locator("body").innerText()).slice(0, 1500)}. Browser errors: ${errors.join("; ")}`); }
const heroTitle = (await page.locator(".ebdp-hero-title").innerText()).trim();
if (!heroTitle.includes("Find Trusted Repair Technicians")) throw new Error(`Unexpected homepage hero heading: "${heroTitle}". Page text: ${(await page.locator("body").innerText()).slice(0, 1500)}. Browser errors: ${errors.join("; ")}`);
if (!(await page.getByText("Laptop repair promotion").count())) throw new Error("Sponsored listing was not rendered");
if (!(await page.getByText("Partner offer").count())) throw new Error("Partner ad was not rendered");
await page.getByRole("button", { name: "Open repair categories" }).click();
await page.getByRole("complementary").count();
if (!(await page.locator("#categorySidebarDrawer.open").count())) throw new Error("Category drawer did not open");
await page.getByRole("button", { name: "Close categories" }).click();
await page.getByRole("button", { name: "አማ" }).click();
await page.locator(".ebdp-hero-title").waitFor();
if (!(await page.locator(".ebdp-hero-title").innerText()).includes("በደብረ ብርሃን")) throw new Error("Amharic hero heading did not switch");
const amLoginHref = await page.getByRole("link", { name: "ግባ" }).getAttribute("href");
const amRegisterHref = await page.getByRole("link", { name: "ይመዝገቡ", exact: true }).getAttribute("href");
if (!amLoginHref.endsWith("/login?lang=am") || !amRegisterHref.endsWith("/register?lang=am")) throw new Error("Amharic language was not preserved when handing off to secure login/register");
await page.getByRole("button", { name: "EN" }).click();
const enLoginHref = await page.getByRole("link", { name: "Login", exact: true }).getAttribute("href");
const enRegisterHref = await page.getByRole("link", { name: "Register", exact: true }).getAttribute("href");
if (!enLoginHref.endsWith("/login") || !enRegisterHref.endsWith("/register")) throw new Error("English secure login/register handoff links are incorrect");
await page.setViewportSize({ width: 390, height: 844 });
const dimensions = await page.evaluate(() => ({ scrollWidth: document.documentElement.scrollWidth, clientWidth: document.documentElement.clientWidth }));
if (dimensions.scrollWidth > dimensions.clientWidth + 1) throw new Error(`Mobile horizontal overflow: ${JSON.stringify(dimensions)}`);
await page.goto("http://127.0.0.1:4173/about", { waitUntil: "domcontentloaded" });
await page.getByRole("heading", { name: "About EBDP Smart Repair" }).waitFor();
if (!(await page.getByText("18", { exact: true }).count())) throw new Error("About page verified technician statistic was not rendered");
if (!(await page.getByText("76", { exact: true }).count())) throw new Error("About page completed repair statistic was not rendered");
await page.setViewportSize({ width: 1365, height: 900 });
await page.goto("http://127.0.0.1:4173/contact", { waitUntil: "domcontentloaded" });
await page.getByRole("heading", { name: "Contact EBDP Support" }).waitFor();
if (!(await page.getByRole("link", { name: "support@ebdp.et" }).getAttribute("href")).startsWith("mailto:")) throw new Error("Contact email link is missing");
if (!(await page.getByRole("link", { name: "Open Secure Message Form" }).getAttribute("href")).endsWith("/contact")) throw new Error("Secure backend contact form handoff is missing");
await page.getByRole("button", { name: "አማ" }).click();
await page.getByRole("heading", { name: "የEBDP ድጋፍን ያግኙ" }).waitFor();
await page.getByRole("button", { name: "EN" }).click();
let technicianApiUrl = "";
await page.route("**/api/public/technicians**", (route) => {
  technicianApiUrl = route.request().url();
  return route.fulfill({ status: 200, contentType: "application/json", body: JSON.stringify([
    { id: 4, fullName: "Demo Technician", workshopName: "Demo Workshop", serviceArea: "Kebele 03", experienceYears: 5, rating: 4.8, specialties: ["Computer & Laptop Repair"] }
  ]) });
});
await page.goto("http://127.0.0.1:4173/technicians?keyword=Demo&categoryId=1&minRating=4&sort=rating", { waitUntil: "domcontentloaded" });
await page.getByRole("heading", { name: "Find Verified Technicians" }).waitFor();
await page.getByText("Demo Technician", { exact: true }).waitFor();
if (!technicianApiUrl.includes("keyword=Demo") || !technicianApiUrl.includes("categoryId=1") || !technicianApiUrl.includes("minRating=4") || !technicianApiUrl.includes("sort=rating")) throw new Error(`Technician filters were not passed to the public API: ${technicianApiUrl}`);
await page.setViewportSize({ width: 1365, height: 900 });
await page.getByRole("button", { name: "አማ" }).click();
if (!(await page.getByRole("heading", { name: "የተረጋገጡ ቴክኒሻኖችን ያግኙ" }).count())) throw new Error("Technician directory Amharic translation did not render");
const amDirectoryUrl = new URL(page.url());
if (amDirectoryUrl.searchParams.get("lang") !== "am" || amDirectoryUrl.searchParams.get("keyword") !== "Demo" || amDirectoryUrl.searchParams.get("categoryId") !== "1" || amDirectoryUrl.searchParams.get("minRating") !== "4" || amDirectoryUrl.searchParams.get("sort") !== "rating") throw new Error(`Switching to Amharic discarded technician directory filters: ${amDirectoryUrl}`);
await page.getByRole("button", { name: "EN" }).click();
const enDirectoryUrl = new URL(page.url());
if (enDirectoryUrl.searchParams.get("lang") !== "en" || enDirectoryUrl.searchParams.get("keyword") !== "Demo" || enDirectoryUrl.searchParams.get("categoryId") !== "1" || enDirectoryUrl.searchParams.get("minRating") !== "4" || enDirectoryUrl.searchParams.get("sort") !== "rating") throw new Error(`Switching to English discarded technician directory filters: ${enDirectoryUrl}`);
await page.route("**/api/public/technicians/4", (route) => route.fulfill({ status: 200, contentType: "application/json", body: JSON.stringify({
  id: 4, fullName: "Demo Technician", workshopName: "Demo Workshop", bio: "Experienced local repair professional.", workshopAddress: "Kebele 03, Debre Berhan", serviceArea: "Debre Berhan", availability: "Monday - Saturday", experienceYears: 5, rating: 4.8, completedJobs: 12, specialties: ["Computer & Laptop Repair"], reviews: [{ id: 8, rating: 5, comment: "Helpful customer comment", customerName: "Demo Customer", createdAt: "2026-12-01" }]
}) }));
await page.goto("http://127.0.0.1:4173/technicians/4", { waitUntil: "domcontentloaded" });
await page.getByRole("heading", { name: "Demo Technician", level: 2 }).waitFor();
await page.getByText("Helpful customer comment").waitFor();
if (!(await page.getByRole("link", { name: "Continue to Secure Booking" }).getAttribute("href")).includes("/technicians/4")) throw new Error("Technician profile secure booking link is missing");
if (errors.length) throw new Error(`Browser errors: ${errors.join("; ")}`);
await browser.close();
console.log("Homepage, About, Contact, Technician Directory, and Profile browser smoke tests passed: public API data, filters, reviews, secure contact and authentication handoffs, Amharic, and mobile layout.");
