(function () {
    "use strict";

    var sidebar = document.getElementById("sidebar");
    var menuToggles = document.querySelectorAll("[data-menu-toggle]");

    menuToggles.forEach(function (button) {
        button.addEventListener("click", function () {
            if (!sidebar) {
                return;
            }
            var open = sidebar.classList.toggle("open");
            button.setAttribute("aria-expanded", open ? "true" : "false");
        });
    });

    if (sidebar) {
        sidebar.querySelectorAll(".nav-item").forEach(function (link) {
            link.addEventListener("click", function () {
                sidebar.classList.remove("open");
                menuToggles.forEach(function (button) {
                    button.setAttribute("aria-expanded", "false");
                });
            });
        });
    }

    var modal = document.getElementById("confirm-modal");
    var modalText = document.getElementById("confirm-text");
    var pendingForm = null;

    function closeModal() {
        if (!modal) {
            return;
        }
        modal.classList.remove("open");
        modal.setAttribute("aria-hidden", "true");
        pendingForm = null;
    }

    if (modal) {
        document.querySelectorAll("form[data-confirm]").forEach(function (form) {
            form.addEventListener("submit", function (event) {
                if (form.dataset.confirmed === "true") {
                    return;
                }
                event.preventDefault();
                pendingForm = form;
                if (modalText) {
                    modalText.textContent = form.getAttribute("data-confirm") || "¿Está seguro de continuar?";
                }
                modal.classList.add("open");
                modal.setAttribute("aria-hidden", "false");
            });
        });

        modal.querySelectorAll("[data-modal-cancel]").forEach(function (button) {
            button.addEventListener("click", closeModal);
        });

        var accept = modal.querySelector("[data-modal-accept]");
        if (accept) {
            accept.addEventListener("click", function () {
                if (!pendingForm) {
                    closeModal();
                    return;
                }
                var form = pendingForm;
                form.dataset.confirmed = "true";
                closeModal();
                form.submit();
            });
        }

        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape" && modal.classList.contains("open")) {
                closeModal();
            }
        });
    }

    document.querySelectorAll("[data-flash-close]").forEach(function (button) {
        button.addEventListener("click", function () {
            var flash = button.closest(".flash");
            if (flash) {
                flash.remove();
            }
        });
    });
})();
