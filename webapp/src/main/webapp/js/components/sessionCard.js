document.addEventListener('DOMContentLoaded', function() {
    document.querySelectorAll('div[data-is-sessionid]').forEach(function(dataDiv) {
        const sessionId = dataDiv.dataset.isSessionid;
        const isPrivate = dataDiv.dataset.isPrivate === 'true';
        const isJoined = dataDiv.dataset.isJoined === 'true';
        const isPending = dataDiv.dataset.isPending === 'true';

        const card = document.getElementById('session-card-' + sessionId);
        if (!card) return;

        if (isJoined|| !isPrivate) {
            card.setAttribute('href', `<c:url value='/session/${sessionId}/events/'/>`);
            card.removeAttribute('uk-toggle');
        } else if (isPending) {
            card.removeAttribute('href');
            card.removeAttribute('uk-toggle');
        }
        // else: keep modal toggle for private sessions
    });
});