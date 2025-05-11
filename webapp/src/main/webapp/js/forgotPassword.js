function disableSubmitButton(form) {
    const submitButton = form.querySelector('button[type="submit"]');
    if (submitButton) {
        submitButton.disabled = true;
        submitButton.classList.add('uk-disabled');
    }
    return true;
}

document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("resetForm");
    const emailInput = form.querySelector('input[name="email"]');

    form.addEventListener("submit", function (e) {
        e.preventDefault(); // Prevent default form submission

        // Basic email validation
        if (!emailInput.value.trim()) {
            UIkit.notification({
                message: 'Please enter your email address',
                status: 'danger',
                pos: 'top-center',
                timeout: 3000
            });
            return;
        }

        disableSubmitButton(form);

        // Get modal reference and ensure it exists
        const modal = UIkit.modal("#emailSentModal");

        if (modal) {
            // Show modal
            modal.show();

            // Submit form after delay to allow modal to be seen
            setTimeout(() => {
                form.submit();
            }, 3000); // Increased to 3 seconds for better visibility
        } else {
            form.submit(); // Submit anyway
        }
    });
});