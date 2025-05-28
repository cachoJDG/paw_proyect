document.addEventListener('DOMContentLoaded', function() {
    // Código existente para abrir el modal de contraseña
    if (document.body.getAttribute('data-open-password-modal') === 'true') {
        UIkit.modal('#modal-password').show();
    }

    // Código para cerrar alertas automáticamente después de 3 segundos
    const alerts = document.querySelectorAll('[uk-alert]');

    alerts.forEach(function(alert) {
        setTimeout(function() {
            // Usar la API de UIkit para cerrar la alerta con animación
            UIkit.alert(alert).close();
        }, 3000); // 3000 ms = 3 segundos
    });
});