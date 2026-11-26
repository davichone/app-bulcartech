(() => {
    const forms = [...document.querySelectorAll('form')].filter(form => form.querySelector('[data-geo]'));
    if (!forms.length) return;
    const normalized = value => (value || '').normalize('NFD').replace(/\p{M}/gu,'').trim().replace(/\s+/g,' ').toUpperCase();
    const locationFillers = new WeakMap();
    for (const form of forms) form.dataset.geoLoading = 'true';
    const catalogReady = fetch('/js/ubicaciones.json').then(response => { if (!response.ok) throw new Error('catálogo'); return response.json(); }).then(places => {
        if (!Array.isArray(places) || !places.length || !places.every(p => ['departamento','provincia','distrito'].every(k => typeof p[k] === 'string' && p[k])))
            throw new Error('Catálogo inválido');
        for (const form of forms) {
            const department = form.querySelector('[data-geo="department"]');
            const province = form.querySelector('[data-geo="province"]');
            const district = form.querySelector('[data-geo="district"]');
            function options(select, values, previous = '') {
                const unique = [...new Set(values)].sort((a,b) => a.localeCompare(b,'es'));
                select.replaceChildren(new Option('Seleccione...', ''));
                for (const value of unique) select.add(new Option(value, value, false, normalized(value) === normalized(previous)));
                if (previous && !unique.some(value => normalized(value) === normalized(previous))) {
                    select.add(new Option(`${previous} (revise la ubicación)`, previous, false, true));
                    select.setCustomValidity('La ubicación anterior no pertenece al catálogo; seleccione una ubicación válida.');
                } else select.setCustomValidity('');
            }
            function refresh(previousProvince = '', previousDistrict = '') {
                options(province, places.filter(p => p.departamento === department.value).map(p => p.provincia), previousProvince);
                options(district, places.filter(p => p.departamento === department.value && p.provincia === province.value).map(p => p.distrito), previousDistrict);

                province.required = !!department.value; district.required = !!department.value;
                province.disabled = !department.value; district.disabled = !province.value;
            }
            const oldProvince = province.value, oldDistrict = district.value;
            options(department, places.map(p => p.departamento), department.value);
            refresh(oldProvince, oldDistrict);
            department.addEventListener('change', () => refresh());
            province.addEventListener('change', () => refresh(province.value));
            district.addEventListener('change', () => district.setCustomValidity(''));
            locationFillers.set(form, (data, isCurrent) => {
                if (!isCurrent() || department.value || province.value || district.value) return false;
                const keys = ['departamento', 'provincia', 'distrito'];
                const hasNames = keys.every(key => normalized(data[key]));
                const match = hasNames
                    ? places.find(place => keys.every(key => normalized(place[key]) === normalized(data[key])))
                    : places.find(place => data.ubigeo && place.ubigeo === data.ubigeo.trim());
                if (!match) return false;
                department.value = match.departamento;
                refresh(match.provincia, match.distrito);
                return true;
            });
            form.dataset.geoLoading = 'false';
        }
    }).catch(() => {
        for (const form of forms) {
            form.dataset.geoLoading = 'failed';
            const error = document.createElement('p'); error.className = 'text-warning-emphasis small'; error.setAttribute('role','status');
            error.textContent = 'No se pudo cargar el catálogo. Puede guardar sin ubicación o conservar la registrada; los datos se validarán en el servidor. Recargue para elegir otra ubicación.';
            form.querySelector('[data-geo="department"]').parentElement.append(error);
        }
    });

    for (const form of forms) {
        form.addEventListener('geo:fill', ({detail}) => {
            detail.result = catalogReady.then(() => locationFillers.get(form)?.(detail.data, detail.isCurrent));
        });
    }
})();
