window.addEventListener('DOMContentLoaded', event => {


    var navbarShrink = function () {
        const navbarCollapsible = document.body.querySelector('#mainNav');
        if (!navbarCollapsible) {
            return;
        }
        if (window.scrollY === 0) {
            navbarCollapsible.classList.remove('navbar-shrink')
        } else {
            navbarCollapsible.classList.add('navbar-shrink')
        }

    };


    navbarShrink();

    document.addEventListener('scroll', navbarShrink);

    const mainNav = document.body.querySelector('#mainNav');
    if (mainNav) {
        new bootstrap.ScrollSpy(document.body, {
            target: '#mainNav',
            rootMargin: '0px 0px -40%',
        });
    };

    const navbarToggler = document.body.querySelector('.navbar-toggler');
    const responsiveNavItems = [].slice.call(
        document.querySelectorAll('#navbarResponsive .nav-link')
    );
    responsiveNavItems.map(function (responsiveNavItem) {
        responsiveNavItem.addEventListener('click', () => {
            if (window.getComputedStyle(navbarToggler).display !== 'none') {
                navbarToggler.click();
            }
        });
    });

});

// Función para mostrar modal de login
function showLoginModal() {
    const modal = new bootstrap.Modal(document.getElementById('loginModal'));
    modal.show();
}

// Función para manejar el follow/unfollow de artistas
document.addEventListener('DOMContentLoaded', function () {
    console.log('DOM loaded, initializing follow buttons...');

    // Event listeners para botones de seguir
    document.querySelectorAll('.follow-btn').forEach(button => {
        console.log('Adding event listener to button:', button);
        button.addEventListener('click', async function () {
            const artistId = this.getAttribute('data-artist');
            console.log('Button clicked for artist:', artistId);
            const buttonElement = this;

            // Deshabilitar botón mientras procesa
            buttonElement.disabled = true;
            buttonElement.innerHTML = '<i class="fas fa-spinner fa-spin"></i> Procesando...';

            try {
                // Verificar estado actual
                console.log('Checking status for artist:', artistId);
                const statusResponse = await fetch(`/api/v1/follow/status?artistId=${artistId}`);
                const statusData = await statusResponse.json();
                console.log('Status response:', statusData);

                if (!statusData.loggedIn) {
                    console.log('User not logged in, showing modal');
                    showLoginModal();
                    return;
                }

                let response;
                if (statusData.following) {
                    console.log('Unfollowing artist:', artistId);
                    // Dejar de seguir
                    response = await fetch('/api/v1/unfollow/artist', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/x-www-form-urlencoded',
                        },
                        body: `artistId=${artistId}`
                    });
                } else {
                    console.log('Following artist:', artistId);
                    // Seguir
                    response = await fetch('/api/v1/follow/artist', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/x-www-form-urlencoded',
                        },
                        body: `artistId=${artistId}`
                    });
                }

                const data = await response.json();
                console.log('Follow/unfollow response:', data);

                if (data.success) {
                    // Actualizar apariencia del botón
                    if (data.following) {
                        buttonElement.innerHTML = '<i class="fas fa-check"></i> Siguiendo';
                        buttonElement.classList.remove('btn-outline-primary');
                        buttonElement.classList.add('btn-success');
                        console.log('Button updated to following state');
                    } else {
                        buttonElement.innerHTML = '<i class="fas fa-plus"></i> Seguir';
                        buttonElement.classList.remove('btn-success');
                        buttonElement.classList.add('btn-outline-primary');
                        console.log('Button updated to follow state');
                    }

                    // Mostrar mensaje de éxito
                    showToast(data.message, 'success');
                } else {
                    showToast(data.message, 'error');
                }

            } catch (error) {
                console.error('Error:', error);
                showToast('Error al procesar la solicitud', 'error');
            } finally {
                // Rehabilitar botón
                buttonElement.disabled = false;
            }
        });
    });

    // Inicializar estado de los botones al cargar la página
    initializeFollowButtons();
});

// Función para inicializar el estado de los botones de seguir
async function initializeFollowButtons() {
    console.log('Initializing follow buttons...');
    const buttons = document.querySelectorAll('.follow-btn');
    console.log('Found buttons:', buttons.length);

    for (const button of buttons) {
        const artistId = button.getAttribute('data-artist');
        console.log('Initializing button for artist:', artistId);

        try {
            const response = await fetch(`/api/v1/follow/status?artistId=${artistId}`);
            const data = await response.json();
            console.log('Initial status for artist', artistId, ':', data);

            if (data.loggedIn && data.following) {
                button.innerHTML = '<i class="fas fa-check"></i> Siguiendo';
                button.classList.remove('btn-outline-primary');
                button.classList.add('btn-success');
                console.log('Button initialized to following state');
            } else {
                console.log('Button remains in follow state');
            }
        } catch (error) {
            console.error('Error al verificar estado de seguimiento:', error);
        }
    }
}

// Función para mostrar toast de notificaciones
function showToast(message, type) {
    // Crear elemento de toast si no existe
    let toastContainer = document.querySelector('.toast-container');
    if (!toastContainer) {
        toastContainer = document.createElement('div');
        toastContainer.className = 'toast-container position-fixed top-0 end-0 p-3';
        toastContainer.style.zIndex = '9999';
        document.body.appendChild(toastContainer);
    }

    const toast = document.createElement('div');
    toast.className = `toast align-items-center text-white bg-${type === 'success' ? 'success' : 'danger'} border-0`;
    toast.setAttribute('role', 'alert');
    toast.innerHTML = `
        <div class="d-flex">
            <div class="toast-body">${message}</div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>
    `;

    toastContainer.appendChild(toast);

    // Mostrar toast
    const bsToast = new bootstrap.Toast(toast);
    bsToast.show();

    // Remover toast después de que se oculte
    toast.addEventListener('hidden.bs.toast', () => {
        toast.remove();
    });
}

// Función para mostrar modal de login
function showLoginModal() {
    const modal = new bootstrap.Modal(document.getElementById('loginModal'));
    modal.show();
}


