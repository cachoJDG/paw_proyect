document.addEventListener('DOMContentLoaded', function() {
    if (document.body.getAttribute('data-open-password-modal') === 'true') {
        UIkit.modal('#modal-password').show();
    }
});