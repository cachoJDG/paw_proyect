document.addEventListener("DOMContentLoaded", function () {
    const modal = document.getElementById(`infoModal-${sessionId}`);
    const openModalBtn = document.getElementById(`seeMembers-${sessionId}`);

    if (!modal) {
        console.error(`Modal with id 'infoModal-${sessionId}' not found in the DOM.`);
        return;
    }

    const closeModalBtn = modal.querySelector(`.close-btn-${sessionId}`);
    if (!closeModalBtn) {
        console.error(`Close button with class 'close-btn-${sessionId}' not found in the modal.`);
        return;
    }

    if (!openModalBtn) {
        console.error(`Open button with id 'seeMembers-${sessionId}' not found in the DOM.`);
        return;
    }

    openModalBtn.addEventListener("click", function () {
        modal.style.display = "block";
    });

    closeModalBtn.addEventListener("click", function () {
        modal.style.display = "none";
    });

    window.addEventListener("click", function (event) {
        if (event.target === modal) {
            modal.style.display = "none";
        }
    });
});