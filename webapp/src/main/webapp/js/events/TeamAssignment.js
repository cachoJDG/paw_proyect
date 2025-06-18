function disableSubmitButton(form) {
    const submitButton = form.querySelector('button[type="submit"]');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.classList.add('uk-disabled');
    }
    return true;
}
function validateTeamSizes() {
    const team1Container = document.getElementById("team1");
    const team2Container = document.getElementById("team2");

    const team1Count = team1Container.querySelectorAll(".participant").length;
    const team2Count = team2Container.querySelectorAll(".participant").length;

    if (team1Count > maxPlayers / 2 || team2Count > maxPlayers / 2) {
        const maxPlayers = document.getElementById('maxPlayers');
        maxPlayers.classList.add('show');
        setTimeout(() => {
            maxPlayers.classList.remove('show');
        }, 3000);
        return false;
    }
    return true;
}
document.addEventListener('DOMContentLoaded', () => {
    const button = document.getElementById("autoBtn");

    button.addEventListener("click", function () {
        checkMaxPlayers();
    });
    checkMaxPlayers();
});


function checkMaxPlayers() {
    const total =
        document.querySelectorAll('#team1 .participant').length +
        document.querySelectorAll('#team2 .participant').length +
        document.querySelectorAll('#unassigned .participant').length;

    const addButton = document.getElementById('addPlayers');
    if (total >= maxPlayers) {
        addButton.style.display = 'none';
    } else {
        addButton.style.display = 'block';
    }
}
function moveTo(teamId, button) {
    const participantDiv = button.closest(".participant");
    const targetTeamDiv = document.getElementById(teamId);
    if (!participantDiv || !targetTeamDiv) return;

    targetTeamDiv.appendChild(participantDiv);
    const actionsDiv = participantDiv.querySelector(".actions");
    if (teamId === "team1") {
        actionsDiv.innerHTML = `
                <button onclick="moveTo('team2', this)">2</button>
                <button onclick="moveTo('unassigned', this)">↩</button>`;
    } else if (teamId === "team2") {
        actionsDiv.innerHTML = `
                <button onclick="moveTo('team1', this)">1</button>
                <button onclick="moveTo('unassigned', this)">↩</button>`;
    } else {
        actionsDiv.innerHTML = `
                <button onclick="moveTo('team1', this)">1</button>
                <button onclick="moveTo('team2', this)">2</button>`;
    }
}

function saveTeams() {
    if (!validateTeamSizes()) {
        return;
    }
    const form = document.getElementById("saveForm");
    disableSubmitButton(form);

    // Clear previous inputs and error messages
    form.querySelectorAll("input[type='hidden']").forEach(el => el.remove());
    form.querySelectorAll(".global-error").forEach(el => el.remove());

    // Get participants from each team container
    const team1Container = document.getElementById("team1");
    const team2Container = document.getElementById("team2");
    const unassignedContainer = document.getElementById("unassigned");

    // Add team1 participants
    const team1Participants = team1Container.querySelectorAll(".participant");
    team1Participants.forEach(p => {
        const input = document.createElement("input");
        input.type = "hidden";
        input.name = "team1";
        input.value = p.dataset.id;
        form.appendChild(input);
    });

    // Add team2 participants
    const team2Participants = team2Container.querySelectorAll(".participant");
    team2Participants.forEach(p => {
        const input = document.createElement("input");
        input.type = "hidden";
        input.name = "team2";
        input.value = p.dataset.id;
        form.appendChild(input);
    });

    // Add unassigned participants
    const unassignedParticipants = unassignedContainer.querySelectorAll(".participant");
    unassignedParticipants.forEach(p => {
        const input = document.createElement("input");
        input.type = "hidden";
        input.name = "unasigned";  // Note: match the Java field name
        input.value = p.dataset.id;
        form.appendChild(input);
    });

    if (team1Participants.length === 0 || team2Participants.length === 0) {
        const errorDiv = document.createElement("div");
        errorDiv.className = "global-error form-error";
        errorDiv.textContent = document.getElementById('emptyTeamsError').value;
        form.insertBefore(errorDiv, form.firstChild);
        hideLoading();
        return;
    }

    showLoading();
    form.submit();
}

function toggleView(view) {
    const manualView = document.getElementById('manualView');
    const autoView = document.getElementById('autoView');
    const manualBtn = document.getElementById('manualBtn');
    const autoBtn = document.getElementById('autoBtn');
    const saveContainer = document.getElementById('saveContainer');

    if (view === 'manual') {
        manualView.classList.remove('hidden');
        autoView.classList.add('hidden');
        manualBtn.classList.add('active');
        autoBtn.classList.remove('active');
        saveContainer.style.display = 'flex';
    } else {
        manualView.classList.add('hidden');
        autoView.classList.remove('hidden');
        manualBtn.classList.remove('active');
        autoBtn.classList.add('active');
        saveContainer.style.display = 'none';
    }
    checkMaxPlayers();
}

