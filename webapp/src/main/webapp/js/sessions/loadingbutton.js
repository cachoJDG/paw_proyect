function disableSubmitButton(form) {
    var submitButton = form.querySelector('button[type="submit"]');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.innerHTML = '<div uk-spinner></div>';
    }
    return true;
}