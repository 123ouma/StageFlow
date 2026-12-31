
document.addEventListener("DOMContentLoaded", () => {

    const root = document.documentElement;

    const sidebar = document.getElementById("sidebar");
    const overlay = document.getElementById("sidebarOverlay");
    const menuToggle = document.getElementById("menuToggle");
    const themeToggle = document.getElementById("themeToggle");
    const currentDate = document.getElementById("currentDate");

    // ==========================================
    // ICONES LUCIDE
    // ==========================================

    function refreshIcons() {

        if (window.lucide) {
            window.lucide.createIcons();
        }

    }

    // ==========================================
    // MODE SOMBRE / MODE CLAIR
    // ==========================================

    function applyTheme(theme) {

        const isDark = theme === "dark";

        root.setAttribute("data-theme", theme);
        root.setAttribute("data-bs-theme", theme);

        if (themeToggle) {

            themeToggle.innerHTML = isDark
                ? '<i data-lucide="sun"></i>'
                : '<i data-lucide="moon"></i>';

            themeToggle.setAttribute(
                "aria-label",
                isDark
                    ? "Activer le mode clair"
                    : "Activer le mode sombre"
            );

            themeToggle.setAttribute(
                "aria-pressed",
                String(isDark)
            );

            themeToggle.title = isDark
                ? "Activer le mode clair"
                : "Activer le mode sombre";

        }

        refreshIcons();

    }

    // RECUPERATION DU THEME ENREGISTRE

    let savedTheme = null;

    try {

        savedTheme = localStorage.getItem(
            "stageflow-theme"
        );

    } catch (error) {

        console.warn("Stockage local indisponible.");

    }

    applyTheme(
        savedTheme === "dark" ? "dark" : "light"
    );

    // CHANGEMENT DU THEME

    themeToggle?.addEventListener("click", () => {

        const currentTheme =
            root.getAttribute("data-theme");

        const nextTheme =
            currentTheme === "dark" ? "light" : "dark";

        try {

            localStorage.setItem(
                "stageflow-theme", nextTheme
            );

        } catch (error) {

            console.warn("Theme non sauvegarde.");

        }

        applyTheme(nextTheme);

    });

    // ==========================================
    // SIDEBAR RESPONSIVE
    // ==========================================

    function openSidebar() {

        sidebar?.classList.add("open");
        overlay?.classList.add("visible");

        menuToggle?.setAttribute(
            "aria-expanded", "true"
        );

    }

    function closeSidebar() {

        sidebar?.classList.remove("open");
        overlay?.classList.remove("visible");

        menuToggle?.setAttribute(
            "aria-expanded", "false"
        );

    }

    menuToggle?.addEventListener("click", () => {

        if (sidebar?.classList.contains("open")) {

            closeSidebar();

        } else {

            openSidebar();

        }

    });

    overlay?.addEventListener(
        "click", closeSidebar
    );

    document.addEventListener("keydown", event => {

        if (event.key === "Escape") {

            closeSidebar();

        }

    });

    // ==========================================
    // DATE ACTUELLE DANS LE HEADER
    // ==========================================

    if (currentDate) {

        currentDate.textContent =
            new Date().toLocaleDateString("fr-FR", {

                weekday: "long",
                day: "numeric",
                month: "long",
                year: "numeric"

            });

    }

    // ==========================================
    // INITIALISATION DES ICONES
    // ==========================================

    refreshIcons();

    console.log(
        "StageFlow : interface globale initialisee."
    );

});

// CHARGEMENT FINAL DES ICONES

window.addEventListener("load", () => {

    if (window.lucide) {

        window.lucide.createIcons();

    }

});
