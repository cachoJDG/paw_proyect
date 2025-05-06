document.addEventListener("DOMContentLoaded", function () {
    const modal = document.getElementById(`infoModal-${sessionId}`);
    const openModalBtn = document.getElementById(`seeDetails-${sessionId}`);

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
        console.error(`Open button with id 'seeDetails-${sessionId}' not found in the DOM.`);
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

// Función para cerrar automáticamente la alerta después de unos segundos
document.addEventListener('DOMContentLoaded', function() {
    const editBtn = document.getElementById('editUsersBtn');
    if (editBtn) {
        editBtn.addEventListener('click', function () {
            document.querySelectorAll('.delete-user-form').forEach(form => {
                form.style.display = form.style.display === 'none' ? 'block' : 'none';
            });
        });
    }

    const alertElement = document.getElementById('error-alert');
    if (alertElement) {
        setTimeout(function() {
            UIkit.alert(alertElement).close();
        }, 2000); // La alerta se cerrará después de 3 segundos (3000ms)
    }
    document.querySelectorAll('.remove-user-btn').forEach(button => {
        button.addEventListener('click', function() {
            // Get user email and userId from the button's data attributes
            const userEmail = button.dataset.email;
            const userId = button.dataset.userid;
            const sessionId = button.dataset.sessionid;  // Session ID (you may need to pass this too)
            const eventId = button.dataset.eventid;  // Event ID (if required)

            // Set the email and userId in the modal
            document.getElementById('userEmailToRemove').textContent = userEmail;
            document.getElementById('userIdToRemove').value = userId;

            // Update the form action dynamically to match the correct URL
            const actionUrl = `/session/${sessionId}/removeUser`;  // Update if needed
            document.getElementById('removeUserForm').action = actionUrl;

            // Open the modal
            UIkit.modal('#removeUserModal').show();
        });
    });
});
