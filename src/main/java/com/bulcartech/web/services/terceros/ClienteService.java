package com.bulcartech.web.services.terceros;

import com.bulcartech.web.dto.terceros.ClienteForm;
import com.bulcartech.web.entities.terceros.Cliente;
import com.bulcartech.web.entities.terceros.Persona;
import com.bulcartech.web.repositories.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class ClienteService {
    private final ClienteRepository clienteRepository;
    private final PersonaService personaService;

    public ClienteService(ClienteRepository clienteRepository, PersonaService personaService) {
        this.clienteRepository = clienteRepository;
        this.personaService = personaService;
    }

    @Transactional(readOnly = true)
    public List<Cliente> search(String search) {
        return clienteRepository.search(search == null ? "" : search.trim());
    }

    @Transactional(readOnly = true)
    public ClienteForm getForm(Long id) {
        Cliente cliente = find(id);
        ClienteForm form = new ClienteForm();
        form.setClienteId(cliente.getId());
        form.setCodigoCliente(cliente.getCodigoCliente());
        personaService.copyToForm(cliente.getPersona(), form);
        return form;
    }

    @Transactional
    public Cliente save(ClienteForm form) {
        Cliente cliente = form.getClienteId() == null ? new Cliente() : find(form.getClienteId());
        Persona persona = personaService.resolveAndUpdate(form);

        if (form.getClienteId() == null && clienteRepository.existsByPersonaId(persona.getId())) {
            throw new BusinessRuleException("La persona seleccionada ya está registrada como cliente");
        }

        String code = normalize(form.getCodigoCliente());
        validateCode(code, cliente.getId());
        cliente.setPersona(persona);
        cliente.setCodigoCliente(code);
        cliente = clienteRepository.save(cliente);

        if (cliente.getCodigoCliente() == null) {
            String generatedCode = "CLI-%06d".formatted(cliente.getId());
            validateCode(generatedCode, cliente.getId());
            cliente.setCodigoCliente(generatedCode);
            cliente = clienteRepository.save(cliente);
        }
        return cliente;
    }

    private Cliente find(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new BusinessRuleException("El cliente no existe"));
    }

    private void validateCode(String code, Long id) {
        if (code == null) return;
        boolean duplicate = id == null
                ? clienteRepository.existsByCodigoClienteIgnoreCase(code)
                : clienteRepository.existsByCodigoClienteIgnoreCaseAndIdNot(code, id);
        if (duplicate) throw new BusinessRuleException("El código de cliente ya está en uso");
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
