// Confirmacion antes de la eliminacion logica.
// Va en archivo externo porque la CSP (default-src 'self') bloquea
// manejadores de eventos inline como onsubmit="...".
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('form[data-confirmar]').forEach(function (form) {
        form.addEventListener('submit', function (evento) {
            if (!window.confirm(form.getAttribute('data-confirmar'))) {
                evento.preventDefault();
            }
        });
    });
});
