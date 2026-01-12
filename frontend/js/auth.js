document.addEventListener('DOMContentLoaded', () => {
    // This function should be defined or included before this script, e.g. in a global script or api.js
    const showToast = (message, type = 'error') => {
        if (window.Toastify) {
            Toastify({
                text: message,
                duration: 3000,
                style: { background: type === 'error' ? '#dc3545' : '#5887FF' },
                gravity: 'bottom',
                position: 'right'
            }).showToast();
        } else {
            alert(message);
        }
    };

    const flipper = document.querySelector('.form-flipper');
    const showRegisterBtn = document.getElementById('showRegister');
    const showLoginBtn = document.getElementById('showLogin');

    // Toggle Forms with Flip Animation
    showRegisterBtn.addEventListener('click', (e) => {
        e.preventDefault();
        flipper.classList.add('is-flipped');
    });

    showLoginBtn.addEventListener('click', (e) => {
        e.preventDefault();
        flipper.classList.remove('is-flipped');
    });

    // Handle Login
    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const account = loginForm.account.value;
        const password = loginForm.password.value;
        const submitBtn = loginForm.querySelector('button');
        submitBtn.disabled = true;
        submitBtn.textContent = 'Logging in...';

        try {
            const data = await API.login(account, password);
            localStorage.setItem('token', data.accessToken);
            localStorage.setItem('user', JSON.stringify({ 
                id: data.userId, 
                username: data.account,
                account: data.account  // 保存账号信息，用于 SuperAdmin 识别
            }));
            
            // SuperAdmin 直接跳转到聊天页面，跳过 profile 检查
            if (data.account === 'SuperAdmin') {
                window.location.href = 'chat.html';
                return;
            }
            
            // Check if profile is set up
            try {
                const profile = await API.authenticatedFetch('/profile/me', { suppressErrorToast: true });
                if (!profile || !profile.nickname) {
                    window.location.href = 'profile-setup.html';
                } else {
                    window.location.href = 'chat.html';
                }
            } catch (profileError) {
                console.warn('Profile check failed, redirecting to setup:', profileError);
                window.location.href = 'profile-setup.html';
            }
        } catch (error) {
            showToast('Login failed: ' + error.message, 'error');
            submitBtn.disabled = false;
            submitBtn.textContent = 'Login';
        }
    });

    // Handle Register
    registerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const account = registerForm.querySelector('[name="account"]').value;
        const password = registerForm.querySelector('[name="password"]').value;
        const submitBtn = registerForm.querySelector('button');
        submitBtn.disabled = true;
        submitBtn.textContent = 'Registering...';

        try {
            // 1. Register
            await API.register(account, password);
            showToast('Registration successful! Logging in...', 'success');

            // 2. Auto Login
            const data = await API.login(account, password);
            localStorage.setItem('token', data.accessToken);
            localStorage.setItem('user', JSON.stringify({ 
                id: data.userId, 
                username: data.account,
                account: data.account  // 保存账号信息，用于 SuperAdmin 识别
            }));

            // 3. Redirect to Profile Setup
            // We know this is a new user, so they definitely need to set up a profile.
            // No need to check /profile/me here.
            window.location.href = 'profile-setup.html';

        } catch (error) {
            showToast('Registration failed: ' + error.message, 'error');
            submitBtn.disabled = false;
            submitBtn.textContent = 'Register';
        }
    });
});