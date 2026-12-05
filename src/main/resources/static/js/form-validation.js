(() => {
    'use strict';
    const registry = window.formValidation || {};
    const routes = [
        [/^\/clientes\/guardar$/, 'ClienteForm'], [/^\/proveedores\/guardar$/, 'ProveedorForm'],
        [/^\/inventario\/productos\/guardar$/, 'ProductoForm'],
        [/^\/ventas\/guardar$|^\/ventas\/\d+\/(actualizar|editar)$/, 'VentaForm'],
        [/^\/ventas\/\d+\/emitir$/, 'EmisionVentaForm'],
        [/^\/compras\/guardar$/, 'CompraForm'], [/^\/compras\/\d+\/recibir$/, 'RecepcionCompraForm'],
        [/\/(anular-confirmada|anular-recibida)$/, 'AnulacionConfirmadaForm'],
        [/^\/ventas\/devoluciones\/guardar$/, 'DevolucionVentaForm'],
        [/^\/compras\/devoluciones\/guardar$/, 'DevolucionCompraForm'],
        [/^\/finanzas\/gastos\/guardar$|^\/finanzas\/gastos\/\d+\/actualizar$/, 'GastoForm'],
        [/^\/finanzas\/gastos\/\d+\/confirmar$/, 'ConfirmacionGastoForm'],
        [/^\/finanzas\/caja-bancos\/movimiento$/, 'MovimientoManualForm'],
        [/^\/finanzas\/caja-bancos\/transferencia$/, 'TransferenciaFinancieraForm'],
        [/^\/finanzas\/caja-bancos\/movimientos\/\d+\/revertir$/, 'ReversionMovimientoForm'],
        [/^\/finanzas\/cuentas-por-cobrar\/\d+\/cobrar$/, 'PagoCuentaPorCobrarForm'],
        [/^\/finanzas\/cuentas-por-pagar\/\d+\/pagar$/, 'PagoCuentaPorPagarForm'],
        [/^\/inventario\/ajustes\/guardar$/, 'AjusteForm'],
        [/^\/inventario\/transferencias\/guardar$/, 'TransferForm'],
        [/^\/extraccion\/registros\/guardar$/, 'ExtraccionForm'],
        [/^\/produccion\/registros\/guardar$/, 'ProduccionForm']
    ];
    const today = new Intl.DateTimeFormat('sv-SE', {timeZone: 'America/Lima'}).format(new Date());
    const controls = form => [...form.querySelectorAll('input[name], select[name], textarea[name]')];
    const baseName = input => input.name.replace(/\[\d+\]/g, '[]');
    const acceptedNumbers = new WeakMap();
    function notice(input, message) {
        const box = input.parentElement.classList.contains('input-group') ? input.parentElement.parentElement : input.parentElement;
        let help = box.querySelector(`[data-input-notice="${input.name}"]`);
        if (!help && message) {
            help = document.createElement('small'); help.className = 'form-text text-danger d-block';
            help.dataset.inputNotice = input.name; help.setAttribute('aria-live', 'polite');
            box.append(help);
        }
        if (help) help.textContent = message;
    }
    function filterKind(input) {
        if (input.name === 'nombreCompleto') return 'name';
        if (input.name === 'telefono') return 'phone';
        if (input.name === 'numeroDocumento') return 'digits';
        if (input.name === 'codigoCliente') return 'client-code';
        if (input.name === 'codigo') return 'code';
        if (input.name === 'serieDocumento') return 'series';
        return '';
    }
    function cleanText(input) {
        const kind = filterKind(input);
        if (!kind || input.disabled) return;
        const original = input.value; let cleaned = original;
        if (kind === 'digits') cleaned = original.replace(/[^0-9]/g, '');
        if (kind === 'name') cleaned = original.replace(/[^\p{L}\p{M} .’'\-]/gu, '');
        if (kind === 'client-code') cleaned = original.replace(/[^A-Za-z0-9._/\-]/g, '');
        if (kind === 'code') cleaned = original.replace(/[^\p{L}\p{N}._/\-]/gu, '');
        if (kind === 'series') cleaned = original.replace(/[^A-Za-z0-9\-]/g, '');
        if (kind === 'phone') {
            cleaned = original.replace(/[^0-9+() \-]/g, '').replace(/(?!^)\+/g, '').replace(/([ -])\1+/g, '$1');
            let opens = 0, closes = 0, digits = 0;
            cleaned = [...cleaned].filter(c => {
                if (/[0-9]/.test(c)) return ++digits <= 15;
                if (c === '(') return ++opens === 1 && closes === 0;
                if (c === ')') return opens === 1 && ++closes === 1;
                return true;
            }).join('');
        }
        if (input.maxLength > 0) cleaned = cleaned.slice(0, input.maxLength);
        if (cleaned !== original) {
            const cursor = input.selectionStart;
            input.value = cleaned;
            if (cursor !== null) input.setSelectionRange(Math.max(0, cursor - (original.length - cleaned.length)), Math.max(0, cursor - (original.length - cleaned.length)));
            notice(input, kind === 'digits' ? `Solo se admiten números, hasta ${input.maxLength} dígitos.` : 'Se omitieron caracteres no permitidos en este campo.');
        } else notice(input, '');
    }
    function validNumber(input, value) {
        if (value === '') return true;
        const decimals = input.step && input.step !== 'any' ? (input.step.split('.')[1]?.length || 0) : 0;
        return new RegExp(`^[0-9]+(?:\\.[0-9]{0,${decimals}})?$`).test(value)
            && (decimals > 0 || !value.includes('.'))
            && (!input.max || Number(value) <= Number(input.max));
    }
    function filterNumber(input) {
        if (validNumber(input, input.value) && !input.validity.badInput) {
            acceptedNumbers.set(input, input.value); notice(input, '');
        } else {
            input.value = acceptedNumbers.get(input) || '';
            notice(input, 'Use un valor positivo dentro del límite y con los decimales permitidos.');
        }
    }
    function ruleSet(form) {
        const path = new URL(form.action, location.href).pathname;
        return registry[routes.find(([route]) => route.test(path))?.[1]] || {};
    }
    function applyRules(form) {
        if (form.matches('[data-user-access-form]')) return;
        if (form.method.toLowerCase() !== 'post') return;
        form.querySelectorAll('[data-input-notice]').forEach(help => {
            const owner = help.parentElement.querySelector('input[name]');
            if (owner && owner.name !== help.dataset.inputNotice) help.remove();
        });
        const rules = ruleSet(form);
        for (const input of controls(form)) {
            if (input.type === 'hidden' || input.type === 'checkbox') continue;
            const rule = rules[baseName(input)];
            if (!rule) continue;
            if (rule.required) input.required = true;
            if (rule.type) input.type = rule.type;
            if (input instanceof HTMLInputElement || input instanceof HTMLTextAreaElement) {
                if (rule.maxLength && rule.maxLength < 2147483647) input.maxLength = rule.maxLength;
                if (rule.minLength) input.minLength = rule.minLength;
            }
            if (input.type === 'number') {
                if (rule.min !== undefined) input.min = rule.min;
                if (rule.max !== undefined) input.max = rule.max;
                if (rule.step) input.step = rule.step;
                const productName = input.name.replace(/\.cantidad$/, '.productoId');
                const product = productName !== input.name && form.elements.namedItem(productName);
                const unitStep = product?.selectedOptions?.[0]?.dataset.quantityStep;
                if (unitStep === '1') { input.step = '1'; if (Number(input.min) > 0) input.min = '1'; }
                if (!acceptedNumbers.has(input) && validNumber(input, input.value)) acceptedNumbers.set(input, input.value);
            }
            if (input.type === 'date' && rule.pastOrPresent) input.max = today;
        }
        personRules(form);
        const rejected = form.elements.namedItem('cantidadRechazada');
        const reason = form.elements.namedItem('motivoRechazo');
        if (rejected && reason) reason.required = Number(rejected.value) > 0;
        const due = form.elements.namedItem('fechaVencimiento'), date = form.elements.namedItem('fecha'), payment = form.elements.namedItem('formaPago');
        if (due && date) {
            if ((!payment || payment.value === 'credito') && date.value) due.min = date.value;
            else due.removeAttribute('min');
        }
    }
    function personRules(form) {
        const type = form.elements.namedItem('tipoPersona');
        if (!type) return;
        const company = type.value === 'JURIDICA';
        for (const [name, active] of [['nombreCompleto', !company], ['razonSocial', company]]) {
            const input = form.elements.namedItem(name);
            if (input) { input.required = active; input.disabled = !active; input.minLength = active ? 2 : 0; }
        }
        const documentType = form.elements.namedItem('tipoDocumento');
        const number = form.elements.namedItem('numeroDocumento');
        if (!documentType || !number) return;
        documentType.required = true;
        if (company && documentType.value && documentType.value !== 'RUC') documentType.value = 'RUC';
        if (!company && documentType.value === 'RUC') documentType.value = '';
        for (const option of documentType.options) {
            if (option.value) option.disabled = company ? option.value !== 'RUC' : option.value === 'RUC';
        }
        const digits = {DNI: 8, RUC: 11, CE: 9}[documentType.value];
        const previousKind = number.dataset.documentKind;
        if (previousKind !== undefined && previousKind !== documentType.value) { number.value = ''; number.setCustomValidity(''); }
        number.dataset.documentKind = documentType.value;
        number.disabled = !documentType.value;
        number.placeholder = documentType.value ? (digits ? `${digits} dígitos` : 'Número de documento') : 'Seleccione primero el tipo de documento';
        number.minLength = digits || 1; number.maxLength = digits || 15;
        number.pattern = digits ? `[0-9]{${digits}}` : '[A-Za-z0-9\\-]+';
        number.inputMode = digits ? 'numeric' : 'text';
        number.title = digits ? `Ingrese exactamente ${digits} dígitos.` : 'Use letras, números o guiones, hasta 15 caracteres.';
    }
    function check(input, rules) {
        if (input.disabled) { input.setCustomValidity(''); return; }
        if (!input.willValidate) return;
        input.setCustomValidity('');
        if (rules[baseName(input)]?.notBlank && !input.value.trim()) input.setCustomValidity('Complete este campo; no use solo espacios.');
        const pattern = rules[baseName(input)]?.pattern;
        if (pattern && input.value && !new RegExp(`^(?:${pattern})$`, 'u').test(input.value))
            input.setCustomValidity(input.title || 'Revise el formato de este campo.');
        if (input.type === 'email' && input.value.trim() && !/^[^\s@]+@gmail\.com$/iu.test(input.value.trim()))
            input.setCustomValidity('Ingrese un correo que termine en @gmail.com.');
        if (input.type === 'number' && /[eE]/.test(input.value)) input.setCustomValidity('Ingrese un número decimal, sin notación científica.');
        if (input.name === 'telefono' && input.value.trim()) {
            const digits = input.value.replace(/[^0-9]/g, '').length;
            if (digits < 7 || digits > 15) input.setCustomValidity('Ingrese un teléfono de entre 7 y 15 dígitos.');
            if (!/^(?:\+?[0-9]+|\([0-9]+\))(?:[ -]?\([0-9]+\))?(?:[ -]?[0-9]+)*$/.test(input.value.trim()))
                input.setCustomValidity('Use un solo + al inicio, grupos de números y separadores sin repetir.');
        }
        const form = input.form;
        if (!form?.elements.namedItem('tipoPersona') && ['serieDocumento', 'numeroDocumento'].includes(input.name)) {
            const series = form?.elements.namedItem('serieDocumento');
            const number = form?.elements.namedItem('numeroDocumento');
            const type = form?.elements.namedItem('tipoDocumento');
            if (series && number && (series.value.trim() || number.value.trim())
                    && (!series.value.trim() || !number.value.trim() || !type?.value.trim()))
                input.setCustomValidity('Complete tipo, serie y número del comprobante.');
        }
        const selectedCustomer = form?.elements.namedItem('clienteId')?.selectedOptions?.[0];
        if (input.name === 'tipoDocumento' && input.value.toUpperCase() === 'FACTURA'
                && selectedCustomer?.value && selectedCustomer.dataset.invoiceEligible !== 'true')
            input.setCustomValidity('Para registrar una factura, seleccione un cliente con RUC de 11 dígitos.');
        if (input.name === 'cantidadBuena') {
            const rejected = form?.elements.namedItem('cantidadRechazada');
            if (rejected && Number(input.value) + Number(rejected.value) <= 0)
                input.setCustomValidity('Registre al menos una unidad producida o rechazada.');
        }
        const date = form?.elements.namedItem('fecha');
        const payment = form?.elements.namedItem('formaPago');
        if (input.name === 'fechaVencimiento' && (!payment || payment.value === 'credito') && date?.value && input.value && input.value < date.value)
            input.setCustomValidity('El vencimiento no puede ser anterior a la fecha del documento.');
        const pairs = {almacenDestinoId: 'almacenOrigenId', cuentaDestinoId: 'cuentaOrigenId'};
        const origin = pairs[input.name] && form?.elements.namedItem(pairs[input.name]);
        if (origin?.value && input.value && input.value === origin.value)
            input.setCustomValidity('El origen y el destino deben ser diferentes.');
        const validity = input.validity;
        if (validity.customError) return;
        if (validity.valueMissing) input.setCustomValidity('Complete o seleccione este campo.');
        else if (validity.badInput) input.setCustomValidity('Ingrese un número válido.');
        else if (validity.rangeUnderflow) input.setCustomValidity(`El valor mínimo permitido es ${input.min}.`);
        else if (validity.rangeOverflow) input.setCustomValidity(`El valor máximo permitido es ${input.max}.`);
        else if (validity.stepMismatch) input.setCustomValidity(`Use incrementos de ${input.step}.`);
        else if (validity.typeMismatch) input.setCustomValidity('Ingrese un correo electrónico válido.');
        else if (validity.patternMismatch) input.setCustomValidity(input.title || 'Revise el formato de este campo.');
    }
    document.querySelectorAll('form').forEach(applyRules);
    new MutationObserver(records => {
        const forms = new Set();
        for (const record of records) for (const node of record.addedNodes) {
            if (node instanceof Element) {
                const form = node.closest('form'); if (form) forms.add(form);
                node.querySelectorAll('form').forEach(f => forms.add(f));
            }
        }
        forms.forEach(applyRules);
    }).observe(document.body, {childList: true, subtree: true});
    document.addEventListener('change', event => {
        const input = event.target;
        if (input.form?.matches('[data-user-access-form]')) return;
        if (input.form) { applyRules(input.form); controls(input.form).forEach(i => i.setCustomValidity('')); }
    });
    document.addEventListener('input', event => {
        if (event.target.form?.matches('[data-user-access-form]')) return;
        if (typeof event.target.setCustomValidity === 'function') event.target.setCustomValidity('');
        if (event.isComposing || !(event.target instanceof HTMLInputElement)) return;
        if (event.target.type === 'number') filterNumber(event.target); else cleanText(event.target);
    }, true);
    document.addEventListener('compositionend', event => { if (event.target instanceof HTMLInputElement) cleanText(event.target); });
    document.addEventListener('invalid', event => {
        if (!event.target.form?.matches('[data-user-access-form]')) check(event.target, ruleSet(event.target.form));
    }, true);
    document.addEventListener('submit', event => {
        const form = event.target;
        if (!(form instanceof HTMLFormElement) || form.method.toLowerCase() !== 'post') return;
        if (form.matches('[data-user-access-form]')) return;
        applyRules(form);
        controls(form).forEach(input => check(input, ruleSet(form)));
        if (!form.reportValidity()) { event.preventDefault(); event.stopImmediatePropagation(); }
    }, true);
    document.addEventListener('keydown', event => {
        if (event.target.type === 'number' && ['e', 'E', '+', '-'].includes(event.key)) event.preventDefault();
    });
    document.addEventListener('beforeinput', event => {
        if (event.target.type === 'number' && event.data && (/[^0-9.]/.test(event.data) || (event.data === '.' && event.target.step === '1'))) event.preventDefault();
    });
    document.addEventListener('paste', event => {
        if (event.target instanceof HTMLInputElement && event.target.type !== 'number' && filterKind(event.target)) {
            event.preventDefault();
            const input = event.target, start = input.selectionStart ?? input.value.length, end = input.selectionEnd ?? start;
            const text = event.clipboardData.getData('text');
            input.value = input.value.slice(0, start) + text + input.value.slice(end);
            input.setSelectionRange(start + text.length, start + text.length);
            input.dispatchEvent(new Event('input', {bubbles: true}));
        }
        if (event.target.type === 'number') {
            const text = event.clipboardData.getData('text').trim();
            if (/[^0-9.]/.test(text) || !validNumber(event.target, text)) {
                event.preventDefault(); notice(event.target, 'El valor pegado no tiene un formato o precisión permitidos.');
            }
        }
    });
})();
