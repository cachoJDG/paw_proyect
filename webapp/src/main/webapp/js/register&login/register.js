function togglePassword(icon, fieldId, field2Id) {
    const field = document.getElementById(fieldId);
    const repeatField = document.getElementById(field2Id);

    if (field.type === 'password') {
        repeatField.type = 'text';
        field.type = 'text';
        icon.setAttribute('uk-icon', 'icon: eye-slash');
    } else {
        field.type = 'password';
        repeatField.type = 'password';
        icon.setAttribute('uk-icon', 'icon: eye');
    }
}