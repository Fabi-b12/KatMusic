// Stripe configuration
const stripe = Stripe('pk_test_51EXAMPLE'); // Replace with your publishable key
const elements = stripe.elements();

// Create card element
const card = elements.create('card', {
    style: {
        base: {
            fontSize: '16px',
            color: '#32325d',
            fontFamily: '"Montserrat", sans-serif',
            '::placeholder': {
                color: '#aab7c4',
            },
        },
    },
});

card.mount('#card-element');

// Handle card changes
card.on('change', function(event) {
    const displayError = document.getElementById('card-errors');
    const submitButton = document.getElementById('submit-button');

    if (event.error) {
        displayError.textContent = event.error.message;
        submitButton.disabled = true;
    } else {
        displayError.textContent = '';
        submitButton.disabled = false;
    }
});

// Handle form submission
const form = document.getElementById('payment-form');
form.addEventListener('submit', async function(event) {
    event.preventDefault();

    const submitButton = document.getElementById('submit-button');
    const buttonText = document.getElementById('button-text');
    const spinner = submitButton.querySelector('.spinner-border');
    const planType = form.getAttribute('data-plan-type');
    const amount = form.getAttribute('data-amount');

    // Show loading state
    submitButton.disabled = true;
    buttonText.textContent = 'Procesando...';
    spinner.classList.remove('d-none');

    try {
        // Create PaymentIntent on the server
        const response = await fetch('/payment/stripe/create-intent', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: new URLSearchParams({
                planType: planType,
                paymentMethod: 'stripe'
            })
        });

        const data = await response.json();

        if (!response.ok) {
            throw new Error(data.message || 'Error al crear intención de pago');
        }

        // Confirm the PaymentIntent with the card
        const result = await stripe.confirmCardPayment(data.clientSecret, {
            payment_method: {
                card: card,
                billing_details: {
                    name: document.getElementById('cardholder-name').value,
                    email: document.getElementById('email').value,
                },
            }
        });

        if (result.error) {
            throw new Error(result.error.message);
        } else {
            // Payment succeeded
            const confirmResponse = await fetch('/payment/stripe/confirm', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: new URLSearchParams({
                    paymentIntentId: result.paymentIntent.id,
                    planType: planType
                })
            });

            const confirmData = await confirmResponse.json();

            if (confirmData.status === 'success') {
                // Redirect to success page
                window.location.href = '/perfil?success=payment';
            } else {
                throw new Error('Error al confirmar el pago');
            }
        }
    } catch (error) {
        // Show error
        const displayError = document.getElementById('card-errors');
        displayError.textContent = error.message;

        // Reset button
        submitButton.disabled = false;
        buttonText.textContent = 'Pagar $' + amount;
        spinner.classList.add('d-none');
    }
});
