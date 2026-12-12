(() => {
    const storageKey = "quickbite-theme";
    const root = document.documentElement;
    const savedTheme = localStorage.getItem(storageKey);
    const systemPrefersDark = window.matchMedia
        && window.matchMedia("(prefers-color-scheme: dark)").matches;
    let theme = savedTheme === "light" || savedTheme === "dark"
        ? savedTheme
        : (systemPrefersDark ? "dark" : "light");

    const applyTheme = (nextTheme, persist) => {
        theme = nextTheme;
        root.dataset.theme = theme;
        root.style.colorScheme = theme;
        if (persist) {
            localStorage.setItem(storageKey, theme);
        }
    };

    applyTheme(theme, false);

    const addToggle = () => {
        const toggle = document.createElement("button");
        toggle.type = "button";
        toggle.className = "theme-toggle";
        toggle.setAttribute("aria-pressed", String(theme === "dark"));
        toggle.setAttribute("aria-label", theme === "dark" ? "Switch to light mode" : "Switch to dark mode");

        const updateLabel = () => {
            const label = theme === "dark" ? "Light mode" : "Dark mode";
            toggle.textContent = label;
            toggle.setAttribute("aria-label", `Switch to ${label.toLowerCase()}`);
            toggle.setAttribute("aria-pressed", String(theme === "dark"));
        };

        const navLinks = document.querySelector(".nav-links");
        if (navLinks) {
            navLinks.appendChild(toggle);
        } else {
            toggle.classList.add("theme-toggle--floating");
            document.body.appendChild(toggle);
        }

        updateLabel();
        toggle.addEventListener("click", () => {
            applyTheme(theme === "dark" ? "light" : "dark", true);
            updateLabel();
        });
    };

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", addToggle, { once: true });
    } else {
        addToggle();
    }
})();
