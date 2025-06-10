document.addEventListener('DOMContentLoaded', () => {
    // 1) Buscamos si vino un activeTab en la URL
    const params = new URLSearchParams(window.location.search);
    const activeTab = params.get('activeTab'); // puede ser 'myGroups', 'joinedGroups' o null

    if (activeTab) {
        // 2) Calculamos el índice de la pestaña: 0 = All, 1 = My, 2 = Joined
        const idx = activeTab === 'myGroups' ? 1
            : activeTab === 'joinedGroups' ? 2
                : 0;

        // 3) Pedimos a UIkit que muestre esa pestaña
        const tab = UIkit.tab(document.querySelector('ul[uk-tab]'));
        tab.show(idx);
    }

    const modalToOpen = document.body.getAttribute('data-open-modal');
    if (modalToOpen) {
        openModal(modalToOpen);
    }

    // Mostrar filtros automáticamente si hay algún filtro aplicado
    const toggleBtn = document.getElementById('toggle-filters-btn');
    const filtersContainer = document.getElementById('filters-container');



    // Verificar si hay algún filtro aplicado
    const hasActiveFilters = params.get('location') || params.get('groupName') ||
        params.get('startDate') || params.get('endDate') ||
        params.get('isPrivate') || params.get('sport') || params.get('withFriends');

    if (hasActiveFilters && filtersContainer) {
        filtersContainer.style.display = 'block';
    }

    // Mantener el comportamiento del toggle
    if (toggleBtn && filtersContainer) {
        toggleBtn.addEventListener('click', () => {
            filtersContainer.style.display =
                filtersContainer.style.display === 'none' ? 'block' : 'none';
        });
    }

    const filterForm = document.getElementById('filterForm');
    if (!filterForm) return;
    filterForm.addEventListener('submit', function() {
        // antes de enviar, forzamos page = 1
        const pageInput = filterForm.querySelector('input[name="page"]');
        if (pageInput) pageInput.value = '1';
    });
});

function disableSubmitButton(form) {
    const submitButton = form.querySelector('input[type="submit"]');
    if (submitButton) {
        submitButton.disabled = true;
    }
    return true;
}