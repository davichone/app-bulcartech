package com.bulcartech.web.services.comercial;

import com.bulcartech.web.entities.terceros.Cliente;
import com.bulcartech.web.entities.terceros.Persona;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CommercialDocumentRulesTest {
    @Test void documentReferenceIsOptionalButCannotBePartiallyEntered() {
        assertDoesNotThrow(()->CommercialDocumentRules.reference("BOLETA",null,null));
        assertDoesNotThrow(()->CommercialDocumentRules.reference("FACTURA","F001","000001"));
        assertThrows(InventoryBusinessException.class,()->CommercialDocumentRules.reference("FACTURA","F001",null));
        assertThrows(InventoryBusinessException.class,()->CommercialDocumentRules.reference("FACTURA",null,"123"));
        assertThrows(InventoryBusinessException.class,()->CommercialDocumentRules.reference(null,"F001","123"));
    }
    @Test void invoiceRequiresRucButBoletaAllowsDni() {
        var customer=new Cliente(); var person=new Persona(); customer.setPersona(person);
        person.setTipoDocumento("DNI"); person.setNumeroDocumento("12345678");
        assertDoesNotThrow(()->CommercialDocumentRules.customer("BOLETA",customer));
        assertThrows(InventoryBusinessException.class,()->CommercialDocumentRules.customer("FACTURA",customer));
        person.setTipoDocumento("RUC"); person.setNumeroDocumento("20123456789");
        assertDoesNotThrow(()->CommercialDocumentRules.customer("FACTURA",customer));
        person.setNumeroDocumento("2012345678a");
        assertThrows(InventoryBusinessException.class,()->CommercialDocumentRules.customer("FACTURA",customer));
    }
}
