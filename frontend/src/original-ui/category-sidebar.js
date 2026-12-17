// ============================================================================
// Slide-Out Category Sidebar Controller
// ============================================================================

document.addEventListener("DOMContentLoaded", () => {
    const drawer = document.getElementById("categorySidebarDrawer");
    const backdrop = document.getElementById("categorySidebarBackdrop");
    const openButtons = document.querySelectorAll("[data-open-category-sidebar]");
    const closeButton = document.getElementById("closeCategorySidebarBtn");

    if (!drawer || !backdrop) return;
    let lastTrigger = null;

    const openSidebar = (event) => {
        lastTrigger = event?.currentTarget || document.activeElement;
        drawer.classList.add("open");
        backdrop.classList.add("show");
        drawer.setAttribute("aria-hidden", "false");
        if (closeButton) closeButton.focus();
    };

    const closeSidebar = () => {
        if (document.activeElement && drawer.contains(document.activeElement)) {
            document.activeElement.blur();
        }
        drawer.classList.remove("open");
        backdrop.classList.remove("show");
        drawer.setAttribute("aria-hidden", "true");
        if (lastTrigger && typeof lastTrigger.focus === "function") {
            lastTrigger.focus();
        }
    };

    openButtons.forEach(btn => btn.addEventListener("click", openSidebar));
    if (closeButton) closeButton.addEventListener("click", closeSidebar);
    backdrop.addEventListener("click", closeSidebar);
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") closeSidebar();
    });

    // Expand / Collapse Category Groups
    const groupHeaders = document.querySelectorAll(".category-group-header");
    groupHeaders.forEach(header => {
        header.addEventListener("click", () => {
            const targetId = header.getAttribute("data-group-target");
            const list = targetId ? document.getElementById(targetId) : null;
            if (!list) return;
            header.classList.toggle("collapsed");
            list.classList.toggle("collapsed");
        });
    });
});
