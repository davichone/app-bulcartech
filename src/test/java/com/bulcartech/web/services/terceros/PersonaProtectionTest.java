package com.bulcartech.web.services.terceros;

import com.bulcartech.web.dto.terceros.PersonaForm;
import com.bulcartech.web.entities.terceros.Persona;
import com.bulcartech.web.repositories.PersonaRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PersonaProtectionTest {
    @Test void creatingAnotherThirdPartyDoesNotSilentlyOverwriteAnExistingPerson() {
        var repo=mock(PersonaRepository.class); var existing=new Persona(); existing.setId(1L); existing.setNombreMostrado("Ana Original");
        when(repo.findByTipoDocumentoIgnoreCaseAndNumeroDocumentoIgnoreCase("DNI","12345678")).thenReturn(Optional.of(existing));
        var form=new PersonaForm(); form.setTipoDocumento("DNI");form.setNumeroDocumento("12345678");form.setNombreCompleto("Otro Nombre");
        var service=new PersonaService(repo);
        assertThrows(BusinessRuleException.class,()->service.resolveAndUpdate(form,null));
        assertEquals("Ana Original",existing.getNombreMostrado()); verify(repo,never()).save(any());
        form.setUsarDatosPersonaExistente(true);
        assertSame(existing,service.resolveAndUpdate(form,null));
        assertEquals("Ana Original",existing.getNombreMostrado()); verify(repo,never()).save(any());
    }
    @Test void aForgedPersonIdCannotRedirectAnEditToSomeoneElse() {
        var repo=mock(PersonaRepository.class); var form=new PersonaForm();form.setPersonaId(99L);
        assertThrows(BusinessRuleException.class,()->new PersonaService(repo).resolveAndUpdate(form,1L));
        verifyNoInteractions(repo);
    }
}
