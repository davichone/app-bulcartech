(() => {
    const form = document.getElementById('loginForm');
    const username = document.getElementById('username');
    const password = document.getElementById('password');
    const toggle = document.getElementById('togglePassword');
    const caps = document.getElementById('capsLockMessage');
    const error = document.getElementById('loginError');
    const submitButton = form.querySelector('[type="submit"]');
    form.noValidate = true;
    toggle.addEventListener('click', () => {
        const show = password.type === 'password';
        password.type = show ? 'text' : 'password';
        toggle.textContent = show ? 'Ocultar' : 'Mostrar';
        toggle.setAttribute('aria-label', show ? 'Ocultar contraseña' : 'Mostrar contraseña');
        toggle.setAttribute('aria-pressed', String(show));
    });
    password.addEventListener('keyup', event => caps.classList.toggle('d-none', !event.getModifierState('CapsLock')));
    password.addEventListener('blur', () => caps.classList.add('d-none'));
    window.addEventListener('pageshow', () => {
        submitButton.disabled = false;
        submitButton.textContent = 'Ingresar';
    });
    const clearError = () => {
        error.hidden = true;
        error.textContent = '';
        [username, password].forEach(input => {
            input.removeAttribute('aria-invalid');
            input.removeAttribute('aria-describedby');
        });
    };
    username.addEventListener('input', clearError);
    password.addEventListener('input', clearError);
    form.addEventListener('submit', event => {
        clearError();
        const value = password.value;
        const length = [...value].length;
        const bytes = new TextEncoder().encode(value).length;
        let field;
        let message;
        if (!username.value.trim() || username.value.length > 50) {
            field = username;
            message = 'Ingresa un usuario válido.';
        } else if (!value) {
            field = password;
            message = 'Ingresa tu contraseña.';
        } else if (length > 64 || bytes > 72) {
            field = password;
            message = 'La contraseña es demasiado larga.';
        }
        if (field) {
            event.preventDefault();
            error.textContent = message;
            error.hidden = false;
            field.setAttribute('aria-invalid', 'true');
            field.setAttribute('aria-describedby', 'loginError');
            field.focus();
        } else {
            submitButton.disabled = true;
            submitButton.textContent = 'Verificando…';
        }
    });
})();
