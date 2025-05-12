// document.addEventListener('DOMContentLoaded', function() {
//     const ctx = window.APP_CTX || '';
//
//     document.querySelectorAll('div[data-is-sessionid]').forEach(function(dataDiv) {
//         const sessionId = dataDiv.dataset.isSessionid;
//         const isPrivate = dataDiv.dataset.isPrivate === 'true';
//         const isJoined  = dataDiv.dataset.isJoined  === 'true';
//         const isPending = dataDiv.dataset.isPending === 'true';
//
//         const card = document.getElementById('session-card-' + sessionId);
//         if (!card) return;
//
//         if (isJoined || !isPrivate) {
//             // construyo la URL completa, incluida la parte del contexto
//             card.href = `${ctx}/session/${sessionId}/events/`;
//             card.removeAttribute('uk-toggle');
//         } else if (isPending) {
//             card.removeAttribute('href');
//             card.removeAttribute('uk-toggle');
//         }
//         // si es private y no joined ni pending, dejo el modal toggle
//     });
// });
