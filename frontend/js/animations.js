// ============================================================================
// EBDP Animations: IntersectionObserver Scroll-Reveal, Counters, & Toasts
// ============================================================================

(function () {
    function initScrollReveal() {
        const targets = document.querySelectorAll(".reveal");
        if (!targets.length) return;

        if (!("IntersectionObserver" in window)) {
            targets.forEach(el => el.classList.add("is-visible"));
            return;
        }

        const observer = new IntersectionObserver((entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    entry.target.classList.add("is-visible");
                    observer.unobserve(entry.target);
                }
            });
        }, { threshold: 0.12 });

        targets.forEach(el => observer.observe(el));
    }

    function showToast(message) {
        let container = document.getElementById("ebdpToastContainer");
        if (!container) {
            container = document.createElement("div");
            container.id = "ebdpToastContainer";
            container.className = "toast-container";
            document.body.appendChild(container);
        }
        const toast = document.createElement("div");
        toast.className = "toast toast-enter";
        toast.textContent = message;
        container.appendChild(toast);
        setTimeout(() => toast.remove(), 3500);
    }

    window.EbdpAnimations = { initScrollReveal, showToast };

    document.addEventListener("DOMContentLoaded", initScrollReveal);
})();
