const setConfig = document.getElementById('set-config');
let currentSet = parseInt(setConfig.dataset.currentSet, 10);
const maxSets = parseInt(setConfig.dataset.maxSets, 10);

// Add more sets dynamically
document.getElementById('addSetBtn').addEventListener('click', function () {
    if (currentSet <= maxSets) {
        const setsContainer = document.getElementById('sets-container');

        const setDiv = document.createElement('div');
        setDiv.className = 'set';

        setDiv.innerHTML = `
            <div class="set-header">
                <span>Set ${currentSet}</span>
            </div>
            <div class="set-scores">
                <div class="player-score">
                    <label><spring:message code="label.team1"/></label>
                    <input type="number" name="stats[0].set${currentSet}GamesWon" min="0" max="7" class="p1-score" value="0" />
                    <p class="formError" id="error-set${currentSet}-t1"></p>
                </div>
                <div class="player-score">
                    <label><spring:message code="label.team2"/></label>
                    <input type="number" name='stats[1].set${currentSet}GamesWon' min="0" max="7" class="p2-score" value="0" />
                    <p class="formError" id='error-set${currentSet}-t2'></p>
                </div>
            </div>
        `;

        setsContainer.appendChild(setDiv);
        // const inputs = setDiv.querySelectorAll('input[type="number"]');
        // inputs.forEach(input => {
        //     input.defaultValue = '0';
        //     input.value        = '0';
        // });

        currentSet++;

        if (currentSet > maxSets) {
            const addSetBtn = document.getElementById('addSetBtn');
            addSetBtn.disabled = true;
            addSetBtn.style.display = 'none';
        }
    }
});

// For doubles matches, copy stats between team members
document.addEventListener('DOMContentLoaded', function () {
    const isDoubles = document.getElementById('isDoubles').value === 'true';
    console.log(isDoubles)

    if (isDoubles) {
        // We'll handle synchronizing team member stats on submit
        const form = document.querySelector('form');
        form.addEventListener('submit', function() {


            //IFS ARE NECESARY BECAUSE JS WILL SILENTLY CRASH DUE TO NULL POINTERS IF NOT CAREFUL.

            // PLAYER 1 → PLAYER 1 PARTNER
            const p1_set1Val = document.getElementsByName('stats[0].set1GamesWon')[0].value;
            const p1_set2Val = document.getElementsByName('stats[0].set2GamesWon')[0].value;
            document.getElementsByName('stats[2].set1GamesWon')[0].value    = p1_set1Val;
            document.getElementsByName('stats[2].set2GamesWon')[0].value    = p1_set2Val;

            const p1_set3 = document.getElementsByName('stats[0].set3GamesWon');
            if(p1_set3[0]){
                document.getElementsByName('stats[2].set3GamesWon')[0].value    = p1_set3[0].value;
            }
            const p1_set4 = document.getElementsByName('stats[0].set4GamesWon');
            if(p1_set4[0]){
                document.getElementsByName('stats[2].set4GamesWon')[0].value    = p1_set4[0].value;
            }
            const p1_set5 = document.getElementsByName('stats[0].set5GamesWon');
            if(p1_set5[0]){
                document.getElementsByName('stats[2].set5GamesWon')[0].value    = p1_set5[0].value;
            }

            const p1_acesVal =   document.getElementsByName('stats[0].aces')[0].value;
            const p1_dfVal   =   document.getElementsByName('stats[0].doubleFaults')[0].value;
            document.getElementsByName('stats[2].aces')[0].value             = p1_acesVal;
            document.getElementsByName('stats[2].doubleFaults')[0].value     = p1_dfVal;

            // PLAYER 2 → PLAYER 2 PARTNER

            const p2_set1Val = document.getElementsByName('stats[1].set1GamesWon')[0].value;
            const p2_set2Val = document.getElementsByName('stats[1].set2GamesWon')[0].value;
            document.getElementsByName('stats[3].set1GamesWon')[0].value    = p2_set1Val;
            document.getElementsByName('stats[3].set2GamesWon')[0].value    = p2_set2Val;

            const p2_set3 = document.getElementsByName('stats[1].set3GamesWon');
            if(p2_set3[0]){
                document.getElementsByName('stats[3].set3GamesWon')[0].value    = p2_set3[0].value;
            }
            const p2_set4 = document.getElementsByName('stats[1].set4GamesWon');
            if(p2_set4[0]){
                document.getElementsByName('stats[3].set4GamesWon')[0].value    = p2_set4[0].value;
            }
            const p2_set5 = document.getElementsByName('stats[1].set5GamesWon');
            if(p2_set5[0]){
                document.getElementsByName('stats[3].set5GamesWon')[0].value    = p2_set5[0].value;
            }

            const p2_acesVal =   document.getElementsByName('stats[1].aces')[0].value;
            const p2_dfVal   =   document.getElementsByName('stats[1].doubleFaults')[0].value;
            document.getElementsByName('stats[3].aces')[0].value             = p2_acesVal;
            document.getElementsByName('stats[3].doubleFaults')[0].value     = p2_dfVal;

        });
    }
});




function disableSubmitButton(form) {
    const submitButton = form.querySelector('.submit-btn');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.innerHTML = 'Processing...';
    }
    return true;
}

document.getElementById('cancelFormBtn').addEventListener('click', function() {
    window.history.back();
});