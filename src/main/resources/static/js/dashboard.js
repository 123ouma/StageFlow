
document.addEventListener("DOMContentLoaded", () => {

    const sidebar = document.getElementById("sidebar");
    const overlay = document.getElementById("sidebarOverlay");
    const menuToggle = document.getElementById("menuToggle");
    const themeToggle = document.getElementById("themeToggle");
    const currentDate = document.getElementById("currentDate");

    function refreshIcons() {
        if (window.lucide) {
            lucide.createIcons();
        }
    }

    function applyTheme(theme) {

        document.documentElement.setAttribute(
            "data-theme", theme
        );

        document.documentElement.setAttribute(
            "data-bs-theme", theme
        );

        if (themeToggle) {
            themeToggle.innerHTML = theme === "dark"
                ? '<i data-lucide="sun"></i>'
                : '<i data-lucide="moon"></i>';
        }

        refreshIcons();
    }

    let savedTheme = localStorage.getItem("stageflow-theme");

    applyTheme(savedTheme === "dark" ? "dark" : "light");

    themeToggle?.addEventListener("click", () => {

        const currentTheme =
            document.documentElement.getAttribute("data-theme");

        const nextTheme =
            currentTheme === "dark" ? "light" : "dark";

        localStorage.setItem("stageflow-theme", nextTheme);

        applyTheme(nextTheme);
    });

    menuToggle?.addEventListener("click", () => {
        sidebar?.classList.toggle("open");
        overlay?.classList.toggle("visible");
    });

    overlay?.addEventListener("click", () => {
        sidebar?.classList.remove("open");
        overlay?.classList.remove("visible");
    });

    if (currentDate) {
        currentDate.textContent =
            new Date().toLocaleDateString("fr-FR", {
                weekday: "long",
                day: "numeric",
                month: "long",
                year: "numeric"
            });
    }

    refreshIcons();
});
