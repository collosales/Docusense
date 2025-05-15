document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('registerForm');
    const messageDiv = document.getElementById('message');

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        messageDiv.textContent = '';

        try {
            // Get form data
            const data = {
                firstName: form.firstName.value.trim(),
                surname: form.surname.value.trim(),
                email: form.email.value.trim(),
                dept: form.dept.value,
                phoneNumber: form.phoneNumber.value.trim() || null,
                officeLocation: form.officeLocation.value.trim() || null,
                companyRole: form.companyRole.value.trim() || null,
                password: form.password.value,
                confirmPassword: form.confirmPassword.value,
            };

            console.log('Attempting to send registration data:', data);

            // Client-side validation
            if (data.password !== data.confirmPassword) {
                messageDiv.textContent = "Passwords don't match!";
                messageDiv.style.color = 'red';
                return;
            }

            // Send the request
            const response = await fetch('/api/users/register', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(data),
            });

            console.log('Response status:', response.status);

            // Handle the response
            if (response.ok) {
                messageDiv.style.color = 'green';
                messageDiv.textContent = 'Registration successful! Please check your email to verify your account.';
                form.reset();
            } else {
                const errorText = await response.text();
                console.error('Error response:', errorText);
                messageDiv.style.color = 'red';
                messageDiv.textContent = `Error: ${errorText}`;
            }
        } catch (error) {
            console.error('Registration error:', error);
            messageDiv.style.color = 'red';
            messageDiv.textContent = 'Network error, please try again later.';
        }
    });

    console.log('Registration form script loaded');
});