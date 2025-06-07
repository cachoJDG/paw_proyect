document.addEventListener('DOMContentLoaded', function () {
    if (document.body.getAttribute('data-open-password-modal') === 'true') {
        UIkit.modal('#modal-password').show();
    }

    const alerts = document.querySelectorAll('[uk-alert]');

    alerts.forEach(function (alert) {
        setTimeout(function () {
            UIkit.alert(alert).close();
        }, 3000);
    });

    const editProfileBtn = document.getElementById('editProfileBtn');
    const profileFields = document.querySelectorAll('.profile-field');
    const saveChangesContainer = document.getElementById('saveChangesContainer');
    const profileForm = document.getElementById('profileForm');

    if (editProfileBtn) {
        editProfileBtn.addEventListener('click', function () {
            const isEditing = editProfileBtn.getAttribute('data-editing') === 'true';

            editProfileBtn.setAttribute('data-editing', !isEditing);

            if (!isEditing) {
                editProfileBtn.classList.remove('uk-button-default');
                editProfileBtn.classList.add('uk-button-primary');
            } else {
                editProfileBtn.classList.remove('uk-button-primary');
                editProfileBtn.classList.add('uk-button-default');
            }

            profileFields.forEach(function (field) {
                if (field.tagName === 'SELECT') {
                    field.disabled = isEditing;
                } else {
                    field.readOnly = isEditing;
                }
            });

            saveChangesContainer.style.display = isEditing ? 'none' : 'block';
        });

        profileForm.addEventListener('submit', function () {
            profileFields.forEach(function (field) {
                if (field.tagName === 'SELECT') {
                    field.disabled = true;
                } else {
                    field.readOnly = true;
                }
            });

            // Ocultar botón de guardar
            saveChangesContainer.style.display = 'none';

            editProfileBtn.classList.remove('uk-button-primary');
            editProfileBtn.classList.add('uk-button-default');
            editProfileBtn.setAttribute('data-editing', 'false');
        });
    }
});