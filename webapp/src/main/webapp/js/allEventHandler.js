function disableSubmitButton(form) {
    const submitButton = form.querySelector('button[type="submit"]');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.classList.add('uk-disabled');
    }
    return true;
}

// Función para cerrar automáticamente la alerta después de unos segundos
document.addEventListener('DOMContentLoaded', function () {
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
        setTimeout(function () {
            UIkit.alert(alertElement).close();
        }, 2000); // La alerta se cerrará después de 3 segundos (3000ms)
    }
    document.querySelectorAll('.remove-user-btn').forEach(button => {
        button.addEventListener('click', function () {
            // Get user email and userId from the button's data attributes
            const userEmail = button.dataset.email;
            const userId = button.dataset.userid;
            const sessionId = button.dataset.sessionid;  // Session ID (you may need to pass this too)
            const eventId = button.dataset.eventid;  // Event ID (if required)

            // Set the email and userId in the modal
            document.getElementById('userEmailToRemove').textContent = userEmail;
            document.getElementById('userIdToRemove').value = userId;

            // Update the form action dynamically to match the correct URL
            const actionUrl = contextPath + `/session/${sessionId}/removeUser`;  // Update if needed
            document.getElementById('removeUserForm').action = actionUrl;

            // Open the modal
            UIkit.modal('#removeUserModal').show();
        });
    });

    // Add event listener to the remove user form
    const removeUserForm = document.getElementById('removeUserForm');
    if (removeUserForm) {
        removeUserForm.addEventListener('submit', function () {
            disableSubmitButton(this);
        });
    }
});

document.addEventListener('DOMContentLoaded', function () {
    // Attach to all duplicate modals
    document.querySelectorAll('[id^="duplicate-modal-"]').forEach(function (modal) {
        const dateInput = modal.querySelector('input[name="scheduledAt"]');
        dateInput.addEventListener('change', () => {
            const date = new Date(dateInput.value);

            if (!isNaN(date.getTime())) {
                let minutes = date.getMinutes();
                let remainder = minutes % 10;

                if (remainder !== 0) {
                    if (remainder < 5) {
                        minutes -= remainder;
                    } else {
                        minutes += (10 - remainder);
                    }

                    date.setMinutes(minutes);
                    date.setSeconds(0);
                    date.setMilliseconds(0);

                    const offsetMinutes = date.getTimezoneOffset();
                    date.setMinutes(date.getMinutes() - offsetMinutes);
                    dateInput.value = date.toISOString().slice(0, 16);
                }
            }
        });
    });
});
