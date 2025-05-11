function disableSubmitButton(form) {
    const submitButton = form.querySelector('button[type="submit"]');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.classList.add('uk-disabled');
    }
    return true;
}

document.addEventListener('DOMContentLoaded', function () {
    // Handle duplicate event form
    document.querySelectorAll('form[action*="/duplicate"]').forEach(form => {
        form.addEventListener('submit', function () {
            disableSubmitButton(this);
        });
    });

    // Handle edit event form
    document.querySelectorAll('form[action*="/edit"]').forEach(form => {
        form.addEventListener('submit', function () {
            disableSubmitButton(this);
        });
    });
}); 