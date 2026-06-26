// Pide confirmacion antes de enviar cualquier formulario marcado con el
// atributo data-confirm (ej. la eliminacion de un equipo). Mantiene la
// logica fuera del HTML.
document.addEventListener('DOMContentLoaded', function () {
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!window.confirm(form.getAttribute('data-confirm'))) {
                event.preventDefault();
            }
        });
    });

    // Boton "Editar" en la tabla de partidos: oculta el marcador y muestra el
    // formulario para modificar el pronostico ya cargado.
    document.querySelectorAll('.btn-editar').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var form = document.getElementById(btn.getAttribute('data-form'));
            var view = document.getElementById(btn.getAttribute('data-view'));
            if (view) {
                view.classList.add('d-none');
            }
            if (form) {
                form.classList.remove('d-none');
            }
        });
    });
});
