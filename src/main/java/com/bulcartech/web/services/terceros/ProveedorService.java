package com.bulcartech.web.services.terceros;

import com.bulcartech.web.dto.terceros.ProveedorForm;
import com.bulcartech.web.entities.terceros.Persona;
import com.bulcartech.web.entities.terceros.Proveedor;
import com.bulcartech.web.repositories.ProveedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProveedorService {
    private final ProveedorRepository proveedorRepository;
    private final PersonaService personaService;

    public ProveedorService(ProveedorRepository proveedorRepository, PersonaService personaService) {
        this.proveedorRepository = proveedorRepository;
        this.personaService = personaService;
    }

    @Transactional(readOnly = true)
    public List<Proveedor> search(String search) {
        return proveedorRepository.search(search == null ? "" : search.trim());
    }

    @Transactional(readOnly = true)
    public ProveedorForm getForm(Long id) {
        Proveedor proveedor = find(id);
        ProveedorForm form = new ProveedorForm();
        form.setProveedorId(proveedor.getId());
        form.setCategoria(proveedor.getCategoria());
        personaService.copyToForm(proveedor.getPersona(), form);
        return form;
    }

    @Transactional
    public Proveedor save(ProveedorForm form) {
        Proveedor proveedor = form.getProveedorId() == null ? new Proveedor() : find(form.getProveedorId());
        Persona persona = personaService.resolveAndUpdate(form);

        if (form.getProveedorId() == null && proveedorRepository.existsByPersonaId(persona.getId())) {
            throw new BusinessRuleException("La persona seleccionada ya está registrada como proveedor");
        }

        proveedor.setPersona(persona);
        proveedor.setCategoria(form.getCategoria().trim());
        return proveedorRepository.save(proveedor);
    }

    private Proveedor find(Long id) {
        return proveedorRepository.findById(id)
                .orElseThrow(() -> new BusinessRuleException("El proveedor no existe"));
    }
}
