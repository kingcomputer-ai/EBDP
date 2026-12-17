import React, { useEffect, useMemo, useRef, useState } from "react";
import "./original-ui/tokens.css";
import "./original-ui/style.css";
import "./original-ui/category-sidebar.css";
import "./original-ui/responsive.css";

const BACKEND = (import.meta.env.VITE_BACKEND_URL || "http://localhost:8080").replace(/\/$/, "");
const IMAGE = (path) => path ? (path.startsWith("http") ? path : `${BACKEND}${path.startsWith("/") ? "" : "/"}${path}`) : "";

const groups = [
  { id: "groupElectronics", title: "Electronics & Technology", titleAm: "ኤሌክትሮኒክስ እና ቴክኖሎጂ", icon: "bi-cpu", match: (n) => /computer|mobile|television/i.test(n) },
  { id: "groupAppliances", title: "Home Appliances", titleAm: "የቤት ዕቃዎች", icon: "bi-house-gear", match: (n) => /refrigerator/i.test(n) },
  { id: "groupHomeBuilding", title: "Home & Building", titleAm: "ቤት እና ሕንፃ", icon: "bi-building-gear", match: (n) => /electrical|plumbing|furniture/i.test(n) },
  { id: "groupVehicle", title: "Vehicle Services", titleAm: "የተሽከርካሪ አገልግሎቶች", icon: "bi-car-front", match: (n) => /vehicle/i.test(n) },
  { id: "groupOther", title: "Other Services", titleAm: "ሌሎች አገልግሎቶች", icon: "bi-tools", match: (n) => !/computer|mobile|television|refrigerator|electrical|plumbing|furniture|vehicle/i.test(n) },
];

