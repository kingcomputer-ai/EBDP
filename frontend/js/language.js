// ============================================================================
// EBDP Multilingual Runtime (Persists in localStorage, supports RTL/LTR)
// ============================================================================

(function () {
    const STORAGE_KEY = "ebdp_lang";

    function getCurrentLanguage() {
        const saved = localStorage.getItem(STORAGE_KEY);
        return (saved && window.EBDP_TRANSLATIONS[saved]) ? saved : "en";
    }

    function applyTranslations(lang) {
        const dict = window.EBDP_TRANSLATIONS[lang] || window.EBDP_TRANSLATIONS.en;
        document.documentElement.lang = lang;
        document.documentElement.dir = dict.dir || "ltr";

        document.querySelectorAll("[data-i18n]").forEach(el => {
            const key = el.getAttribute("data-i18n");
            if (dict[key]) {
                el.textContent = dict[key];
            }
        });

        document.querySelectorAll("[data-i18n-placeholder]").forEach(el => {
            const key = el.getAttribute("data-i18n-placeholder");
            if (dict[key]) {
                el.setAttribute("placeholder", dict[key]);
            }
        });

        const selector = document.getElementById("ebdpLangSelect");
        if (selector && selector.value !== lang) {
            selector.value = lang;
        }
    }

    function setLanguage(lang) {
        if (!window.EBDP_TRANSLATIONS[lang]) return;
        localStorage.setItem(STORAGE_KEY, lang);
        applyTranslations(lang);
    }

    window.EbdpI18n = {
        getCurrentLanguage,
        setLanguage,
        applyTranslations,
        t: (key) => {
            const dict = window.EBDP_TRANSLATIONS[getCurrentLanguage()] || window.EBDP_TRANSLATIONS.en;
            return dict[key] || key;
        }
    };

    document.addEventListener("DOMContentLoaded", () => {
        applyTranslations(getCurrentLanguage());
    });
})();
