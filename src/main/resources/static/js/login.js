(() => {
    const form = document.getElementById('loginForm');
    const username = document.getElementById('username');
    const password = document.getElementById('password');
    const toggle = document.getElementById('togglePassword');
    const caps = document.getElementById('capsLockMessage');
    const error = document.getElementById('loginError');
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
        const lower = value.toLowerCase();
        const name = username.value.toLowerCase();
        const valid = [...value].length >= 12 && [...value].length <= 64
            && new TextEncoder().encode(value).length <= 72
            && /\p{Lu}/u.test(value) && /\p{Ll}/u.test(value) && /\p{Nd}/u.test(value)
            && /[^\p{L}\p{N}\s]/u.test(value) && !/\p{Cc}/u.test(value)
            && !(name.length >= 3 && lower.includes(name))
            && !['password', 'contraseña', 'contrasena', 'qwerty', '123456', 'abcdef'].some(word => lower.includes(word));
        let field;
        let message;
        if (!username.value.trim() || username.value.length > 50) {
            field = username;
            message = 'Ingresa un usuario válido.';
        } else if (!valid) {
            field = password;
            message = !value ? 'Ingresa tu contraseña.'
                : [...value].length < 12 ? 'La contraseña debe tener al menos 12 caracteres.'
                : [...value].length > 64 || new TextEncoder().encode(value).length > 72 ? 'La contraseña es demasiado larga.'
                : 'Revisa tu contraseña: usa mayúscula, minúscula, número y símbolo; evita claves comunes y tu usuario.';
        }
        if (field) {
            event.preventDefault();
            error.textContent = message;
            error.hidden = false;
            field.setAttribute('aria-invalid', 'true');
            field.setAttribute('aria-describedby', 'loginError');
            field.focus();
        }
    });
})();
