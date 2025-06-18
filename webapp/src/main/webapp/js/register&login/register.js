function togglePassword(icon, fieldId, field2Id,field3Id) {
    const oldfield = document.getElementById(fieldId);
    const Field = document.getElementById(field2Id);
    const repeatField= document.getElementById(field3Id);

    if (oldfield.type === 'password') {
        repeatField.type = 'text';
        oldfield.type = 'text';
        Field.type = 'text';
        icon.setAttribute('uk-icon', 'icon: eye-slash');
    } else {
        oldfield.type = 'password';
        repeatField.type = 'password';
        Field.type = 'password';
        icon.setAttribute('uk-icon', 'icon: eye');
    }
}