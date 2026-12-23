document.addEventListener("DOMContentLoaded", function () {
    const modalElement = document.getElementById("confirmDeleteModal");

    if (!modalElement) return;

    modalElement.addEventListener("show.bs.modal", function (event) {
        const button = event.relatedTarget;

        const id = button.getAttribute("data-id");
        const url = button.getAttribute("data-url");
        const name = button.getAttribute("data-name");
        const param = button.getAttribute("data-param") || "id";

        document.getElementById("deleteItemName").textContent =
            name || "bản ghi này";

        const form = document.getElementById("confirmDeleteForm");
        form.action = url;

        const input = document.getElementById("deleteItemId");
        input.name = param;
        input.value = id;
    });
});