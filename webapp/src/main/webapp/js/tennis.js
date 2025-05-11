document.addEventListener('DOMContentLoaded', function () {
    // DOM Elements
    const matchForm = document.getElementById('matchForm');
    const addSetBtn = document.getElementById('addSetBtn');
    const setsContainer = document.getElementById('sets-container');
    const matchResults = document.getElementById('matchResults');
    const player1Name = document.querySelector('#player1 h3');
    const player2Name = document.querySelector('#player2 h3');

    // Set current date as default
    document.getElementById('date').valueAsDate = new Date();

    // Load saved matches
    loadMatches();

    // Event Listeners
    matchForm.addEventListener('submit', saveMatch);
    addSetBtn.addEventListener('click', addNewSet);

    // Add New Set
    function addNewSet() {
        const setCount = document.querySelectorAll('.set').length + 1;

        const setDiv = document.createElement('div');
        setDiv.className = 'set';
        setDiv.innerHTML = `
            <div class="set-header">
                <span>Set ${setCount}</span>
                <button type="button" class="remove-set-btn" onclick="this.parentElement.parentElement.remove()">×</button>
            </div>
            <div class="set-scores">
                <div class="player-score">
                    <label>Player 1:</label>
                    <input type="number" min="0" max="7" class="p1-score" required>
                </div>
                <div class="player-score">
                    <label>Player 2:</label>
                    <input type="number" min="0" max="7" class="p2-score" required>
                </div>
            </div>
        `;

        setsContainer.appendChild(setDiv);

        // Style the remove button
        const removeBtn = setDiv.querySelector('.remove-set-btn');
        removeBtn.style.backgroundColor = 'transparent';
        removeBtn.style.color = '#d32f2f';
        removeBtn.style.border = 'none';
        removeBtn.style.fontSize = '1.5rem';
        removeBtn.style.cursor = 'pointer';
        removeBtn.style.padding = '0 0.5rem';
        removeBtn.style.float = 'right';
    }

    // Disable submit button
    function disableSubmitButton(form) {
        const submitButton = form.querySelector('button[type="submit"]');
        if (submitButton) {
            submitButton.disabled = true;
            submitButton.classList.add('uk-disabled');
        }
        return true;
    }

    // Save Match
    function saveMatch(e) {
        e.preventDefault();
        disableSubmitButton(matchForm);

        // Get form data
        const date = document.getElementById('date').value;
        const notes = document.getElementById('notes').value;

        // Get all sets
        const sets = [];
        const setElements = document.querySelectorAll('.set');

        setElements.forEach(set => {
            const p1Score = parseInt(set.querySelector('.p1-score').value);
            const p2Score = parseInt(set.querySelector('.p2-score').value);

            sets.push({
                player1: p1Score,
                player2: p2Score
            });
        });

        // Calculate winner
        let p1Sets = 0;
        let p2Sets = 0;

        sets.forEach(set => {
            if (set.player1 > set.player2) {
                p1Sets++;
            } else if (set.player2 > set.player1) {
                p2Sets++;
            }
        });

        const winner = p1Sets > p2Sets ? 1 : 2;

        // Create match object
        const match = {
            id: Date.now(),
            date: date,
            player1: player1Name.textContent,
            player2: player2Name.textContent,
            sets: sets,
            winner: winner,
            notes: notes
        };

        // Save match to localStorage
        saveMatchToStorage(match);

        // Display the match
        displayMatch(match);

        // Reset form
        matchForm.reset();
        document.getElementById('date').valueAsDate = new Date();

        // Clear additional sets
        setsContainer.innerHTML = '';

        // Show success message
        alert('Match result saved successfully!');
    }

    // Save match to localStorage
    function saveMatchToStorage(match) {
        let matches = JSON.parse(localStorage.getItem('tennisMatches')) || [];
        matches.push(match);
        localStorage.setItem('tennisMatches', JSON.stringify(matches));
    }

    // Load matches from localStorage
    function loadMatches() {
        const matches = JSON.parse(localStorage.getItem('tennisMatches')) || [];

        if (matches.length === 0) {
            return;
        }

        // Clear "no results" message
        matchResults.innerHTML = '';

        // Display matches in reverse chronological order
        matches.sort((a, b) => new Date(b.date) - new Date(a.date))
            .forEach(match => {
                displayMatch(match);
            });
    }

    // Display a match in the results section
    function displayMatch(match) {
        // Remove "no results" message if it exists
        const noResults = matchResults.querySelector('.no-results');
        if (noResults) {
            noResults.remove();
        }

        const matchCard = document.createElement('div');
        matchCard.className = 'match-card';
        matchCard.dataset.id = match.id;

        // Format date
        const formattedDate = new Date(match.date).toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'long',
            day: 'numeric'
        });

        // Create sets display
        const setsHTML = match.sets.map((set, index) => {
            return `<div class="set-result">Set ${index + 1}: ${set.player1}-${set.player2}</div>`;
        }).join('');

        // Determine winner
        const winner = match.winner === 1 ? match.player1 : match.player2;

        matchCard.innerHTML = `
            <div class="match-header">
                <span class="match-date">${formattedDate}</span>
                <button class="delete-btn" onclick="deleteMatch(${match.id})">Delete</button>
            </div>
            <div class="match-players">
                <span class="${match.winner === 1 ? 'winner' : ''}">${match.player1}</span>
                <span class="match-score">vs</span>
                <span class="${match.winner === 2 ? 'winner' : ''}">${match.player2}</span>
            </div>
            <div class="match-sets">
                ${setsHTML}
            </div>
            <div class="match-result">
                Winner: <span class="winner">${winner}</span>
            </div>
            ${match.notes ? `<div class="match-notes">${match.notes}</div>` : ''}
        `;

        // Add to results
        matchResults.prepend(matchCard);
    }

    // Make deleteMatch function global
    window.deleteMatch = function (id) {
        if (confirm('Are you sure you want to delete this match?')) {
            // Remove from localStorage
            let matches = JSON.parse(localStorage.getItem('tennisMatches')) || [];
            matches = matches.filter(match => match.id !== id);
            localStorage.setItem('tennisMatches', JSON.stringify(matches));

            // Remove from DOM
            const matchCard = document.querySelector(`.match-card[data-id="${id}"]`);
            if (matchCard) {
                matchCard.remove();
            }

            // Show "no results" message if no matches left
            if (matches.length === 0) {
                matchResults.innerHTML = '<p class="no-results">No matches recorded yet.</p>';
            }
        }
    };
});