function applyAutoAssignment() {
    const addButton = document.querySelector('#unassigned .uk-icon-button');

    // Clear existing teams
    document.getElementById('team1').innerHTML = '';
    document.getElementById('team2').innerHTML = '';
    document.getElementById('unassigned').innerHTML = '';

    // Copy participants from auto assignment to manual assignment
    copyParticipants('team1WithStats', 'team1');
    copyParticipants('team2WithStats', 'team2');
    copyParticipants('unassignedWithStats', 'unassigned');

    // Add the button back to unassigned container
    if (addButton) {
        document.getElementById('unassigned').appendChild(addButton);
    }

    // Switch to manual view
    toggleView('manual');

    // Show notification
    const notification = document.getElementById('notification');
    notification.classList.add('show');
    setTimeout(() => {
        notification.classList.remove('show');
    }, 3000);

    saveTeams();
}

function copyParticipants(sourceId, targetId) {
    const sourceContainer = document.getElementById(sourceId);
    const targetContainer = document.getElementById(targetId);

    if (!sourceContainer || !targetContainer) return;

    const participants = sourceContainer.querySelectorAll('.participant');
    participants.forEach(p => {
        const userId = p.dataset.id;
        const email = p.querySelector('span').textContent;

        const newParticipant = document.createElement('div');
        newParticipant.className = 'participant';
        newParticipant.dataset.id = userId;

        const span = document.createElement('span');
        span.textContent = email;

        const actions = document.createElement('div');
        actions.className = 'actions';

        if (targetId === 'team1') {
            actions.innerHTML = `
                    <button onclick="moveTo('team2', this)">2</button>
                    <button onclick="moveTo('unassigned', this)">↩</button>`;
        } else if (targetId === 'team2') {
            actions.innerHTML = `
                    <button onclick="moveTo('team1', this)">1</button>
                    <button onclick="moveTo('unassigned', this)">↩</button>`;
        } else {
            actions.innerHTML = `
                    <button onclick="moveTo('team1', this)">1</button>
                    <button onclick="moveTo('team2', this)">2</button>`;
        }

        newParticipant.appendChild(span);
        newParticipant.appendChild(actions);
        targetContainer.appendChild(newParticipant);
    });
}

function showLoading() {
    const overlay = document.getElementById('loadingOverlay');
    overlay.style.visibility = 'visible';
    overlay.style.opacity = '1';
}

// Hide loading overlay when page is fully loaded
window.addEventListener('load', function () {
    const overlay = document.getElementById('loadingOverlay');
    overlay.style.visibility = 'hidden';
    overlay.style.opacity = '0';
});


function filterParticipants() {
    const searchInput = document.getElementById('participantSearch');
    const filter = searchInput.value.toLowerCase();
    const participantItems = document.querySelectorAll('.participant-item');

    participantItems.forEach(item => {
        const email = item.querySelector('.participant-email').textContent.toLowerCase();
        if (email.includes(filter)) {
            item.style.display = '';
        } else {
            item.style.display = 'none';
        }
    });

    // Show/hide "no participants" message
    const noParticipantsItem = document.querySelector('.no-participants');
    if (noParticipantsItem) {
        const visibleItems = Array.from(participantItems).filter(item => item.style.display !== 'none');
        noParticipantsItem.style.display = visibleItems.length === 0 ? '' : 'none';
    }
}

// Add selected participants to the event
function addSelectedParticipants() {
    const form = document.getElementById('addParticipantsForm');
    const checked = form.querySelectorAll('input[name="newParticipants"]:checked');
    if (checked.length === 0) {
        UIkit.notification({
            message: '<spring:message code="event.assign.participants.none.selected"/>',
            status: 'warning',
            pos: 'top-center',
            timeout: 3000
        });
        return;
    }
    showLoading();
    form.submit();
}

// Hide loading overlay function
function hideLoading() {
    const overlay = document.getElementById('loadingOverlay');
    overlay.style.visibility = 'hidden';
    overlay.style.opacity = '0';
}

// cierra la alerta automáticamente a los 3s
setTimeout(() => {
    const alert = document.getElementById('js-limit-alert');
    if (alert) UIkit.alert(alert).close();
}, 3000);


document.addEventListener('DOMContentLoaded', function() {
    // Handle select all participants button
    const selectAllParticipantsBtn = document.getElementById('selectAllParticipantsBtn');
    if (selectAllParticipantsBtn) {
        let allSelected = false;
        const selectText = selectAllParticipantsBtn.getAttribute('data-select-text');
        const deselectText = selectAllParticipantsBtn.getAttribute('data-deselect-text');

        selectAllParticipantsBtn.addEventListener('click', function() {
            const checkboxes = document.querySelectorAll('#addParticipantsForm input[name="newParticipants"]');
            allSelected = !allSelected; // Toggle state

            // Update checkboxes
            checkboxes.forEach(checkbox => {
                checkbox.checked = allSelected;
            });

            // Update button text
            if (allSelected) {
                selectAllParticipantsBtn.innerHTML = '<span uk-icon="icon: close"></span> ' + deselectText;
                selectAllParticipantsBtn.classList.add('uk-button-primary');
                selectAllParticipantsBtn.classList.remove('uk-button-default');
            } else {
                selectAllParticipantsBtn.innerHTML = '<span uk-icon="icon: check"></span> ' + selectText;
                selectAllParticipantsBtn.classList.remove('uk-button-primary');
                selectAllParticipantsBtn.classList.add('uk-button-default');
            }
        });
    }
});