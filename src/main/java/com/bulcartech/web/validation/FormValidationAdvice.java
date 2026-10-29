package com.bulcartech.web.validation;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.dto.extraccion.*;
import com.bulcartech.web.dto.finanzas.*;
import com.bulcartech.web.dto.inventario.*;
import com.bulcartech.web.dto.produccion.*;
import com.bulcartech.web.dto.terceros.*;
import jakarta.validation.Validator;
import jakarta.validation.constraints.*;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import java.lang.reflect.ParameterizedType;
import java.math.BigDecimal;
import java.util.*;

/** Publishes input constraints from the same annotations used on POST requests. */
@ControllerAdvice(basePackages = "com.bulcartech.web.controllers")
public class FormValidationAdvice {
    public record QuantityPresentation() {
        public String step(com.bulcartech.web.entities.inventario.Producto product) {
            return com.bulcartech.web.services.inventario.InventoryQuantityRules.step(product);
        }
    }
    @ModelAttribute("quantityRules")
    public QuantityPresentation quantityRules() { return new QuantityPresentation(); }

    private final Map<String, Map<String, Map<String, Object>>> rules = new LinkedHashMap<>();

    public FormValidationAdvice(Validator validator) {
        for (Class<?> type : List.of(ClienteForm.class, ProveedorForm.class, ProductoForm.class,
                VentaForm.class, CompraForm.class, EmisionVentaForm.class, RecepcionCompraForm.class,
                AnulacionConfirmadaForm.class, DevolucionVentaForm.class, DevolucionCompraForm.class,
                GastoForm.class, ConfirmacionGastoForm.class, MovimientoManualForm.class,
                TransferenciaFinancieraForm.class, ReversionMovimientoForm.class,
                PagoCuentaPorCobrarForm.class, PagoCuentaPorPagarForm.class,
                AjusteForm.class, TransferForm.class, ExtraccionForm.class, ProduccionForm.class)) {
            var fields = new LinkedHashMap<String, Map<String, Object>>();
            describe(validator, type, "", fields);
            rules.put(type.getSimpleName(), Collections.unmodifiableMap(fields));
        }
    }

    @ModelAttribute("formValidation")
    public Map<String, Map<String, Map<String, Object>>> formValidation() {
        return Collections.unmodifiableMap(rules);
    }

    private void describe(Validator validator, Class<?> type, String prefix,
                          Map<String, Map<String, Object>> fields) {
        for (var property : validator.getConstraintsForClass(type).getConstrainedProperties()) {
            String name = property.getPropertyName();
            if (Collection.class.isAssignableFrom(property.getElementClass())) {
                var field = ReflectionUtils.findField(type, name);
                if (field != null && field.getGenericType() instanceof ParameterizedType generic
                        && generic.getActualTypeArguments()[0] instanceof Class<?> child) {
                    describe(validator, child, prefix + name + "[].", fields);
                }
                continue;
            }
            Map<String, Object> values = new LinkedHashMap<>();
            if (property.getElementClass() == Integer.class || property.getElementClass() == Long.class) values.put("step", "1");
            for (var constraint : property.getConstraintDescriptors()) {
                switch (constraint.getAnnotation()) {
                    case NotNull ignored -> values.put("required", true);
                    case NotBlank ignored -> { values.put("required", true); values.put("notBlank", true); }
                    case Size size -> { values.put("maxLength", size.max()); values.put("minLength", size.min()); }
                    case Min min -> values.put("min", Long.toString(min.value()));
                    case Max max -> values.put("max", Long.toString(max.value()));
                    case Positive ignored -> values.put("min", "1");
                    case DecimalMin min -> values.put("min", min.value());
                    case DecimalMax max -> maximum(values, max.value());
                    case Digits digits -> {
                        values.put("step", BigDecimal.ONE.movePointLeft(digits.fraction()).toPlainString());
                        maximum(values, BigDecimal.TEN.pow(digits.integer())
                                .subtract(BigDecimal.ONE.movePointLeft(digits.fraction())).toPlainString());
                    }
                    case PastOrPresent ignored -> values.put("pastOrPresent", true);
                    case Email ignored -> values.put("type", "email");
                    case Pattern pattern -> {
                        if (!pattern.regexp().contains("(?i)")) values.put("pattern", pattern.regexp());
                    }
                    default -> { }
                }
            }
            if (!values.isEmpty()) fields.put(prefix + name, Collections.unmodifiableMap(values));
        }
    }

    private void maximum(Map<String, Object> values, String max) {
        Object previous = values.get("max");
        if (previous == null || new BigDecimal(max).compareTo(new BigDecimal(previous.toString())) < 0)
            values.put("max", max);
    }
}
