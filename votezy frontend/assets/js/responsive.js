document.addEventListener("DOMContentLoaded", function () {

    // Responsive tables
    document.querySelectorAll("table").forEach(function (table) {
        if (table.closest(".table-responsive, .votezy-table-scroll")) return;

        const wrapper = document.createElement("div");
        wrapper.className = "votezy-table-scroll";
        table.parentNode.insertBefore(wrapper, table);
        wrapper.appendChild(table);
    });

    // Responsive dashboard statistics
    const voterCount = document.getElementById("voterCount");

    if (voterCount) {
        const row = voterCount.closest(".row");

        if (row) {
            row.classList.add("votezy-stat-row", "g-3");
        }
    }

    const nav = document.querySelector(".navbar");

    if (!nav) return;

    const menu = nav.querySelector(".navbar-collapse");
    const links = nav.querySelector(".navbar-nav");

    if (!menu || !links) return;

    // Consolidate the administrator navigation
    const approvalBar = Array.from(
        document.querySelectorAll("body > div")
    ).find(function (element) {
        return element.querySelector('a[href="accounts.html"]') &&
               element.querySelector('button[onclick*="Votezy.logout"]');
    });

    if (approvalBar) {

        if (!links.querySelector('a[href="accounts.html"]')) {
            const item = document.createElement("li");
            item.className = "nav-item";

            const link = document.createElement("a");
            link.className = "nav-link text-white";
            link.href = "accounts.html";
            link.textContent = "Account Approvals";

            item.appendChild(link);
            links.appendChild(item);
        }

        let logout = nav.querySelector(
            'button.logout-btn, button[onclick*="logout"]'
        );

        if (!logout) {
            logout = document.createElement("button");
            logout.className = "btn btn-danger";
        }

        logout.type = "button";
        logout.textContent = "Logout";
        logout.removeAttribute("onclick");
        logout.onclick = function () {
            window.Votezy.logout();
        };

        const item = document.createElement("li");
        item.className = "nav-item ms-lg-2";
        item.appendChild(logout);
        links.appendChild(item);

        approvalBar.remove();
    }

    // Mobile navigation toggle
    if (!nav.querySelector(".navbar-toggler, .votezy-nav-toggle")) {

        menu.classList.add("votezy-nav-menu");

        if (!menu.id) menu.id = "votezyNavigation";

        const toggle = document.createElement("button");
        toggle.type = "button";
        toggle.className = "votezy-nav-toggle";
        toggle.textContent = "Menu";
        toggle.setAttribute("aria-controls", menu.id);
        toggle.setAttribute("aria-expanded", "false");

        toggle.addEventListener("click", function () {
            const expanded = menu.classList.toggle("votezy-expanded");
            toggle.setAttribute("aria-expanded", String(expanded));
        });

        menu.parentNode.insertBefore(toggle, menu);
    }
});