document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('loginForm');
    const email = document.getElementById('loginEmail');
    const password = document.getElementById('loginPassword');
    const rememberMe = document.getElementById('rememberMe');
    const feedback = document.getElementById('loginFeedback');

    // Cargar Email si "Recordarme" estaba marcado (de localStorage)
    if (localStorage.getItem('rememberEmail')) {
        email.value = localStorage.getItem('rememberEmail');
        rememberMe.checked = true;
    }

    // Validación en Tiempo Real para Email
    email.addEventListener('input', function() {
        const emailPattern = /^[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$/;
        if (this.validity.valid && emailPattern.test(this.value)) {
            this.classList.remove('is-invalid');
            this.classList.add('is-valid');
        } else {
            this.classList.remove('is-valid');
            this.classList.add('is-invalid');
        }
    });

    // Validación para Contraseña (mínimo 6 chars)
    password.addEventListener('input', function() {
        if (this.value.length >= 6) {
            this.classList.remove('is-invalid');
            this.classList.add('is-valid');
        } else {
            this.classList.remove('is-valid');
            this.classList.add('is-invalid');
        }
    });

    // Submit del Formulario
    form.addEventListener('submit', function(e) {
        if (form.checkValidity() && email.classList.contains('is-valid') && password.classList.contains('is-valid')) {
            // Guardar email si "Recordarme" está checked
            if (rememberMe.checked) {
                localStorage.setItem('rememberEmail', email.value);
            } else {
                localStorage.removeItem('rememberEmail');
            }
            // Allow form to submit naturally to /perform_login
        } else {
            e.preventDefault();
            feedback.innerHTML = '<div class="alert alert-danger">Por favor, corrige los errores en el formulario.</div>';
            feedback.classList.remove('d-none');
        }
    });
});
