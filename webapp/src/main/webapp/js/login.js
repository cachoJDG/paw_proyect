document.addEventListener("DOMContentLoaded", function() {
    document.getElementById("openResendModal").click();
});

function togglePassword(icon, fieldId) {
    const field = document.getElementById(fieldId);

    if (field.type === 'password') {
        field.type = 'text';
        icon.setAttribute('uk-icon', 'icon: eye-slash');
    } else {
        field.type = 'password';
        icon.setAttribute('uk-icon', 'icon: eye');
    }
}