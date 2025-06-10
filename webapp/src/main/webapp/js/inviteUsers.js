function disableSubmitButton(form) {
    const submitButton = form.querySelector('button[type="submit"]');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.classList.add('uk-disabled');
    }
    return true;
}

document.addEventListener('DOMContentLoaded', function () {
    const inviteForm = document.querySelector('form[action*="/invite/new/"]');
    if (inviteForm) {
        inviteForm.addEventListener('submit', function () {
            disableSubmitButton(this);
        });
    }
    const selectAllBtn = document.getElementById('selectAllFriendsBtn');
    if (selectAllBtn) {
        let allSelected = false;
        const selectText = selectAllBtn.getAttribute('data-select-text');
        const deselectText = selectAllBtn.getAttribute('data-deselect-text');

        selectAllBtn.addEventListener('click', function() {
            const checkboxes = document.querySelectorAll('input[name="friendIds"]');
            allSelected = !allSelected; // Toggle state

            // Update checkboxes
            checkboxes.forEach(checkbox => {
                checkbox.checked = allSelected;
            });

            // Update button text
            if (allSelected) {
                selectAllBtn.innerHTML = '<span uk-icon="icon: close"></span> ' + deselectText;
                selectAllBtn.classList.add('uk-button-primary');
            } else {
                selectAllBtn.innerHTML = '<span uk-icon="icon: check"></span> ' + selectText;
                selectAllBtn.classList.remove('uk-button-primary');
            }
        });
    }
}); 