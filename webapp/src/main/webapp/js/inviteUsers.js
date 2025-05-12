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
}); 