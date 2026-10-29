package com.bulcartech.web.services.inventario;

import com.bulcartech.web.entities.inventario.Producto;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;

public final class InventoryQuantityRules {
    private static final Set<String> WHOLE_UNITS = Set.of("UND", "UN", "UNID", "UNIDAD", "UNIDADES", "PZ", "PZA", "PIEZA", "PIEZAS");
    private InventoryQuantityRules() { }

    public static boolean whole(Producto product) {
        return product != null && product.getUnidadMedida() != null && product.getUnidadMedida().getCodigo() != null
                && WHOLE_UNITS.contains(product.getUnidadMedida().getCodigo().trim().toUpperCase(Locale.ROOT).replace(".", ""));
    }
    public static String step(Producto product) { return whole(product) ? "1" : "0.001"; }

    public static void validatePrecision(BigDecimal quantity) {
        if (quantity == null || quantity.signum() <= 0) throw new InventoryBusinessException("La cantidad debe ser mayor que cero");
        if (quantity.stripTrailingZeros().scale() > 3 || quantity.compareTo(new BigDecimal("99999999999.999")) > 0)
            throw new InventoryBusinessException("La cantidad de inventario admite hasta 11 enteros y 3 decimales");
    }
    public static void validate(Producto product, BigDecimal quantity) {
        validatePrecision(quantity);
        if (whole(product) && quantity.stripTrailingZeros().scale() > 0)
            throw new InventoryBusinessException("El producto " + product.getNombre() + " se maneja en unidades enteras");
    }
}
