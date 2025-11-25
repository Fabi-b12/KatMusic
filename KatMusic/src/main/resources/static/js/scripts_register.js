document.addEventListener('DOMContentLoaded', function() {
    const form = document.getElementById('registerForm');
    const email = document.getElementById('email');
    const password = document.getElementById('password');
    const confirmPassword = document.getElementById('confirmPassword');
    const feedback = document.getElementById('registerFeedback');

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

    // Validación para Confirmar Contraseña
    confirmPassword.addEventListener('input', function() {
        if (this.value === password.value && this.value !== '') {
            this.classList.remove('is-invalid');
            this.classList.add('is-valid');
        } else {
            this.classList.remove('is-valid');
            this.classList.add('is-invalid');
        }
    });

    // Submit del Formulario
    form.addEventListener('submit', function(e) {
        e.preventDefault();
        if (form.checkValidity() && confirmPassword.classList.contains('is-valid')) {
            feedback.innerHTML = '<div class="alert alert-success">¡Registro exitoso! Redirigiendo...</div>';
            feedback.classList.remove('d-none');
            // Simula redirección: setTimeout(() => window.location.href = 'index.html', 2000);
        } else {
            feedback.innerHTML = '<div class="alert alert-danger">Por favor, corrige los errores.</div>';
            feedback.classList.remove('d-none');
        }
    });
});
