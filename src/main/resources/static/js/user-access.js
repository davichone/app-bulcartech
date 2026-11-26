(() => {
    'use strict';
    const passwordChecks = password => ({
        length: [...password].length >= 12 && [...password].length <= 64,
        upper: /\p{Uppercase}/u.test(password),
        lower: /\p{Lowercase}/u.test(password),
        number: /\p{Decimal_Number}/u.test(password),
        symbol: /[^\p{L}\p{Nd}\s]/u.test(password)
    });
    function passwordError(password, username = '') {
        if (!password) return 'Ingresa una contraseña.';
        if ([...password].length < 12 || [...password].length > 64) return 'Usa entre 12 y 64 caracteres.';
        if (new TextEncoder().encode(password).length > 72) return 'Usa una contraseña más corta; algunos caracteres ocupan más espacio.';
        if (/[\u0000-\u001f\u007f-\u009f]/u.test(password)) return 'La contraseña contiene caracteres no permitidos.';
        const checks = passwordChecks(password);
        if (!checks.upper) return 'Incluye al menos una letra mayúscula.';
        if (!checks.lower) return 'Incluye al menos una letra minúscula.';
        if (!checks.number) return 'Incluye al menos un número.';
        if (!checks.symbol) return 'Incluye al menos un símbolo, como ! o #.';
        const lower = password.toLowerCase();
        if (username.length >= 3 && lower.includes(username.toLowerCase())) return 'La contraseña no debe contener el nombre de cuenta.';
        if (['password', 'contraseña', 'contrasena', 'qwerty', '123456', 'abcdef'].some(value => lower.includes(value)))
            return 'Evita contraseñas comunes o secuencias fáciles de adivinar.';
        return '';
    }
    function accountErrors(values, existing = new Set()) {
        const errors = {};
        if (!values.username) errors.username = 'Ingresa un nombre de cuenta.';
        else if (!/^[a-zA-Z0-9._-]{3,50}$/.test(values.username)) errors.username = 'Usa de 3 a 50 letras, números, puntos o guiones, sin espacios.';
        else if (existing.has(values.username.toLowerCase())) errors.username = 'Ya existe una cuenta con este nombre.';
        if (!/^[1-9]\d*$/.test(values.roleId || '')) errors.roleId = 'Selecciona un rol de la empresa.';
        const issue = passwordError(values.password, values.username);
        if (issue) errors.password = issue;
        if (!values.confirmation) errors.confirmation = 'Confirma la contraseña.';
        else if (values.confirmation !== values.password) errors.confirmation = 'Las contraseñas no coinciden.';
        return errors;
    }
    const dependencies = {
        SALES_WRITE: 'SALES_VIEW', SALES_SUPERVISE: 'SALES_VIEW', CLIENTS_MANAGE: 'CLIENTS_VIEW',
        SUPPLIERS_MANAGE: 'SUPPLIERS_VIEW', PURCHASES_MANAGE: 'PURCHASES_VIEW',
        PRODUCTION_RECORD: 'PRODUCTION_VIEW', EXTRACTION_RECORD: 'EXTRACTION_VIEW', FINANCE_MANAGE: 'FINANCE_VIEW'
    };
    if (typeof module !== 'undefined' && module.exports) module.exports = {passwordChecks, passwordError, accountErrors, dependencies};
    if (typeof document === 'undefined') return;

    window.addEventListener('wheel', event => {
        if (event.ctrlKey && event.deltaY !== 0) event.preventDefault();
    }, { capture: true, passive: false });
    window.addEventListener('keydown', event => {
        if (!(event.ctrlKey || event.metaKey) || event.altKey) return;
        if (['+', '=', '-'].includes(event.key) || ['NumpadAdd', 'NumpadSubtract'].includes(event.code)) {
            event.preventDefault();
        }
    }, { capture: true });

    const page = document.querySelector('.users-access-page');
    if (!page) return;
    const rows = [...page.querySelectorAll('[data-account-row]')];
    const existing = new Set(rows.map(row => row.dataset.accountName.toLowerCase()));
    const touched = new WeakSet();
    function showError(form, name, error) {
        const input = form.elements.namedItem(name);
        const feedback = form.querySelector(`[data-error-for="${name}"]`);
        if (input?.setCustomValidity) { input.setCustomValidity(error); input.setAttribute('aria-invalid', String(Boolean(error))); }
        if (feedback) { feedback.textContent = error; feedback.hidden = !error; }
    }
    function validate(form, all = false) {
        const data = new FormData(form);
        let errors;
        if (form.dataset.userAccessForm === 'create') {
            errors = accountErrors({username: data.get('username') || '', roleId: data.get('roleId') || '',
                password: data.get('password') || '', confirmation: data.get('confirmation') || ''}, existing);
            if (!/^[0-9]{8}$/.test(data.get('dni') || '')) errors.dni = 'Ingrese un DNI de 8 dígitos.';
            if (!/^[\p{L}\p{M} .'’\-]{1,150}$/u.test((data.get('staffName') || '').trim())) {
                errors.staffName = 'Ingrese el nombre completo del empleado.';
            }
            const role = form.elements.namedItem('roleId');
            if (role.value && ![...role.options].some(option => option.value === role.value && !option.disabled)) errors.roleId = 'Selecciona un rol válido.';
        } else {
            errors = {};
            const password = data.get('password') || '';
            const issue = passwordError(password, form.dataset.username);
            if (issue) errors.password = issue;
            if (!data.get('confirmation')) errors.confirmation = 'Confirma la contraseña.';
            else if (data.get('confirmation') !== password) errors.confirmation = 'Las contraseñas no coinciden.';
        }
        const names = form.dataset.userAccessForm === 'create'
            ? ['dni', 'staffName', 'username', 'roleId', 'password', 'confirmation'] : ['password', 'confirmation'];
        for (const name of names) {
            const input = form.elements.namedItem(name);
            if (all || touched.has(input) || form.dataset.attempted === 'true') showError(form, name, errors[name] || '');
        }
        const summary = form.querySelector('[data-form-error]');
        if (summary && (all || form.dataset.attempted === 'true')) summary.hidden = Object.keys(errors).length === 0;
        return errors;
    }
    function updateGuide(form) {
        const password = form.elements.namedItem('password')?.value || '';
        const list = page.querySelector(`[data-password-rules="${form.elements.namedItem('password')?.id}"]`);
        if (!list) return;
        const checks = passwordChecks(password);
        for (const item of list.querySelectorAll('[data-rule]')) {
            const met = checks[item.dataset.rule];
            item.classList.toggle('is-met', met);
            item.querySelector('i').className = met ? 'bi bi-check-circle-fill' : 'bi bi-circle';
        }
        const count = Object.values(checks).filter(Boolean).length;
        form.querySelector('[data-password-progress]').style.width = `${count * 20}%`;
        const status = form.querySelector('[data-password-status]');
        const issue = passwordError(password, form.elements.namedItem('username')?.value);
        status.textContent = !password ? 'Evita claves comunes y el nombre de cuenta.' : !issue ? 'La contraseña cumple los requisitos.' : `${count} de 5 requisitos cumplidos.`;
    }
    function permissionIssue(form) {
        const boxes = [...form.querySelectorAll('input[name="permissions"]')];
        const allowed = new Set(boxes.filter(input => input.checked).map(input => input.value));
        for (const [action, view] of Object.entries(dependencies)) if (allowed.has(action) && !allowed.has(view)) {
            const field = boxes.find(input => input.value === view);
            return {message: `Activa también «${field.closest('label').textContent.trim()}» para permitir la acción seleccionada.`, field};
        }
        return null;
    }

    const staffLookup = page.querySelector('[data-staff-lookup]');
    if (staffLookup) {
        const form = staffLookup.form;
        const dni = form.elements.namedItem('dni');
        const name = form.elements.namedItem('staffName');
        const message = form.querySelector('#staff-lookup-message');
        const hint = message.textContent;
        let request;
        staffLookup.hidden = false;
        dni.addEventListener('input', () => {
            request?.abort();
            request = undefined;
            staffLookup.disabled = false;
            name.value = '';
            message.textContent = hint;
        });
        staffLookup.addEventListener('click', async () => {
            const currentDni = dni.value;
            if (!/^[0-9]{8}$/.test(currentDni)) {
                touched.add(dni);
                validate(form);
                dni.focus();
                return;
            }
            const lookup = new AbortController();
            request = lookup;
            staffLookup.disabled = true;
            message.textContent = 'Consultando DNI…';
            const body = new URLSearchParams({dni: currentDni});
            const csrf = form.elements.namedItem('_csrf');
            if (csrf) body.set(csrf.name, csrf.value);
            try {
                const response = await fetch(staffLookup.dataset.staffLookup, {
                    method: 'POST', body, signal: lookup.signal, headers: {Accept: 'application/json'}
                });
                const data = await response.json();
                if (request !== lookup || dni.value !== currentDni) return;
                if (!response.ok) throw new Error(data.mensaje || 'No se pudo consultar el DNI.');
                name.value = data.nombre;
                const status = data.existeEmpleado ? 'Se vinculará la ficha de este empleado.'
                    : data.existePersona ? 'Se usará el nombre registrado para crear la ficha.'
                    : 'Nombre completado. Revíselo antes de crear la cuenta.';
                message.textContent = status;
                name.dispatchEvent(new Event('input', {bubbles: true}));
            } catch (error) {
                if (!lookup.signal.aborted && request === lookup) message.textContent = error.message;
            } finally {
                if (request === lookup) {
                    request = undefined;
                    staffLookup.disabled = false;
                }
            }
        });
    }

    for (const form of page.querySelectorAll('[data-user-access-form]')) {
        form.noValidate = true;
        if (form.dataset.userAccessForm !== 'permissions') {
            for (const input of form.querySelectorAll('input:not([type="hidden"]),select')) {
                if (input.getAttribute('aria-invalid') === 'true') touched.add(input);
                input.addEventListener('blur', () => {
                    touched.add(input);
                    if (input.name === 'username' && /^[a-zA-Z0-9._-]{3,50}$/.test(input.value)) input.value = input.value.toLowerCase();
                    validate(form); updateGuide(form);
                });
                input.addEventListener('input', () => { validate(form); updateGuide(form); });
                input.addEventListener('change', () => { touched.add(input); validate(form); updateGuide(form); });
            }
            updateGuide(form);
        } else form.addEventListener('change', event => {
            const dependency = event.target.checked && dependencies[event.target.value];
            if (dependency) {
                const view = [...form.querySelectorAll('input[name="permissions"]')].find(input => input.value === dependency);
                if (view) view.checked = true;
            }
            const issue = permissionIssue(form);
            const summary = form.querySelector('[data-form-error]');
            summary.hidden = !issue; summary.textContent = issue?.message || '';
        });
        form.addEventListener('submit', event => {
            if (form.dataset.submitting === 'true') { event.preventDefault(); return; }
            form.dataset.attempted = 'true';
            let firstInvalid;
            if (form.dataset.userAccessForm === 'permissions') {
                const issue = permissionIssue(form);
                if (issue) {
                    const summary = form.querySelector('[data-form-error]');
                    summary.textContent = issue.message; summary.hidden = false; firstInvalid = issue.field;
                }
            } else {
                const errors = validate(form, true);
                firstInvalid = form.elements.namedItem(Object.keys(errors)[0]);
            }
            if (firstInvalid) { event.preventDefault(); firstInvalid.focus(); return; }
            form.dataset.submitting = 'true';
            form.setAttribute('aria-busy', 'true');
            const button = form.querySelector('button[type="submit"], button:not([type])');
            if (button) {
                button.dataset.originalContent = button.innerHTML;
                button.dataset.wasSubmitting = 'true';
                button.disabled = true;
                button.textContent = 'Guardando…';
            }
        });
    }
    for (const button of page.querySelectorAll('[data-password-toggle]')) button.addEventListener('click', () => {
        const input = document.getElementById(button.dataset.passwordToggle);
        const visible = input.type === 'password';
        input.type = visible ? 'text' : 'password';
        button.setAttribute('aria-pressed', String(visible));
        button.setAttribute('aria-label', visible ? 'Ocultar contraseña' : 'Mostrar contraseña');
        button.querySelector('span').textContent = visible ? 'Ocultar' : 'Mostrar';
        button.querySelector('i').className = visible ? 'bi bi-eye-slash' : 'bi bi-eye';
    });
    const search = page.querySelector('#account-search');
    const state = page.querySelector('#account-state');
    const normalize = value => value.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();
    function filterAccounts() {
        const query = normalize(search.value.trim());
        let count = 0;
        for (const row of rows) {
            const matchesText = normalize(`${row.dataset.accountName} ${row.dataset.roleLabel}`).includes(query);
            const matchesState = state.value === 'all' || row.dataset.active === String(state.value === 'active');
            row.hidden = !(matchesText && matchesState);
            if (!row.hidden) count++;
        }
        page.querySelector('[data-account-count]').textContent = `${count} ${count === 1 ? 'cuenta' : 'cuentas'}`;
        page.querySelector('[data-filter-empty]').hidden = count !== 0 || rows.length === 0;
    }
    search.addEventListener('input', filterAccounts);
    state.addEventListener('change', filterAccounts);
    window.addEventListener('pageshow', event => {
        for (const form of page.querySelectorAll('[data-user-access-form]')) {
            delete form.dataset.submitting; form.removeAttribute('aria-busy');
            for (const button of form.querySelectorAll('[data-was-submitting]')) {
                button.disabled = false; button.innerHTML = button.dataset.originalContent;
                delete button.dataset.wasSubmitting;
            }
            if (event.persisted) for (const input of form.querySelectorAll('input[name="password"],input[name="confirmation"]')) input.value = '';
        }
    });
})();
