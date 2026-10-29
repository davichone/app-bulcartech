package com.bulcartech.web.services.comercial;

import org.springframework.stereotype.Component;

import java.io.IOException;

/** Genera la representación imprimible de una factura de venta. */
@Component
public class FacturaPdfGenerator {
    private final BoletaPdfGenerator comprobantePdf;

    public FacturaPdfGenerator(BoletaPdfGenerator comprobantePdf) {
        this.comprobantePdf = comprobantePdf;
    }

    public byte[] generar(BoletaPdfGenerator.DatosBoleta datos) throws IOException {
        return comprobantePdf.generar(datos, "FACTURA DE VENTA");
    }
}
