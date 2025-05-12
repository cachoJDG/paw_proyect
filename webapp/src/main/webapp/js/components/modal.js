// Se espera que el DOM esté cargado para agregar los eventos
document.addEventListener('DOMContentLoaded', function() {
    const modal = document.getElementById('create-session-modal');
    const closeBtn = modal.querySelector('.modal-close');

    // Cierra el modal al hacer clic en el botón de cerrar
    closeBtn.addEventListener('click', function() {
        modal.style.display = 'none';
    });

    const modalOpener = document.getElementById('modal-opener');
    if (modalOpener) {
        const modalId = modalOpener.getAttribute('data-open-modal');
        if (modalId) {
            openModal(modalId);
        }
    }

    // Cierra el modal al hacer clic en el overlay (fuera del contenido)
    modal.addEventListener('click', function(event) {
        if(event.target === modal) {
            modal.style.display = 'none';
        }
    });

    // Cierra el modal al presionar la tecla ESC
    document.addEventListener('keydown', function(event) {
        if (event.key === 'Escape') {
            modal.style.display = 'none';
        }
    });
});

// Función para abrir el modal. Puedes llamarla desde cualquier botón o enlace.
function openModal(modalId) {
    const modal = document.getElementById(modalId);
    if (modal) {
        modal.style.display = 'block';
    }
}