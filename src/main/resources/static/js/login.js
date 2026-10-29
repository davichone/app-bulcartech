(() => {
    const form = document.getElementById('loginForm');
    const username = document.getElementById('username');
    const password = document.getElementById('password');
    const toggle = document.getElementById('togglePassword');
    const caps = document.getElementById('capsLockMessage');
    toggle.addEventListener('click', () => {
        const show = password.type === 'password';
        password.type = show ? 'text' : 'password';
        toggle.textContent = show ? 'Ocultar' : 'Mostrar';
        toggle.setAttribute('aria-label', show ? 'Ocultar contraseña' : 'Mostrar contraseña');
        toggle.setAttribute('aria-pressed', String(show));
    });
    password.addEventListener('keyup', event => caps.classList.toggle('d-none', !event.getModifierState('CapsLock')));
    password.addEventListener('blur', () => caps.classList.add('d-none'));
    username.addEventListener('input', () => username.setCustomValidity(''));
    password.addEventListener('input', () => password.setCustomValidity(''));
    form.addEventListener('submit', event => {
        username.setCustomValidity(username.value.trim() ? '' : 'Ingrese su usuario.');
        password.setCustomValidity(new TextEncoder().encode(password.value).length <= 72 ? '' : 'La contraseña es demasiado larga.');
        if (!form.reportValidity()) event.preventDefault();
    });
})();
