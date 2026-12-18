// ============================================================================
// EBDP Client-Side Validation, Role Routing & Session Helpers
// ============================================================================

window.EbdpAuth = {
    validateEmail(email) {
        return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(String(email || "").trim());
    },

    getGoogleLoginUrl() {
        return window.EBDP_BACKEND_ORIGIN + "/oauth2/authorization/google";
    },

    getDashboardPathForRole(role) {
        const prefix = window.location.pathname.includes("/pages/") ? "" : "pages/";
        switch (String(role || "").toUpperCase()) {
            case "TECHNICIAN": return prefix + "technician-dashboard.html";
            case "ADMIN":
            case "PLATFORM_OWNER": return prefix + "admin-dashboard.html";
            default: return prefix + "customer-dashboard.html";
        }
    },

    setSessionUser(user) {
        if (user) {
            localStorage.setItem("ebdp_user", JSON.stringify(user));
        }
    },

    getSessionUser() {
        try {
            const raw = localStorage.getItem("ebdp_user");
            return raw ? JSON.parse(raw) : null;
        } catch (_) {
            return null;
        }
    },

    async logout() {
        try {
            await window.EbdpApi.logout();
        } catch (_) {}
        localStorage.removeItem("ebdp_user");
        window.location.href = (window.location.pathname.includes("/pages/") ? "login.html" : "pages/login.html");
    }
};
