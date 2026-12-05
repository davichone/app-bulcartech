(() => {
    'use strict';
    const maxPasswordLength = 12;
    const staffDniPattern = /^[0-9]{8}$/;
    const accountNamePattern = /^[a-zA-Z0-9._-]{3,24}$/;
    const lengthError = 'Usa como máximo 12 caracteres.';
    function passwordError(password, username = '') {
        if (!password) return 'Ingresa una contraseña.';
        if (password.length > maxPasswordLength) return lengthError;
        if (/[\u0000-\u001f\u007f-\u009f]/u.test(password)) return 'La contraseña contiene caracteres no permitidos.';
        if (!/\p{Uppercase}/u.test(password)) return 'Incluye al menos una letra mayúscula.';
        if (!/\p{Lowercase}/u.test(password)) return 'Incluye al menos una letra minúscula.';
        if (!/\p{Decimal_Number}/u.test(password)) return 'Incluye al menos un número.';
        if (!/[^\p{L}\p{Nd}\s]/u.test(password)) return 'Incluye al menos un símbolo, como ! o #.';
        const lower = password.toLowerCase();
        if (username.length >= 3 && lower.includes(username.toLowerCase())) return 'La contraseña no debe contener tu usuario.';
        if (['password', 'contraseña', 'contrasena', 'qwerty', '123456', 'abcdef'].some(value => lower.includes(value)))
            return 'Evita contraseñas comunes o secuencias fáciles de adivinar.';
        return '';
    }
    function confirmationError(password, confirmation) {
        if (!confirmation) return 'Confirma la contraseña.';
        if (confirmation.length > maxPasswordLength) return lengthError;
        return confirmation === password ? '' : 'Las contraseñas no coinciden.';
    }
    function accountErrors(values, existing = new Set()) {
        const errors = {};
        if (!['MASCULINO', 'FEMENINO'].includes(values.sexo)) errors.sexo = 'Selecciona Masculino o Femenino.';
        if (!values.email) errors.email = 'Ingresa el correo electrónico.';
        else if (values.email.length > 150 || !/^[^\s@]+@gmail\.com$/iu.test(values.email)) errors.email = 'Ingresa un correo que termine en @gmail.com.';
        if (!values.username) errors.username = 'Ingresa un usuario.';
        else if (!accountNamePattern.test(values.username)) errors.username = 'Usa de 3 a 24 letras, números, puntos, guiones o guiones bajos, sin espacios.';
        else if (existing.has(values.username.toLowerCase())) errors.username = 'Este usuario ya está en uso.';
        if (!/^[1-9]\d*$/.test(values.roleId || '')) errors.roleId = 'Selecciona un rol de la empresa.';
        const issue = passwordError(values.password, values.username);
        if (issue) errors.password = issue;
        const mismatch = confirmationError(values.password, values.confirmation);
        if (mismatch) errors.confirmation = mismatch;
        return errors;
    }
    function editErrors(values, currentUsername, existing = new Set()) {
        const errors = {};
        if (!staffDniPattern.test(values.dni)) errors.dni = 'Ingrese un DNI de 8 dígitos.';
        if (!/^[\p{L}\p{M} .'’\-]{1,150}$/u.test(values.staffName.trim())) errors.staffName = 'Ingrese el nombre completo del empleado.';
        if (!['MASCULINO', 'FEMENINO'].includes(values.sexo)) errors.sexo = 'Selecciona Masculino o Femenino.';
        if (!values.email) errors.email = 'Ingresa el correo electrónico.';
        else if (values.email.length > 150 || !/^[^\s@]+@gmail\.com$/iu.test(values.email)) errors.email = 'Ingresa un correo que termine en @gmail.com.';
        if (!values.username) errors.username = 'Ingresa un usuario.';
        else if (!accountNamePattern.test(values.username)) errors.username = 'Usa de 3 a 24 letras, números, puntos, guiones o guiones bajos, sin espacios.';
        else if (values.username.toLowerCase() !== currentUsername.toLowerCase() && existing.has(values.username.toLowerCase())) errors.username = 'Este usuario ya está en uso.';
        if (!/^[1-9]\d*$/.test(values.roleId || '')) errors.roleId = 'Selecciona un rol de la empresa.';
        return errors;
    }
    if (typeof module !== 'undefined' && module.exports) module.exports = {passwordError, accountErrors};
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
                password: data.get('password') || '', confirmation: data.get('confirmation') || '',
                sexo: data.get('sexo') || '', email: (data.get('email') || '').trim()}, existing);
            if (!staffDniPattern.test(data.get('dni') || '')) errors.dni = 'Ingrese un DNI de 8 dígitos.';
            if (!/^[\p{L}\p{M} .'’\-]{1,150}$/u.test((data.get('staffName') || '').trim())) {
                errors.staffName = 'Ingrese el nombre completo del empleado.';
            }
            const role = form.elements.namedItem('roleId');
            if (role.value && ![...role.options].some(option => option.value === role.value && !option.disabled)) errors.roleId = 'Selecciona un rol válido.';
        } else if (form.dataset.userAccessForm === 'edit') {
            const role = form.elements.namedItem('roleId');
            errors = editErrors({dni: data.get('dni') || '', staffName: (data.get('staffName') || '').trim(),
                sexo: data.get('sexo') || '', email: (data.get('email') || '').trim(),
                username: data.get('username') || '', roleId: data.get('roleId') || ''}, form.dataset.username || '', existing);
            if (role.value && ![...role.options].some(option => option.value === role.value && !option.disabled)) errors.roleId = 'Selecciona un rol válido.';
        } else {
            errors = {};
            const password = data.get('password') || '';
            const issue = passwordError(password, form.dataset.username);
            if (issue) errors.password = issue;
            const mismatch = confirmationError(password, data.get('confirmation') || '');
            if (mismatch) errors.confirmation = mismatch;
        }
        const names = form.dataset.userAccessForm === 'create'
            ? ['dni', 'staffName', 'sexo', 'email', 'username', 'roleId', 'password', 'confirmation']
            : form.dataset.userAccessForm === 'edit'
                ? ['dni', 'staffName', 'sexo', 'email', 'username', 'roleId'] : ['password', 'confirmation'];
        for (const name of names) {
            const input = form.elements.namedItem(name);
            if (all || touched.has(input) || form.dataset.attempted === 'true') showError(form, name, errors[name] || '');
        }
        const summary = form.querySelector('[data-form-error]');
        if (summary && (all || form.dataset.attempted === 'true')) summary.hidden = Object.keys(errors).length === 0;
        return errors;
    }
    const staffLookup = page.querySelector('[data-staff-lookup]');
    if (staffLookup) {
        const form = staffLookup.form;
        const dni = form.elements.namedItem('dni');
        const name = form.elements.namedItem('staffName');
        const sex = form.elements.namedItem('sexo');
        const email = form.elements.namedItem('email');
        const message = form.querySelector('#staff-lookup-message');
        let request;
        const filterDni = value => value.replace(/[^0-9]/g, '').slice(0, 8);
        dni.value = filterDni(dni.value);
        let previousDni = dni.value;
        staffLookup.hidden = false;
        dni.addEventListener('input', () => {
            const filtered = filterDni(dni.value);
            if (dni.value !== filtered) {
                const cursor = filterDni(dni.value.slice(0, dni.selectionStart)).length;
                dni.value = filtered;
                dni.setSelectionRange(cursor, cursor);
            }
            if (filtered === previousDni) return;
            previousDni = filtered;
            request?.abort();
            request = undefined;
            staffLookup.disabled = false;
            name.value = '';
            sex.value = '';
            email.value = '';
            message.textContent = '';
        });
        staffLookup.addEventListener('click', async () => {
            const currentDni = dni.value;
            if (!staffDniPattern.test(currentDni)) {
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
                sex.value = ['MASCULINO', 'FEMENINO'].includes(data.sexo) ? data.sexo : '';
                email.value = data.email || '';
                sex.dispatchEvent(new Event('change', {bubbles: true}));
                email.dispatchEvent(new Event('input', {bubbles: true}));
                const status = data.existeEmpleado ? 'Se vinculará la ficha de este empleado.'
                    : data.existePersona ? 'Se usará el nombre registrado para crear la ficha.'
                    : 'Nombre completado.';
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
        for (const input of form.querySelectorAll('input:not([type="hidden"]),select')) {
            if (input.getAttribute('aria-invalid') === 'true') touched.add(input);
            input.addEventListener('blur', () => {
                touched.add(input);
                if (input.name === 'username' && accountNamePattern.test(input.value)) input.value = input.value.toLowerCase();
                validate(form);
            });
            input.addEventListener('input', () => {
                if (input.name === 'confirmation') touched.add(input);
                validate(form);
            });
            input.addEventListener('change', () => { touched.add(input); validate(form); });
        }
        form.addEventListener('submit', event => {
            if (form.dataset.submitting === 'true') { event.preventDefault(); return; }
            form.dataset.attempted = 'true';
            const errors = validate(form, true);
            const firstInvalid = form.elements.namedItem(Object.keys(errors)[0]);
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
    const accountDetailsModal = page.querySelector('#account-details-modal');
    const accountDetailValues = Object.fromEntries([...accountDetailsModal.querySelectorAll('[data-account-value]')]
        .map(element => [element.dataset.accountValue, element]));
    const displayDetail = value => value?.trim() || 'No registrado';
    for (const button of page.querySelectorAll('[data-view-account]')) button.addEventListener('click', () => {
        const row = button.closest('[data-account-row]');
        const data = row.dataset;
        const documentNumber = [data.documentType, data.documentNumber].filter(Boolean).join(' ');
        const values = {
            username: data.accountName,
            role: data.roleLabel,
            'staff-name': data.staffName,
            document: documentNumber,
            sex: data.staffSex === 'MASCULINO' ? 'Masculino' : data.staffSex === 'FEMENINO' ? 'Femenino' : '',
            email: data.email
        };
        for (const [key, element] of Object.entries(accountDetailValues)) {
            element.textContent = displayDetail(values[key]);
        }
    });
    const editAccountModalElement = page.querySelector('#edit-account-modal');
    const editAccountModal = bootstrap.Modal.getOrCreateInstance(editAccountModalElement);
    const editAccountForm = page.querySelector('#edit-account-form');
    for (const button of page.querySelectorAll('[data-edit-account]')) button.addEventListener('click', () => {
        const row = button.closest('[data-account-row]');
        const data = row.dataset;
        editAccountForm.action = button.dataset.editUrl;
        editAccountForm.dataset.username = data.accountName || '';
        editAccountForm.elements.namedItem('dni').value = data.documentNumber || '';
        editAccountForm.elements.namedItem('staffName').value = data.staffName || '';
        editAccountForm.elements.namedItem('sexo').value = data.staffSex || '';
        editAccountForm.elements.namedItem('email').value = data.email || '';
        editAccountForm.elements.namedItem('username').value = data.accountName || '';
        const role = row.querySelector('.ua-role-editor select');
        const roleSelect = editAccountForm.elements.namedItem('roleId');
        roleSelect.value = role?.value || '';
        const isOwnAccount = data.accountName?.toLowerCase() === page.dataset.currentUsername?.toLowerCase();
        for (const option of roleSelect.options) {
            option.disabled = isOwnAccount && option.dataset.roleName !== 'ADMIN';
        }
        delete editAccountForm.dataset.attempted;
        delete editAccountForm.dataset.submitting;
        for (const name of ['dni', 'staffName', 'sexo', 'email', 'username', 'roleId']) showError(editAccountForm, name, '');
        const summary = editAccountForm.querySelector('[data-form-error]');
        if (summary) summary.hidden = true;
        editAccountModal.show();
    });
    editAccountModalElement.addEventListener('shown.bs.modal', () => editAccountForm.elements.namedItem('dni').focus());
    editAccountModalElement.addEventListener('hidden.bs.modal', () => {
        editAccountForm.reset();
        delete editAccountForm.dataset.attempted;
        delete editAccountForm.dataset.username;
        for (const option of editAccountForm.elements.namedItem('roleId').options) option.disabled = false;
        for (const name of ['dni', 'staffName', 'sexo', 'email', 'username', 'roleId']) showError(editAccountForm, name, '');
    });
    const passwordModalElement = page.querySelector('#password-reset-modal');
    const passwordModal = bootstrap.Modal.getOrCreateInstance(passwordModalElement);
    const passwordForm = page.querySelector('#password-reset-form');
    const resetAccount = page.querySelector('[data-reset-account]');
    for (const button of page.querySelectorAll('[data-reset-password]')) button.addEventListener('click', () => {
        passwordForm.action = button.dataset.resetUrl;
        passwordForm.dataset.username = button.dataset.username || '';
        resetAccount.textContent = button.dataset.username || '';
        passwordForm.reset();
        delete passwordForm.dataset.attempted;
        for (const name of ['password', 'confirmation']) showError(passwordForm, name, '');
    });
    passwordModalElement.addEventListener('shown.bs.modal', () => passwordForm.elements.namedItem('password').focus());
    passwordModalElement.addEventListener('hidden.bs.modal', () => {
        passwordForm.reset();
        delete passwordForm.dataset.attempted;
        for (const name of ['password', 'confirmation']) showError(passwordForm, name, '');
    });
    const actionModalElement = page.querySelector('#account-action-modal');
    const actionModal = bootstrap.Modal.getOrCreateInstance(actionModalElement);
    const actionMessage = page.querySelector('#account-action-message');
    const actionTitle = page.querySelector('#account-action-title');
    const actionIcon = page.querySelector('#account-action-icon i');
    const actionNote = page.querySelector('#account-action-note');
    const actionConfirmButton = page.querySelector('#confirm-account-action');
    let pendingAccountForm = null;
    function askAccountConfirmation(form, message, confirmLabel) {
        pendingAccountForm = form;
        actionMessage.textContent = message;
        actionConfirmButton.textContent = confirmLabel;
        const deleting = form.matches('[data-delete-account]');
        actionTitle.textContent = deleting ? 'Eliminar cuenta definitivamente' : 'Desactivar cuenta';
        actionIcon.className = deleting ? 'bi bi-trash3-fill' : 'bi bi-person-x-fill';
        actionNote.textContent = deleting ? 'Esta acción es permanente y no se puede deshacer.' : 'La sesión de esta cuenta se cerrará al aplicar el cambio.';
        actionModal.show();
    }
    for (const form of page.querySelectorAll('[data-state-account]')) form.addEventListener('submit', event => {
        if (form.elements.namedItem('active')?.value !== 'false') return;
        event.preventDefault();
        const username = form.dataset.username || 'esta cuenta';
        askAccountConfirmation(form, `¿Desactivar la cuenta "${username}"? Su acceso al sistema se cerrará.`, 'Desactivar');
    });
    for (const form of page.querySelectorAll('[data-delete-account]')) form.addEventListener('submit', event => {
        event.preventDefault();
        const username = form.dataset.username || 'esta cuenta';
        askAccountConfirmation(form, `¿Eliminar definitivamente la cuenta "${username}"? Esta acción no se puede deshacer.`, 'Eliminar');
    });
    actionConfirmButton.addEventListener('click', () => {
        if (!pendingAccountForm) return;
        const form = pendingAccountForm;
        pendingAccountForm = null;
        actionModal.hide();
        form.submit();
    });
    actionModalElement.addEventListener('hidden.bs.modal', () => {
        pendingAccountForm = null;
        actionConfirmButton.textContent = 'Confirmar';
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