function App() {
  const [data, setData] = useState(null);
  const [language, setLanguage] = useState(new URLSearchParams(window.location.search).get("lang") === "am" ? "am" : "en");
  const copy = { en: { allCategories:"All Repair Categories", home:"Home", find:"Find Technicians", about:"About Us", contact:"Contact", login:"Login", register:"Register", hero:"Find Trusted Repair Technicians in Debre Berhan", heroSub:"Connect with verified local technicians for home and workshop repairs.", search:"Search technicians or kebele...", browse:"Browse Services", homeService:"Home Service", workshopService:"Workshop Service", categories:"Repair Service Categories", filter:"Filter categories...", allTechs:"All Technicians", how:"How It Works", why:"Why Choose EBDP?", platform:"Platform Activity and Customer Reviews", customers:"Registered Customers", verified:"Verified Technicians", completed:"Completed Repairs", featured:"Featured Verified Technicians", reviews:"Recent Customer Reviews", noReviews:"No customer reviews have been published yet.", sponsored:"Sponsored Technicians", partners:"Local Partner Highlights", profile:"Profile", book:"Book Service", years:"years of repair experience", technician:"Technician:", ...{"openCategories":"Open repair categories","drawerTitle":"All Repair Categories","closeCategories":"Close categories","searchLabel":"Search technicians or kebele...","searchButton":"Search","filterLabel":"Filter categories","verifiedTechs":"Verified Technicians","verifiedDesc":"Every technician is reviewed and approved by an administrator before appearing publicly.","estimateDesc":"Technicians send clear ETB labor & parts estimates that you must confirm before work starts.","progressDesc":"Follow every step from PENDING to COMPLETED with full status audit history.","quickLinks":"Quick Links","popularServices":"Popular Services","contactInfo":"Contact Info","computerRepair":"Computer & Laptop Repair","mobileRepair":"Mobile Phone Repair","electricalRepair":"Electrical & Plumbing","applianceRepair":"Appliance & Vehicle Repair","location":"Debre Berhan, Amhara Region, Ethiopia","copyright":"© 2026 EBDP — Debre Berhan Smart Repair Service Management System. All rights reserved.","department":"Department of Computer Science | 3rd Year Project", "allCategories":"All Repair Categories","aboutTitle":"About EBDP Smart Repair","aboutIntro":"The Ethiopian Business Digital Platform connects customers in Debre Berhan with verified local repair technicians.","aboutDetails":"Find repair services through structured requests, Home and Workshop service options, transparent ETB estimates, appointment scheduling, and verified customer reviews.","aboutVerified":"Verified Technicians","aboutCompleted":"Completed Repairs","backToTechnicians":"Back to Technicians","verifiedTechnician":"Verified Technician","workshopAddress":"Workshop Address","serviceArea":"Home Service Area","availability":"Availability","averageRating":"Average Rating","noReviewsYet":"No reviews yet","customerReviews":"Customer Reviews","noTechnicianReviews":"No customer reviews yet for this technician.","requestRepairService":"Request Repair Service","chooseServiceMode":"Choose Home Service or Workshop Service when submitting your repair request.","bookThisTechnician":"Continue to Secure Booking","completedJobs":"Completed Repairs","notSpecified":"Not specified","profileUnavailable":"This verified technician profile is unavailable.","experience":"Experience","mondaySaturday":"Monday - Saturday","directoryTitle":"Find Verified Technicians","directoryDesc":"Only administrator-verified and active technicians appear in public search.","searchTechnicians":"Search Name, Workshop, or Area","repairCategory":"Repair Category","minRating":"Min Rating","anyRating":"Any Rating","fourPlus":"4+ Stars","threePlus":"3+ Stars","sortBy":"Sort By","sortName":"Name","sortRating":"Top Rated","sortExperience":"Experience","noTechnicians":"No verified technicians match your search criteria.","viewBook":"View & Book","mobileTechnician":"Mobile Technician","loadingTechnicians":"Loading verified technicians...","searchNow":"Search","new":"New","years":"years","findTechnician":"Find a Technician","onSite":"On-site diagnostics","benchCare":"Precision bench care","browseCategoriesDesc":"Browse the repair categories to match your exact device or home issue.","filterCategories":"Filter categories","noCategories":"No active repair categories are currently listed.","techs":"techs","noLiveData":"Live platform information could not be loaded. Please try again shortly.","noVerified":"No verified technicians are currently listed.","viewAll":"View All","register":"Register","howModes":"Home Service & Workshop Service","step1":"1. Find a Repair Service","step1Desc":"Browse repair categories to match your exact device or home issue.","step2":"2. Choose a Verified Technician","step2Desc":"Compare verified Debre Berhan technicians, ratings, and workshops.","step3":"3. Submit Your Repair Request","step3Desc":"Pick Home Service or Workshop Service and choose your preferred date.","step4":"4. Confirm the Estimate and Track Progress","step4Desc":"Review the ETB cost estimate, confirm, track progress, and leave a review.","whyIntro":"Debre Berhan Smart Repair — transparent workflow built for local accountability.","estimates":"Transparent Cost Estimates","progress":"Repair Progress Tracking","platformDesc":"Debre Berhan, Ethiopia — figures calculated directly from live platform records.","verifiedLabel":"Verified","partnerSponsored":"Sponsored","contactTitle":"Contact EBDP Support","contactIntro":"Have questions about booking a technician or verifying your workshop in Debre Berhan? Reach out to our team.","sendMessage":"Send a Message","openSecureContactForm":"Open Secure Message Form","contactFormNote":"The message form opens on the secure EBDP server so its existing form protection remains enabled.","yourName":"Your Name","message":"Message","emailAddress":"Email Address","phone":"Phone","address":"Location"} }, am: { allCategories:"ሁሉም የጥገና ምድቦች", home:"መነሻ", find:"ቴክኒሻኖችን ፈልግ", about:"ስለ እኛ", contact:"አግኙን", login:"ግባ", register:"ተመዝገብ", hero:"በደብረ ብርሃን የታመኑ የጥገና ቴክኒሻኖችን ያግኙ", heroSub:"ለቤት እና ለዎርክሾፕ ጥገና ከተረጋገጡ የአካባቢ ቴክኒሻኖች ጋር ይገናኙ።", search:"ቴክኒሻን ወይም ቀበሌ ፈልግ...", browse:"አገልግሎቶችን ይመልከቱ", homeService:"የቤት አገልግሎት", workshopService:"የዎርክሾፕ አገልግሎት", categories:"የጥገና አገልግሎት ምድቦች", filter:"ምድቦችን አጣራ...", allTechs:"ሁሉም ቴክኒሻኖች", how:"እንዴት ይሰራል", why:"ለምን EBDP ይመርጣሉ?", platform:"የመድረክ እንቅስቃሴ እና የደንበኞች ግምገማዎች", customers:"የተመዘገቡ ደንበኞች", verified:"የተረጋገጡ ቴክኒሻኖች", completed:"የተጠናቀቁ ጥገናዎች", featured:"ተለይተው የቀረቡ ቴክኒሻኖች", reviews:"የቅርብ ጊዜ የደንበኞች ግምገማዎች", noReviews:"እስካሁን የተለጠፉ ግምገማዎች የሉም።", sponsored:"በማስታወቂያ የቀረቡ ቴክኒሻኖች", partners:"የአካባቢ አጋሮች", profile:"መገለጫ", book:"አገልግሎት ያስይዙ", years:"ዓመት የጥገና ልምድ", technician:"ቴክኒሻን:", ...{"allCategories":"ሁሉም የጥገና ምድቦች","aboutTitle":"ስለ EBDP ስማርት ጥገና","aboutIntro":"የኢትዮጵያ ቢዝነስ ዲጂታል መድረክ በደብረ ብርሃን ያሉ ደንበኞችን ከተረጋገጡ የአካባቢ ጥገና ቴክኒሻኖች ጋር ያገናኛል።","aboutDetails":"በተደራጀ የጥገና ጥያቄ፣ በቤት ወይም በዎርክሾፕ አገልግሎት፣ ግልጽ የብር ወጪ ግምት፣ የቀጠሮ ማስያዣ እና የተረጋገጡ የደንበኛ ግምገማዎች የጥገና አገልግሎት ያግኙ።","aboutVerified":"የተረጋገጡ ቴክኒሻኖች","aboutCompleted":"የተጠናቀቁ ጥገናዎች","backToTechnicians":"ወደ ቴክኒሻኖች ተመለስ","verifiedTechnician":"የተረጋገጠ ቴክኒሻን","workshopAddress":"የዎርክሾፕ አድራሻ","serviceArea":"የቤት አገልግሎት አካባቢ","availability":"የሚገኝበት ጊዜ","averageRating":"አማካይ ደረጃ","noReviewsYet":"ገና ግምገማ የለም","customerReviews":"የደንበኞች ግምገማዎች","noTechnicianReviews":"ለዚህ ቴክኒሻን ገና የደንበኛ ግምገማ የለም።","requestRepairService":"የጥገና አገልግሎት ይጠይቁ","chooseServiceMode":"የጥገና ጥያቄ ሲያቀርቡ የቤት ወይም የዎርክሾፕ አገልግሎት ይምረጡ።","bookThisTechnician":"ወደ ደህንነቱ የተጠበቀ ቀጠሮ ይቀጥሉ","completedJobs":"የተጠናቀቁ ጥገናዎች","notSpecified":"አልተገለጸም","profileUnavailable":"የዚህ የተረጋገጠ ቴክኒሻን መገለጫ አልተገኘም።","experience":"ልምድ","mondaySaturday":"ሰኞ - ቅዳሜ","directoryTitle":"የተረጋገጡ ቴክኒሻኖችን ያግኙ","directoryDesc":"በአስተዳዳሪ የተረጋገጡ እና ንቁ ቴክኒሻኖች ብቻ በይፋዊ ፍለጋ ይታያሉ።","searchTechnicians":"ስም፣ ዎርክሾፕ ወይም አካባቢ ፈልግ","repairCategory":"የጥገና ምድብ","minRating":"ዝቅተኛ ደረጃ","anyRating":"ማንኛውም ደረጃ","fourPlus":"4+ ኮከቦች","threePlus":"3+ ኮከቦች","sortBy":"አደራደር","sortName":"በስም","sortRating":"ከፍተኛ ደረጃ","sortExperience":"በልምድ","noTechnicians":"ከፍለጋዎ ጋር የሚዛመድ የተረጋገጠ ቴክኒሻን አልተገኘም።","viewBook":"ይመልከቱ እና ያስይዙ","mobileTechnician":"ተንቀሳቃሽ ቴክኒሻን","loadingTechnicians":"የተረጋገጡ ቴክኒሻኖችን በማምጣት ላይ...","searchNow":"ፈልግ","new":"አዲስ","years":"ዓመት","findTechnician":"ቴክኒሻን ፈልግ","onSite":"በቤት የሚሰጥ ምርመራ","benchCare":"በዎርክሾፕ የሚሰጥ ጥንቃቄ","browseCategoriesDesc":"ለመሳሪያዎ ወይም ለቤትዎ ችግር ተስማሚውን የጥገና ምድብ ይምረጡ።","filterCategories":"የጥገና ምድቦችን ያጣሩ","noCategories":"በአሁኑ ጊዜ የተዘረዘሩ ንቁ የጥገና ምድቦች የሉም።","techs":"ቴክኒሻኖች","noLiveData":"የመድረኩን መረጃ አሁን ማምጣት አልተቻለም። እባክዎ ቆይተው እንደገና ይሞክሩ።","noVerified":"በአሁኑ ጊዜ የተረጋገጡ ቴክኒሻኖች አልተዘረዘሩም።","viewAll":"ሁሉንም ይመልከቱ","register":"ይመዝገቡ","howModes":"የቤት እና የዎርክሾፕ አገልግሎት","step1":"1. የጥገና አገልግሎት ይፈልጉ","step1Desc":"ለመሳሪያዎ ወይም ለቤትዎ ችግር ተስማሚውን የጥገና ምድብ ይምረጡ።","step2":"2. የተረጋገጠ ቴክኒሻን ይምረጡ","step2Desc":"የደብረ ብርሃን ቴክኒሻኖችን፣ ደረጃቸውን እና ዎርክሾፖቻቸውን ያነጻጽሩ።","step3":"3. የጥገና ጥያቄ ያቅርቡ","step3Desc":"የቤት ወይም የዎርክሾፕ አገልግሎት ይምረጡ እና የሚመችዎትን ቀን ይግለጹ።","step4":"4. የዋጋ ግምቱን ያረጋግጡ እና ሂደቱን ይከታተሉ","step4Desc":"የጥገና ወጪ ግምቱን ይመልከቱ፣ ያረጋግጡ፣ ሂደቱን ይከታተሉ እና ግምገማ ይስጡ።","whyIntro":"ደብረ ብርሃን ስማርት ጥገና — ለአካባቢው ተጠያቂነት የተዘጋጀ ግልጽ የአገልግሎት ሂደት።","estimates":"ግልጽ የወጪ ግምቶች","progress":"የጥገና ሂደት ክትትል","platformDesc":"ደብረ ብርሃን፣ ኢትዮጵያ — ቁጥሮቹ ከመድረኩ ቀጥታ መዝገቦች ይሰላሉ።","verifiedLabel":"የተረጋገጠ","partnerSponsored":"ማስታወቂያ","openCategories":"የጥገና ምድቦችን ክፈት","drawerTitle":"ሁሉም የጥገና ምድቦች","closeCategories":"ምድቦችን ዝጋ","searchLabel":"ቴክኒሻን ወይም ቀበሌ ፈልግ...","searchButton":"ፈልግ","filterLabel":"ምድቦችን አጣራ","verifiedTechs":"የተረጋገጡ ቴክኒሻኖች","verifiedDesc":"እያንዳንዱ ቴክኒሻን በይፋ ከመታየቱ በፊት በአስተዳዳሪ ይገመገማል እና ይፈቀዳል።","estimateDesc":"ቴክኒሻኖች ግልጽ የሆነ የሥራና የመለዋወጫ ወጪ ግምት ያቀርባሉ፤ ሥራ ከመጀመሩ በፊት እርስዎ ማረጋገጥ አለብዎት።","progressDesc":"ከPENDING እስከ COMPLETED ያለውን እያንዳንዱን የጥገና ሂደት ይከታተሉ።","quickLinks":"ፈጣን አገናኞች","popularServices":"ተወዳጅ አገልግሎቶች","contactInfo":"የመገኛ መረጃ","computerRepair":"ኮምፒውተር እና ላፕቶፕ ጥገና","mobileRepair":"የሞባይል ስልክ ጥገና","electricalRepair":"ኤሌክትሪክ እና ቧንቧ ጥገና","applianceRepair":"የቤት ዕቃዎች እና ተሽከርካሪ ጥገና","location":"ደብረ ብርሃን፣ አማራ ክልል፣ ኢትዮጵያ","copyright":"© 2026 EBDP — የደብረ ብርሃን ስማርት የጥገና አስተዳደር ስርዓት። መብቱ በሕግ የተጠበቀ ነው።","department":"የኮምፒውተር ሳይንስ ክፍል | የ3ኛ ዓመት ፕሮጀክት","contactTitle":"የEBDP ድጋፍን ያግኙ","contactIntro":"የቴክኒሻን ቀጠሮ ወይም የዎርክሾፕ ማረጋገጫ ጥያቄ አለዎት? የድጋፍ ቡድናችንን ያግኙ።","sendMessage":"መልዕክት ይላኩ","openSecureContactForm":"ደህንነቱ የተጠበቀውን የመልዕክት ቅጽ ይክፈቱ","contactFormNote":"የመልዕክት ቅጹ ያለውን የደህንነት ጥበቃ ለመጠበቅ በEBDP ደህንነቱ በተጠበቀ ሰርቨር ላይ ይከፈታል።","yourName":"ሙሉ ስም","message":"መልዕክት","emailAddress":"ኢሜይል አድራሻ","phone":"ስልክ","address":"አድራሻ"} } };
  const t = (key) => copy[language][key] || copy.en[key] || key;
  const backendAuthUrl = (path) => `${BACKEND}${path}${language === "am" ? "?lang=am" : ""}`;
  const isAboutPage = window.location.pathname === "/about" || window.location.pathname === "/about/";
  const isContactPage = window.location.pathname === "/contact" || window.location.pathname === "/contact/";
  const isTechniciansPage = window.location.pathname === "/technicians" || window.location.pathname === "/technicians/";
  const technicianProfileMatch = window.location.pathname.match(/^\/technicians\/(\d+)\/?$/);
  const isTechnicianProfilePage = Boolean(technicianProfileMatch);
  const profileId = technicianProfileMatch?.[1] || "";
  const initialParams = new URLSearchParams(window.location.search);
  const [keyword, setKeyword] = useState(initialParams.get("keyword") || "");
  const [selectedCategoryId, setSelectedCategoryId] = useState(initialParams.get("categoryId") || "");
  const [minRating, setMinRating] = useState(initialParams.get("minRating") || "");
  const [sort, setSort] = useState(initialParams.get("sort") || "name");
  const [directoryResults, setDirectoryResults] = useState([]);
  const [directoryLoading, setDirectoryLoading] = useState(false);
  const [directoryError, setDirectoryError] = useState(false);
  const [technicianProfile, setTechnicianProfile] = useState(null);
  const [profileLoading, setProfileLoading] = useState(false);
  const [profileError, setProfileError] = useState(false);
  const [categoryFilter, setCategoryFilter] = useState("");
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [collapsed, setCollapsed] = useState({});
  const [error, setError] = useState("");
  const drawer = useRef(null);
  const closeButton = useRef(null);
  const lastTrigger = useRef(null);

  useEffect(() => {
    let active = true;
    fetch(`${BACKEND}/api/public/home`)
      .then((response) => { if (!response.ok) throw new Error("Homepage data is temporarily unavailable."); return response.json(); })
      .then((payload) => { if (active) setData(payload); })
      .catch(() => { if (active) setError("Live platform information could not be loaded. Please try again shortly."); });
    return () => { active = false; };
  }, []);

  useEffect(() => {
    if (!isTechnicianProfilePage || !profileId) return;
    let active = true;
    setProfileLoading(true);
    setProfileError(false);
    fetch(`${BACKEND}/api/public/technicians/${profileId}`)
      .then((response) => { if (!response.ok) throw new Error("Technician profile unavailable"); return response.json(); })
      .then((payload) => { if (active) setTechnicianProfile(payload); })
      .catch(() => { if (active) setProfileError(true); })
      .finally(() => { if (active) setProfileLoading(false); });
    return () => { active = false; };
  }, [isTechnicianProfilePage, profileId]);

  useEffect(() => {
    if (!isTechniciansPage) return;
    let active = true;
    setDirectoryLoading(true);
    setDirectoryError(false);
    const params = new URLSearchParams();
    if (keyword.trim()) params.set("keyword", keyword.trim());
    if (selectedCategoryId) params.set("categoryId", selectedCategoryId);
    if (minRating) params.set("minRating", minRating);
    if (sort) params.set("sort", sort);
    fetch(`${BACKEND}/api/public/technicians?${params.toString()}`)
      .then((response) => { if (!response.ok) throw new Error("Technician search failed"); return response.json(); })
      .then((items) => { if (active) setDirectoryResults(Array.isArray(items) ? items : []); })
      .catch(() => { if (active) setDirectoryError(true); })
      .finally(() => { if (active) setDirectoryLoading(false); });
    return () => { active = false; };
  }, [isTechniciansPage]);

  useEffect(() => {
    if (drawerOpen) closeButton.current?.focus();
  }, [drawerOpen]);

  useEffect(() => {
    const onKey = (event) => {
      if (event.key === "Escape" && drawerOpen) closeDrawer();
    };
    document.addEventListener("keydown", onKey);
    return () => document.removeEventListener("keydown", onKey);
  }, [drawerOpen]);

  const categories = data?.categories || [];
  const visibleCategories = useMemo(() => categories.filter((c) => `${c.name} ${c.description || ""}`.toLowerCase().includes(categoryFilter.toLowerCase())), [categories, categoryFilter]);
  const technicians = data?.technicians || [];
  const stats = data?.stats || {};

  function openDrawer(event) {
    lastTrigger.current = event?.currentTarget || document.activeElement;
    setDrawerOpen(true);
  }
  function closeDrawer() {
    setDrawerOpen(false);
    requestAnimationFrame(() => lastTrigger.current?.focus?.());
  }
  function categoryLink(id) { return `/technicians?categoryId=${encodeURIComponent(id)}`; }
  function submitTechnicianSearch(event) {
    event.preventDefault();
    const params = new URLSearchParams();
    if (keyword.trim()) params.set("keyword", keyword.trim());
    if (selectedCategoryId) params.set("categoryId", selectedCategoryId);
    if (minRating) params.set("minRating", minRating);
    if (sort) params.set("sort", sort);
    window.location.href = `/technicians${params.size ? `?${params.toString()}` : ""}`;
  }
  function search(event) {
    event.preventDefault();
    const value = keyword.trim();
    window.location.href = `/technicians${value ? `?keyword=${encodeURIComponent(value)}` : ""}`;
  }

  return (
    <div data-ramp="ink">
      <header className="navbar navbar-expand-lg navbar-light ebdp-navbar sticky-top">
        <div className="container">
          <div className="d-flex align-items-center gap-2 me-lg-3">
            <button type="button" onClick={openDrawer} className="ebdp-icon-btn" aria-label={t("openCategories")}><i className="bi bi-list" /></button>
            <a className="navbar-brand m-0" href="/"><span className="ebdp-brand-mark"><i className="bi bi-tools" /></span><span>EBDP <span className="ebdp-brand-sub">Smart Repair</span></span></a>
          </div>
          <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#ebdpNav" aria-controls="ebdpNav" aria-expanded="false" aria-label={language === "am" ? "የአሰሳ ምናሌን ክፈት" : "Toggle navigation"}><span className="navbar-toggler-icon" /></button>
          <div className="collapse navbar-collapse" id="ebdpNav">
            <ul className="navbar-nav mx-lg-auto mb-2 mb-lg-0 align-items-lg-center gap-lg-1">
              <li className="nav-item"><a className="nav-link" href="/">{t("home")}</a></li>
              <li className="nav-item"><button type="button" onClick={openDrawer} className="ebdp-nav-trigger my-1 my-lg-0"><i className="bi bi-grid" /> {t("allCategories")}</button></li>
              <li className="nav-item"><a className="nav-link" href="/technicians">{t("find")}</a></li>
              <li className="nav-item"><a className="nav-link" href="/about">{t("about")}</a></li>
              <li className="nav-item"><a className="nav-link" href="/contact">{t("contact")}</a></li>
            </ul>
            <div className="d-flex align-items-center flex-wrap flex-lg-nowrap gap-2 mt-2 mt-lg-0">
              <div className="ebdp-lang-group" role="group" aria-label={language === "am" ? "ቋንቋ ይምረጡ" : "Language selection"}><button type="button" className={`ebdp-lang-link ${language === "en" ? "is-active" : ""}`} onClick={() => { setLanguage("en"); const params = new URLSearchParams(window.location.search); params.set("lang", "en"); window.history.replaceState({}, "", `${window.location.pathname}?${params.toString()}${window.location.hash}`); }}>EN</button><button type="button" className={`ebdp-lang-link ${language === "am" ? "is-active" : ""}`} onClick={() => { setLanguage("am"); const params = new URLSearchParams(window.location.search); params.set("lang", "am"); window.history.replaceState({}, "", `${window.location.pathname}?${params.toString()}${window.location.hash}`); }}>አማ</button></div>
              <div className="d-flex align-items-center gap-2"><a href={backendAuthUrl("/login")} className="ebdp-login-link">{t("login")}</a><a href={backendAuthUrl("/register")} className="btn btn-ebdp btn-sm">{t("register")}</a></div>
            </div>
          </div>
        </div>
      </header>

      <div className={`category-sidebar-backdrop ${drawerOpen ? "show" : ""}`} onClick={closeDrawer} aria-hidden={!drawerOpen} />
      <aside ref={drawer} id="categorySidebarDrawer" className={`category-sidebar-drawer ${drawerOpen ? "open" : ""}`} aria-hidden={!drawerOpen} inert={!drawerOpen} aria-label={t("drawerTitle")}>
        <div className="category-sidebar-header"><div className="d-flex align-items-center gap-2 fw-semibold"><i className="bi bi-grid" /> {t("drawerTitle")}</div><button ref={closeButton} type="button" onClick={closeDrawer} className="category-sidebar-close" aria-label={t("closeCategories")}><i className="bi bi-x-lg" /></button></div>
        <div className="category-sidebar-body">
          {groups.map((group) => <div key={group.id}>
            <button type="button" className={`category-group-header ${collapsed[group.id] ? "collapsed" : ""}`} data-group-target={group.id} aria-expanded={!collapsed[group.id]} aria-controls={group.id} onClick={() => setCollapsed((old) => ({ ...old, [group.id]: !old[group.id] }))}>
              <span><i className={`bi ${group.icon} me-2`} />{language === "am" ? group.titleAm : group.title}</span><i className="bi bi-chevron-down category-group-chevron" />
            </button>
            {!collapsed[group.id] && <ul id={group.id} className="category-group-list">
              {categories.filter((c) => group.match(c.name)).map((c) => <li key={c.id}><a href={categoryLink(c.id)} className="category-sidebar-link"><span><i className={`bi me-2 ${c.iconClass || "bi-wrench"}`} />{c.name}</span><span className="category-count">{data?.sidebarCategoryCounts?.[c.id] ?? 0}</span></a></li>)}
            </ul>}
          </div>)}
        </div>
      </aside>

      {isAboutPage ? <main className="container py-5">
        <div className="row g-4 align-items-center">
          <div className="col-lg-6">
            <h1 className="fw-bold mb-2">{t("aboutTitle")}</h1>
            <div className="ebdp-accent-bar mb-4" />
            <p className="lead text-muted">{t("aboutIntro")}</p>
            <p className="small text-muted">{t("aboutDetails")}</p>
            <div className="row g-3 mt-3">
              <div className="col-6"><div className="card ebdp-card p-3 text-center"><h3 className="fw-bold text-info mb-0">{stats.verifiedTechnicians ?? 0}</h3><small className="text-muted">{t("aboutVerified")}</small></div></div>
              <div className="col-6"><div className="card ebdp-card p-3 text-center"><h3 className="fw-bold text-info mb-0">{stats.completedRepairs ?? 0}</h3><small className="text-muted">{t("aboutCompleted")}</small></div></div>
            </div>
          </div>
          <div className="col-lg-6"><img src={IMAGE("/images/hero-repair.jpg")} alt="EBDP repair technician in Debre Berhan" className="img-fluid rounded-4 shadow" /></div>
        </div>
      </main> : isContactPage ? <main className="container py-5">
        <div className="row g-4">
          <div className="col-lg-5">
            <h1 className="fw-bold mb-2">{t("contactTitle")}</h1>
            <div className="ebdp-accent-bar mb-4" />
            <p className="text-muted">{t("contactIntro")}</p>
            <div className="card ebdp-card p-4">
              <p className="mb-3"><i className="bi bi-geo-alt text-info me-2" /><strong>{t("address")}:</strong> {t("location")}</p>
              <p className="mb-3"><i className="bi bi-envelope text-info me-2" /><strong>{t("emailAddress")}:</strong> <a href="mailto:support@ebdp.et">support@ebdp.et</a></p>
              <p className="mb-0"><i className="bi bi-telephone text-info me-2" /><strong>{t("phone")}:</strong> <a href="tel:+251116810001">+251 11 681 0001</a></p>
            </div>
          </div>
          <div className="col-lg-7">
            <div className="card ebdp-card p-4 h-100">
              <h4 className="fw-bold mb-3">{t("sendMessage")}</h4>
              <p className="text-muted small">{t("contactFormNote")}</p>
              <div className="mt-auto pt-3">
                <a href={BACKEND + "/contact"} className="btn btn-ebdp px-4"><i className="bi bi-envelope-paper me-2" />{t("openSecureContactForm")}</a>
              </div>
            </div>
          </div>
        </div>
      </main> : isTechnicianProfilePage ? <main className="container py-4">
        <a href="/technicians" className="btn btn-sm btn-outline-secondary mb-3"><i className="bi bi-arrow-left me-1" />{t("backToTechnicians")}</a>
        {profileLoading && <p className="text-muted" role="status">{t("loadingTechnicians")}</p>}
        {profileError && <div className="alert alert-warning" role="alert">{t("profileUnavailable")}</div>}
        {technicianProfile && !profileError && <div className="row g-4">
          <div className="col-lg-8">
            <section className="card ebdp-card p-4 mb-4">
              <div className="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-3">
                <div className="d-flex align-items-center gap-3">
                  {technicianProfile.profilePhotoPath && <img src={IMAGE(technicianProfile.profilePhotoPath)} alt={technicianProfile.fullName} className="rounded-circle" style={{ width: 76, height: 76, objectFit: "cover" }} />}
                  <div><h2 className="fw-bold mb-1">{technicianProfile.fullName}</h2><p className="text-muted mb-0">{technicianProfile.workshopName || t("mobileTechnician")}</p></div>
                </div>
                <span className="badge bg-success fs-6 px-3 py-2"><i className="bi bi-patch-check-fill me-1" />{t("verifiedTechnician")}</span>
              </div>
              {technicianProfile.bio && <p className="mb-3">{technicianProfile.bio}</p>}
              <div className="row g-3 small">
                <div className="col-md-6"><div className="p-3 bg-light rounded-3"><strong><i className="bi bi-shop me-1 text-info" />{t("workshopAddress")}</strong><br />{technicianProfile.workshopAddress || t("notSpecified")}</div></div>
                <div className="col-md-6"><div className="p-3 bg-light rounded-3"><strong><i className="bi bi-geo-alt me-1 text-info" />{t("serviceArea")}</strong><br />{technicianProfile.serviceArea || "Debre Berhan"}</div></div>
                <div className="col-md-6"><div className="p-3 bg-light rounded-3"><strong><i className="bi bi-clock me-1 text-info" />{t("availability")}</strong><br />{technicianProfile.availability || t("mondaySaturday")}</div></div>
                <div className="col-md-6"><div className="p-3 bg-light rounded-3"><strong><i className="bi bi-star-fill me-1 text-warning" />{t("averageRating")}</strong><br />{Number(technicianProfile.rating || 0) > 0 ? Number(technicianProfile.rating).toFixed(1) + " / 5.0" : t("noReviewsYet")}</div></div>
                <div className="col-md-6"><div className="p-3 bg-light rounded-3"><strong><i className="bi bi-tools me-1 text-info" />{t("experience")}</strong><br />{technicianProfile.experienceYears} {t("years")}</div></div>
                <div className="col-md-6"><div className="p-3 bg-light rounded-3"><strong><i className="bi bi-check2-circle me-1 text-info" />{t("completedJobs")}</strong><br />{technicianProfile.completedJobs ?? 0}</div></div>
              </div>
              <div className="mt-3"><h6 className="fw-bold">{t("repairCategory")}</h6>{(technicianProfile.specialties || []).map((specialty) => <span key={specialty} className="badge bg-info text-dark me-1 mb-1 px-3 py-2">{specialty}</span>)}</div>
            </section>
            <section className="card ebdp-card p-4">
              <h4 className="fw-bold mb-3">{t("customerReviews")}</h4>
              {(!technicianProfile.reviews || technicianProfile.reviews.length === 0) && <div className="text-muted small">{t("noTechnicianReviews")}</div>}
              {(technicianProfile.reviews || []).map((review) => <article key={review.id} className="border-bottom pb-3 mb-3">
                <div className="d-flex justify-content-between gap-2"><strong>{review.customerName}</strong><span className="text-warning fw-bold"><i className="bi bi-star-fill" /> {review.rating}/5</span></div>
                {review.comment && <p className="mb-1 small">{review.comment}</p>}
                <small className="text-muted">{review.createdAt}</small>
              </article>)}
            </section>
          </div>
          <div className="col-lg-4"><section className="card ebdp-card p-4">
            <h5 className="fw-bold mb-3">{t("requestRepairService")}</h5>
            <p className="small text-muted">{t("chooseServiceMode")}</p>
            <a href={BACKEND + "/technicians/" + technicianProfile.id} className="btn btn-ebdp btn-lg"><i className="bi bi-calendar-check me-2" />{t("bookThisTechnician")}</a>
          </section></div>
        </div>}
      </main> : isTechniciansPage ? <main className="container py-4">
        <div className="mb-4"><h2 className="fw-bold mb-1">{t("directoryTitle")}</h2><div className="ebdp-accent-bar mb-2" /><p className="text-muted small">{t("directoryDesc")}</p></div>
        <div className="card ebdp-card p-3 mb-4"><form onSubmit={submitTechnicianSearch} className="row g-3 align-items-end">
          <div className="col-md-4"><label htmlFor="directoryKeyword" className="form-label small fw-semibold">{t("searchTechnicians")}</label><input id="directoryKeyword" type="search" className="form-control" value={keyword} onChange={(event) => setKeyword(event.target.value)} placeholder={t("search")} /></div>
          <div className="col-md-3"><label htmlFor="directoryCategory" className="form-label small fw-semibold">{t("repairCategory")}</label><select id="directoryCategory" className="form-select" value={selectedCategoryId} onChange={(event) => setSelectedCategoryId(event.target.value)}><option value="">{t("allCategories")}</option>{categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}</select></div>
          <div className="col-md-2"><label htmlFor="directoryRating" className="form-label small fw-semibold">{t("minRating")}</label><select id="directoryRating" className="form-select" value={minRating} onChange={(event) => setMinRating(event.target.value)}><option value="">{t("anyRating")}</option><option value="4">{t("fourPlus")}</option><option value="3">{t("threePlus")}</option></select></div>
          <div className="col-md-2"><label htmlFor="directorySort" className="form-label small fw-semibold">{t("sortBy")}</label><select id="directorySort" className="form-select" value={sort} onChange={(event) => setSort(event.target.value)}><option value="name">{t("sortName")}</option><option value="rating">{t("sortRating")}</option><option value="experience">{t("sortExperience")}</option></select></div>
          <div className="col-md-1 d-grid"><button type="submit" className="btn btn-ebdp" title={t("searchNow")}><i className="bi bi-search" /></button></div>
        </form></div>
        {directoryLoading && <p className="text-muted small" role="status">{t("loadingTechnicians")}</p>}
        {directoryError && <div className="alert alert-warning" role="alert">{t("noLiveData")}</div>}
        {!directoryLoading && !directoryError && directoryResults.length === 0 && <div className="alert alert-info mb-0"><i className="bi bi-info-circle me-2" />{t("noTechnicians")}</div>}
        <div className="row g-3">{directoryResults.map((tech) => <div className="col-md-6 col-lg-4" key={tech.id}>
          <article className="card ebdp-card ebdp-card-hover h-100"><div className="card-body d-flex flex-column">
            <div className="d-flex justify-content-between align-items-start mb-2 gap-2"><div><h5 className="card-title fw-bold mb-0">{tech.fullName}</h5><small className="text-muted">{tech.workshopName || t("mobileTechnician")}</small></div><span className="badge bg-success"><i className="bi bi-patch-check-fill me-1" />{t("verified")}</span></div>
            <p className="small text-muted mb-2"><i className="bi bi-geo-alt me-1" />{tech.serviceArea || "Debre Berhan"}</p>
            <div className="mb-3">{(tech.specialties || []).map((specialty) => <span key={specialty} className="badge bg-light text-dark border me-1 mb-1">{specialty}</span>)}</div>
            <div className="small text-muted mb-3"><i className="bi bi-briefcase me-1" />{tech.experienceYears ?? 0} {t("years")}</div>
            <div className="mt-auto d-flex justify-content-between align-items-center pt-2 border-top"><span className="small fw-semibold text-warning"><i className="bi bi-star-fill me-1" />{Number(tech.rating || 0) > 0 ? Number(tech.rating).toFixed(1) + " / 5.0" : t("new")}</span><a href={"/technicians/" + tech.id} className="btn btn-sm btn-ebdp">{t("viewBook")}</a></div>
          </div></article>
        </div>)}</div>
      </main> : <main>
        <section className="ebdp-home-hero">
          <img src={IMAGE("/images/ebdp-hero.webp")} alt="EBDP Smart Repair technician servicing electronic hardware in Debre Berhan" className="ebdp-hero-bg" fetchPriority="high" />
          <div className="ebdp-hero-scrim" aria-hidden="true" />
          <div className="container ebdp-hero-inner"><div className="ebdp-hero-content">
            <h1 className="ebdp-hero-title">{t("hero")}</h1>
            <p className="ebdp-hero-subtitle">{t("heroSub")}</p>
            <form onSubmit={search} className="ebdp-hero-search" role="search"><label htmlFor="heroKeywordInput" className="visually-hidden">{t("searchLabel")}</label><input id="heroKeywordInput" type="search" value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder={t("search")} /><button type="submit" className="btn btn-ebdp-navy"><i className="bi bi-search" /><span>{t("searchButton")}</span></button></form>
            <div className="ebdp-hero-actions"><a href="#categories" className="btn btn-ebdp">{t("browse")}</a><a href="/technicians" className="ebdp-hero-link"><span>{t("findTechnician")}</span><i className="bi bi-arrow-right ebdp-hero-link-icon" /></a></div>
            <div className="ebdp-hero-concepts">
              <a href="#why-choose" className="ebdp-hero-concept-card"><img src={IMAGE("/images/hero-concept-home.webp")} alt="Technician performing on-site home appliance diagnostics" className="ebdp-hero-concept-img" /><div className="min-w-0"><div className="ebdp-hero-concept-title">{t("homeService")}</div><div className="ebdp-hero-concept-sub">{t("onSite")}</div></div></a>
              <a href="/technicians" className="ebdp-hero-concept-card"><img src={IMAGE("/images/hero-concept-workshop.webp")} alt="Precision smartphone and laptop component repair in a local workshop" className="ebdp-hero-concept-img" /><div className="min-w-0"><div className="ebdp-hero-concept-title">{t("workshopService")}</div><div className="ebdp-hero-concept-sub">{t("benchCare")}</div></div></a>
            </div>
          </div></div>
        </section>

        <section id="categories" className="ebdp-section"><div className="container">
          <div className="ebdp-section-header"><div><h2 className="ebdp-section-title">{t("categories")}</h2><p className="ebdp-section-desc">{t("browseCategoriesDesc")}</p></div><div className="d-flex flex-wrap gap-2 align-items-center"><label htmlFor="homeCategoryFilter" className="visually-hidden">{t("filterCategories")}</label><input id="homeCategoryFilter" type="search" className="ebdp-filter-input" placeholder={t("filter")} value={categoryFilter} onChange={(e) => setCategoryFilter(e.target.value)} /><a href="/technicians" className="btn-ebdp-outline">{t("allTechs")}</a></div></div>
          {error && <div className="ebdp-empty-panel" role="status">{t("noLiveData")}</div>}
          {!error && data && categories.length === 0 && <div className="ebdp-empty-panel">{t("noCategories")}</div>}
          {categoryFilter && visibleCategories.length === 0 && <div className="ebdp-empty-panel" role="status">{language === "am" ? "ከፍለጋዎ ጋር የሚዛመድ ምድብ አልተገኘም።" : "No categories match your search."}</div>}<div className="ebdp-category-directory">{visibleCategories.map((cat) => <a key={cat.id} href={categoryLink(cat.id)} data-category-text={`${cat.name} ${cat.description || ""}`} className="ebdp-category-tile home-category-item"><img src={IMAGE(cat.imageUrl)} alt={cat.name} className="ebdp-category-bg" loading="lazy" /><span className="ebdp-category-scrim" aria-hidden="true" /><div className="ebdp-category-content"><h3 className="ebdp-category-name"><i className={`bi ebdp-category-icon ${cat.iconClass || "bi-wrench"}`} /><span>{cat.name}</span></h3><p className="ebdp-category-desc">{cat.description}</p><div className="ebdp-category-foot"><span className="ebdp-category-count"><i className="bi bi-people" />{data?.sidebarCategoryCounts?.[cat.id] ?? 0} {t("techs")}</span><span className="ebdp-category-arrow"><i className="bi bi-arrow-right" /></span></div></div></a>)}</div>
          {data && categories.length > 0 && <div className="ebdp-category-footer-action"><button type="button" onClick={openDrawer} className="btn btn-ebdp-navy">{t("allCategories")} <i className="bi bi-chevron-right" /></button></div>}
        </div></section>

        <section id="how-it-works" className="ebdp-section ebdp-section-surface"><div className="container">
          <div className="ebdp-section-header"><div><h2 className="ebdp-section-title">{t("how")}</h2><p className="ebdp-section-desc">{t("howModes")}</p></div><a href={backendAuthUrl("/register")} className="ebdp-text-link">{t("register")} <i className="bi bi-arrow-right" /></a></div>
          <ol className="ebdp-process-list">
            {[
              ["bi-search",t("step1"),t("step1Desc"),"/images/cat-computer.jpg"],
              ["bi-shield-check",t("step2"),t("step2Desc"),"/images/ebdp-hero.webp"],
              ["bi-calendar2-check",t("step3"),t("step3Desc"),"/images/cat-phone.jpg"],
              ["bi-graph-up-arrow",t("step4"),t("step4Desc"),"/images/service-modes.jpg"]
            ].map((step, i) => <li className="ebdp-process-row" key={step[0]}><div className="ebdp-process-track"><span className="ebdp-process-num">{String(i + 1).padStart(2,"0")}</span></div><div className="ebdp-process-card"><div className="ebdp-process-icon"><i className={`bi ${step[0]}`} /></div><div className="ebdp-process-copy"><h3 className="ebdp-step-title">{step[1]}</h3><p className="ebdp-step-desc">{step[2]}</p></div><div className="ebdp-process-media"><img src={IMAGE(step[3])} alt="" className="ebdp-process-img" loading="lazy" /></div></div></li>)}
          </ol>
        </div></section>

        <section id="why-choose" className="ebdp-section"><div className="container"><div className="ebdp-split-layout">
          <div className="ebdp-modes-frame"><img src={IMAGE("/images/service-modes.jpg")} alt="Repair tools prepared for Debre Berhan home visits and workshop drop-offs" className="ebdp-modes-img" loading="lazy" /><div className="ebdp-modes-caption">{t("howModes")}</div></div>
          <div><h2 className="ebdp-section-title">{t("why")}</h2><p className="ebdp-section-desc">{t("whyIntro")}</p><ul className="ebdp-guarantee-list">
            <li className="ebdp-guarantee-item"><i className="bi bi-patch-check" /><div><h3 className="ebdp-step-title">{t("verifiedTechs")}</h3><p className="ebdp-step-desc">{t("verifiedDesc")}</p></div></li>
            <li className="ebdp-guarantee-item"><i className="bi bi-cash-coin" /><div><h3 className="ebdp-step-title">{t("estimates")}</h3><p className="ebdp-step-desc">{t("estimateDesc")}</p></div></li>
            <li className="ebdp-guarantee-item"><i className="bi bi-activity" /><div><h3 className="ebdp-step-title">{t("progress")}</h3><p className="ebdp-step-desc">{t("progressDesc")}</p></div></li>
          </ul></div>
        </div></div></section>

        <section id="platform-activity" className="ebdp-section ebdp-section-surface"><div className="container">
          <div className="ebdp-section-header"><div><h2 className="ebdp-section-title">{t("platform")}</h2><p className="ebdp-section-desc">{t("platformDesc")}</p></div><a href="/technicians" className="ebdp-text-link">{t("viewAll")} <i className="bi bi-arrow-right" /></a></div>
          <div className="ebdp-stats-strip">
            {[[stats.customers,t("customers")],[stats.verifiedTechnicians,t("verified")],[stats.completedRepairs,t("completed")],[stats.categories,t("categories")]].map(([value,label]) => <div className="ebdp-stat-cell" key={label}><p className="ebdp-stat-value">{value ?? "—"}</p><div className="ebdp-stat-label">{label}</div></div>)}
          </div>
          <div className="ebdp-proof-split"><div><div className="ebdp-sub-header"><h3 className="ebdp-sub-title">{t("featured")}</h3><a href="/technicians" className="ebdp-text-link">{t("viewAll")}</a></div>
            {data && technicians.length === 0 && <div className="ebdp-empty-panel">{t("noVerified")}</div>}
            <div className="ebdp-tech-list">{technicians.map((tech) => <article className="ebdp-tech-card" key={tech.id}><div className="ebdp-tech-head"><div className="ebdp-tech-identity"><span className="ebdp-tech-monogram">{(tech.fullName || "T").slice(0,1).toUpperCase()}</span><div className="min-w-0"><h4 className="ebdp-tech-name">{tech.fullName}</h4><div className="ebdp-meta-line">{tech.workshopName}{tech.serviceArea ? " • " + tech.serviceArea : ""}</div></div></div><span className="ebdp-status-text"><span className="ebdp-status-dot" />{t("verifiedLabel")}</span></div><p className="ebdp-tech-bio">{tech.experienceYears ?? 0} {t("years")}</p><div className="ebdp-tech-foot"><span className="ebdp-meta-line">{tech.experienceYears ?? 0} yrs • {tech.completedJobs ?? 0} jobs • {Number(tech.rating || 0) > 0 ? Number(tech.rating).toFixed(1) + "/5.0" : "New"}</span><div className="d-flex gap-2"><a href={"/technicians/" + tech.id} className="btn-ebdp-outline btn-sm">{t("profile")}</a><a href={BACKEND + "/customer/requests/new?technicianId=" + tech.id} className="btn btn-ebdp btn-sm">{t("book")}</a></div></div></article>)}</div>
          </div><aside className="ebdp-reviews-panel"><div className="ebdp-sub-header"><h3 className="ebdp-sub-title">{t("reviews")}</h3></div>{(data?.recentReviews || []).length === 0 ? <div className="ebdp-empty-panel">{t("noReviews")}</div> : <div className="ebdp-review-list">{data.recentReviews.map((review) => <article className="ebdp-review-item" key={review.id}><div className="ebdp-review-top"><div className="ebdp-stars" aria-label={`${review.rating} out of 5 stars`}>{[1,2,3,4,5].map((star) => <i key={star} className={`bi ${star <= review.rating ? "bi-star-fill is-filled" : "bi-star"}`} aria-hidden="true" />)}</div><span className="ebdp-mono ebdp-review-score">{review.rating}/5</span></div>{review.comment && <blockquote className="ebdp-review-quote">{review.comment}</blockquote>}<div className="ebdp-review-author"><strong className="ebdp-review-customer">{review.customerName}</strong><span className="ebdp-meta-line">{t("technician")} {review.technicianName}</span></div></article>)}</div>}</aside></div>
          {(data?.featuredListings || []).length > 0 && <section className="mt-5" aria-labelledby="sponsoredTechHeading"><div className="ebdp-sub-header"><h3 id="sponsoredTechHeading" className="ebdp-sub-title">{t("sponsored")}</h3><span className="ebdp-meta-line">{t("partnerSponsored")}</span></div><div className="ebdp-two-col-list">{data.featuredListings.map((listing) => <article className="ebdp-entry-card" key={listing.id}><div className="d-flex justify-content-between align-items-start gap-2"><div><h4 className="h6 mb-1">{listing.technicianName}</h4><div className="ebdp-meta-line">{listing.campaignTitle}</div></div><span className="ebdp-status-text"><span className="ebdp-status-dot" />{t("verified")}</span></div><div className="d-flex justify-content-between align-items-center pt-2 border-top"><span className="ebdp-meta-line">{listing.workshopName}</span><a href={"/technicians/" + listing.technicianId} className="btn btn-ebdp btn-sm">{t("profile")}</a></div></article>)}</div></section>}
          {(data?.homeAds || []).length > 0 && <section className="mt-5" aria-labelledby="partnerHighlightsHeading"><div className="ebdp-sub-header"><h3 id="partnerHighlightsHeading" className="ebdp-sub-title">{t("partners")}</h3><span className="ebdp-meta-line">{t("partnerSponsored")}</span></div><div className="ebdp-two-col-list">{data.homeAds.map((ad) => <a key={ad.id} href={BACKEND + ad.clickUrl} target="_blank" rel="noopener noreferrer" className="ebdp-entry-card text-decoration-none"><div className="d-flex align-items-center gap-3"><img src={IMAGE(ad.imageUrl)} alt={ad.title} className="ebdp-partner-thumb" /><div className="min-w-0"><div className="ebdp-meta-line">{ad.advertiserName}</div><h4 className="h6 mb-0">{ad.title}</h4></div></div></a>)}</div></section>}
        </div></section>
</main>}

      <footer className="ebdp-footer"><div className="container"><div className="row g-4 pb-4 ebdp-footer-divider">
        <div className="col-md-4"><h5 className="ebdp-footer-title"><i className="bi bi-tools me-2" />EBDP Smart Repair</h5><p className="small mb-0">{t("footerDescription")}</p></div>
        <div className="col-6 col-md-2"><h6 className="ebdp-footer-title">{t("quickLinks")}</h6><ul className="list-unstyled mb-0"><li><a href="/" className="ebdp-footer-link">{t("home")}</a></li><li><a href="/technicians" className="ebdp-footer-link">{t("find")}</a></li><li><a href={BACKEND + "/about"} className="ebdp-footer-link">{t("about")}</a></li><li><a href="/contact" className="ebdp-footer-link">{t("contact")}</a></li></ul></div>
        <div className="col-6 col-md-3"><h6 className="ebdp-footer-title">{t("popularServices")}</h6><ul className="list-unstyled mb-0"><li><a href="/technicians" className="ebdp-footer-link">{t("computerRepair")}</a></li><li><a href="/technicians" className="ebdp-footer-link">{t("mobileRepair")}</a></li><li><a href="/technicians" className="ebdp-footer-link">{t("electricalRepair")}</a></li><li><a href="/technicians" className="ebdp-footer-link">{t("applianceRepair")}</a></li></ul></div>
        <div className="col-md-3"><h6 className="ebdp-footer-title">{t("contactInfo")}</h6><p className="small mb-1"><i className="bi bi-geo-alt me-2" />{t("location")}</p><p className="small mb-1"><i className="bi bi-envelope me-2" />support@ebdp.et</p><p className="small mb-0"><i className="bi bi-telephone me-2" />+251 11 681 0001</p></div>
      </div><div className="d-flex flex-column flex-md-row justify-content-between align-items-center pt-3 small gap-2"><div>{t("copyright")}</div><div>{t("department")}</div></div></div></footer>
    </div>
  );
}
export default App;
