document.addEventListener("DOMContentLoaded", function() {
    const countdown = document.getElementById('countdown');
    if (countdown) {
        let seconds = 10;
        const redirectUrl = countdown.getAttribute('data-redirect');
        const interval = setInterval(function() {
            seconds--;
            countdown.textContent = seconds;
            if (seconds <= 0) {
                clearInterval(interval);
                window.location.href = redirectUrl;
            }
        }, 1000);
    }
});