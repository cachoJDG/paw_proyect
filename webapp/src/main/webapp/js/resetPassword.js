function disableSubmitButton(form) {
    const submitButton = form.querySelector('button[type="submit"]');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.classList.add('uk-disabled');
    }
    return true;
}

document.addEventListener("DOMContentLoaded", () => {
    const form = document.querySelector('form');
    const newPassword = document.getElementById('new-password');
    const confirmPassword = document.getElementById('confirm-password');
    const errorMsg = document.getElementById('password-error');

    // Remove the input event listeners and only validate on form submission
    form.addEventListener('submit', function (e) {
        if (newPassword.value !== confirmPassword.value) {
            e.preventDefault(); // Prevent form submission

            // Show inline error using the message from JSP
            errorMsg.style.display = 'block';
            errorMsg.innerHTML = '<p class="uk-margin-remove"><span uk-icon="warning"></span>' + passwordMismatchMessage + '</p>';
            errorMsg.className = 'uk-alert-danger uk-padding-small uk-border-rounded';

            // Highlight the fields
            confirmPassword.classList.add('uk-form-danger');

            return false;
        } else {
            errorMsg.style.display = 'none';
            confirmPassword.classList.remove('uk-form-danger');
            disableSubmitButton(form);
        }
    });
});