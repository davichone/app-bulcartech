(() => {
    const input = document.getElementById('productPhoto');
    const preview = document.getElementById('productPhotoPreview');
    const error = document.getElementById('productPhotoError');
    if (!input || !preview || !error) return;
    const originalSource = preview.src;
    const originalHidden = preview.hidden;
    let url = null, pending = false, invalidImage = false;
    function message(value) {
        error.textContent = value;
        error.hidden = !value;
        if (value) {
            input.setAttribute('aria-invalid', 'true');
            input.setAttribute('aria-describedby', 'productPhotoError');
        } else {
            input.removeAttribute('aria-invalid');
            input.removeAttribute('aria-describedby');
        }
    }
    function validate() {
        const file = input.files[0];
        if (!file) return true;
        if (!file.size) { message('La fotografía seleccionada está vacía.'); return false; }
        if (file.size > 5 * 1024 * 1024) { message('La fotografía admite como máximo 5 MB.'); return false; }
        if (!['image/jpeg', 'image/png'].includes(file.type) && !(file.type === '' && /\.(jpe?g|png)$/i.test(file.name))) {
            message('Seleccione una fotografía JPG o PNG.'); return false;
        }
        return true;
    }
    function restore() {
        if (url) URL.revokeObjectURL(url);
        url = null; pending = false; invalidImage = false;
        preview.src = originalSource; preview.hidden = originalHidden; message('');
    }
    input.addEventListener('change', () => {
        restore();
        const file = input.files[0];
        if (!file || !validate()) return;
        pending = true;
        const candidate = URL.createObjectURL(file);
        const image = new Image();
        image.onload = () => {
            if (input.files[0] !== file) { URL.revokeObjectURL(candidate); return; }
            pending = false;
            if (image.naturalWidth > 4000 || image.naturalHeight > 4000 || image.naturalWidth * image.naturalHeight > 12000000) {
                invalidImage = true; URL.revokeObjectURL(candidate);
                message('Use una imagen de hasta 4000 píxeles por lado y 12 megapíxeles.'); return;
            }
            url = candidate; preview.src = url; preview.hidden = false;
        };
        image.onerror = () => {
            if (input.files[0] !== file) { URL.revokeObjectURL(candidate); return; }
            pending = false; invalidImage = true; URL.revokeObjectURL(candidate);
            message('No se pudo leer la fotografía. Seleccione otro archivo JPG o PNG.');
        };
        image.src = candidate;
    });
    input.form.addEventListener('submit', event => {
        if (!validate() || invalidImage || pending) {
            event.preventDefault();
            if (pending) message('Espere a que termine de cargar la vista previa.');
            input.focus();
        }
    });
    document.getElementById('productModal')?.addEventListener('hidden.bs.modal', () => {
        input.value = ''; restore();
    });
})();
