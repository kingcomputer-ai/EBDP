// ============================================================================
// EBDP REST API Client (Vercel Frontend -> Render Spring Boot Backend)
// Never embeds secrets or fakes authentication responses.
// ============================================================================

window.EBDP_API_BASE = window.EBDP_API_BASE || "http://localhost:8080/api";
window.EBDP_BACKEND_ORIGIN = window.EBDP_API_BASE.replace(/\/api\/?$/, "");

window.EbdpApi = {
    async request(path, options = {}) {
        const headers = Object.assign(
            { "Content-Type": "application/json" },
            options.headers || {}
        );

        const response = await fetch(
            window.EBDP_API_BASE + path,
            Object.assign({ credentials: "include" }, options, { headers })
        );

        let body = null;
        try {
            body = await response.json();
        } catch (_) {}

        if (!response.ok) {
            const errMsg = (body && (body.error || body.message))
                ? (body.error || body.message)
                : ("Request failed (" + response.status + ")");
            throw new Error(errMsg);
        }
        return body;
    },

    login(email, password) {
        return this.request("/auth/login", {
            method: "POST",
            body: JSON.stringify({ email, password })
        });
    },

    register(payload) {
        return this.request("/auth/register", {
            method: "POST",
            body: JSON.stringify(payload)
        });
    },

    forgotPassword(email) {
        return this.request("/auth/forgot-password", {
            method: "POST",
            body: JSON.stringify({ email })
        });
    },

    validateResetToken(token) {
        return this.request("/auth/reset-password/validate?token=" + encodeURIComponent(token));
    },

    resetPassword(token, newPassword) {
        return this.request("/auth/reset-password", {
            method: "POST",
            body: JSON.stringify({ token, newPassword })
        });
    },

    me() {
        return this.request("/auth/me");
    },

    logout() {
        return this.request("/auth/logout", { method: "POST" });
    },

    getCategories() {
        return this.request("/public/categories");
    },

    searchTechnicians(params = {}) {
        const qs = new URLSearchParams();
        if (params.categoryId) qs.append("categoryId", params.categoryId);
        if (params.keyword) qs.append("keyword", params.keyword);
        if (params.minRating) qs.append("minRating", params.minRating);
        if (params.sort) qs.append("sort", params.sort);
        return this.request("/public/technicians?" + qs.toString());
    },

    healthCheck() {
        return this.request("/health");
    }
};
