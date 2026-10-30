package com.bulcartech.web.services.comercial;

import com.bulcartech.web.entities.terceros.Cliente;
import com.bulcartech.web.services.inventario.InventoryBusinessException;

/** Shared checks for locally registered commercial documents. */
public final class CommercialDocumentRules {
    private CommercialDocumentRules() { }
    public static void reference(String type, String series, String number) {
        boolean hasSeries=series!=null && !series.isBlank(), hasNumber=number!=null && !number.isBlank();
        if (hasSeries != hasNumber || ((hasSeries || hasNumber) && (type==null || type.isBlank())))
            throw new InventoryBusinessException("Complete tipo, serie y número del comprobante, o deje serie y número vacíos");
    }
    public static void customer(String type, Cliente customer) {
        if (!"FACTURA".equalsIgnoreCase(type == null ? "" : type.trim())) return;
        var person=customer==null?null:customer.getPersona();
        if (person==null || !"RUC".equalsIgnoreCase(person.getTipoDocumento())
                || person.getNumeroDocumento()==null || !person.getNumeroDocumento().matches("[0-9]{11}"))
            throw new InventoryBusinessException("Para registrar una factura, seleccione un cliente con RUC de 11 dígitos");
    }
}
