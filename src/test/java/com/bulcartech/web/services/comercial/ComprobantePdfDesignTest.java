package com.bulcartech.web.services.comercial;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComprobantePdfDesignTest {
    @Test
    void facturaExtensaConservaElDetalleYElTotalEnPaginasSucesivas() throws Exception {
        var generator = new FacturaPdfGenerator(new BoletaPdfGenerator());
        try (var pdf = Loader.loadPDF(generator.generar(datos("FACTURA", 48)))) {
            assertTrue(pdf.getNumberOfPages() > 1);
            var text = new PDFTextStripper().getText(pdf);
            assertTrue(text.contains("FACTURA DE VENTA"));
            assertTrue(text.contains("CONTINUACIÓN"));
            assertTrue(text.contains("BLQ-01"));
            assertTrue(text.contains("BLQ-48"));
            assertTrue(text.contains("S/ 1,200.00"));
            assertTrue(text.contains("OBSERVACIONES"));
            assertTrue(text.contains("entrega coordinada"));
            assertTrue(text.contains("No acredita emisión electrónica ante SUNAT."));
        }
    }

    @Test
    void boletaBreveGeneraUnaSolaPaginaConSuTitulo() throws Exception {
        try (var pdf = Loader.loadPDF(new BoletaPdfGenerator().generar(datos("BOLETA", 1)))) {
            assertEquals(1, pdf.getNumberOfPages());
            assertTrue(new PDFTextStripper().getText(pdf).contains("BOLETA DE VENTA"));
        }
    }

    static BoletaPdfGenerator.DatosBoleta datos(String tipo, int cantidadLineas) {
        var precio = new BigDecimal("25.00");
        var lineas = IntStream.rangeClosed(1, cantidadLineas)
                .mapToObj(i -> new BoletaPdfGenerator.Linea("Bloque de concreto de 14 cm para muros portantes",
                        "BLQ-%02d".formatted(i), "UND", BigDecimal.ONE, precio, precio))
                .toList();
        var total = precio.multiply(BigDecimal.valueOf(cantidadLineas));
        return new BoletaPdfGenerator.DatosBoleta("VTA-202611271234", LocalDate.of(2026, 11, 27),
                tipo, "F001", "6543", "Contado", "Bulcar Tech S.A.C.", "20987650011",
                "Av. Industrial 120, Chilca", null, "Desarrollos Las Lomas S.A.C.", "RUC",
                "20987651068", "Av. Industrial 1710", lineas, total, BigDecimal.ZERO, total,
                "Observación de prueba: entrega coordinada.");
    }
}
