function disableSubmitButton(form) {
    const submitButton = form.querySelector('button[type="submit"]');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.classList.add('uk-disabled');
    }
    return true;
}

document.addEventListener('DOMContentLoaded', function() {
    const dateInput = document.querySelector('input[name="scheduledAt"]');

    const maxPlayersInput = document.querySelector('input[name="max_participants"]');
    document.querySelector('form').addEventListener('submit', function() {
        if (!maxPlayersInput.value || maxPlayersInput.value.trim() === '') {
            maxPlayersInput.value = '0';
        }
    })
    dateInput.addEventListener('change', () => {
        const date = new Date(dateInput.value);

        if (!isNaN(date.getTime())) {
            let minutes = date.getMinutes();
            let remainder = minutes % 10;

            if (remainder !== 0) {
                if (remainder < 5) {
                    minutes -= remainder;
                } else {
                    minutes += (10 - remainder);
                }

                date.setMinutes(minutes);
                date.setSeconds(0);
                date.setMilliseconds(0);

                const offsetMinutes = date.getTimezoneOffset();
                date.setMinutes(date.getMinutes() - offsetMinutes);
                const iso = date.toISOString().slice(0, 16);
                dateInput.value = iso;
            }
        }
    });
});