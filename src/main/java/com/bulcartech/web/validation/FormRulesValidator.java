package com.bulcartech.web.validation;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.dto.finanzas.*;
import com.bulcartech.web.dto.inventario.TransferForm;
import com.bulcartech.web.dto.produccion.ProduccionForm;
import com.bulcartech.web.dto.terceros.PersonaForm;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.stream.Stream;


public class FormRulesValidator implements ConstraintValidator<ValidForm, Object> {
    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true;
        context.disableDefaultConstraintViolation();
        return switch (value) {
            case PersonaForm form -> person(form, context);
            case VentaForm form -> (form.isGuardarPendiente() || !"credito".equals(form.getFormaPago()) || dueDate(form.getFecha(), form.getFechaVencimiento(), context))
                    & totals(form.getDetalles() == null ? Stream.empty() : form.getDetalles().stream().filter(Objects::nonNull)
                        .map(item -> line(item.getCantidad(), item.getPrecioFinalUnitario())), context);
            case CompraForm form -> totals(form.getDetalles() == null ? Stream.empty() : form.getDetalles().stream().filter(Objects::nonNull)
                    .map(item -> line(item.getCantidad(), item.getPrecioFinalUnitario())), context);
            case GastoForm form -> (form.isGuardarPendiente() || !"credito".equals(form.getFormaPago()) || dueDate(form.getFecha(), form.getFechaVencimiento(), context))
                    & totals(form.getDetalles() == null ? Stream.empty() : form.getDetalles().stream().filter(Objects::nonNull)
                        .map(GastoItemForm::getImporteTotalLinea), context);
            case TransferForm form -> different(form.getAlmacenOrigenId(), form.getAlmacenDestinoId(), "almacenDestinoId", context);
            case TransferenciaFinancieraForm form -> different(form.getCuentaOrigenId(), form.getCuentaDestinoId(), "cuentaDestinoId", context);
            case ProduccionForm form -> production(form, context);
            default -> true;
        };
    }

    private boolean person(PersonaForm form, ConstraintValidatorContext context) {
        boolean valid = true;
        boolean company = "JURIDICA".equals(form.getTipoPersona());
        String type = form.getTipoDocumento();
        String number = form.getNumeroDocumento() == null ? "" : form.getNumeroDocumento().trim();
        if (company ? !"RUC".equals(type) : !("DNI".equals(type) || "CE".equals(type)))
            valid = error(context, "tipoDocumento", "Persona natural debe usar DNI o CE; empresa debe usar RUC");
        if ("DNI".equals(type) && !number.matches("[0-9]{8}"))
            valid = error(context, "numeroDocumento", "El DNI debe contener exactamente 8 dígitos");
        if ("RUC".equals(type) && !number.matches("[0-9]{11}"))
            valid = error(context, "numeroDocumento", "El RUC debe contener exactamente 11 dígitos");
        if ("CE".equals(type) && !number.matches("[0-9]{9}"))
            valid = error(context, "numeroDocumento", "El carné de extranjería debe contener exactamente 9 dígitos");
        String name = company ? form.getRazonSocial() : form.getNombreCompleto();
        if (name == null || name.trim().length() < 2 || !name.matches("(?s).*\\p{L}.*"))
            valid = error(context, company ? "razonSocial" : "nombreCompleto", company
                    ? "Ingrese una razón social válida" : "Ingrese el nombre completo");
        else if (!company && !name.matches("[\\p{L}\\p{M} .’'\\-]+"))
            valid = error(context, "nombreCompleto", "El nombre solo admite letras, espacios, apóstrofes, puntos y guiones");
        if (form.getTelefono() != null && !form.getTelefono().isBlank()) {
            int digits = form.getTelefono().replaceAll("[^0-9]", "").length();
            if (digits < 7 || digits > 15)
                valid = error(context, "telefono", "Ingrese un teléfono de entre 7 y 15 dígitos, con código de país si corresponde");
            String phone = form.getTelefono().trim();
            if (!phone.matches("(?:\\+?[0-9]+|\\([0-9]+\\))(?:[ -]?\\([0-9]+\\))?(?:[ -]?[0-9]+)*"))
                valid = error(context, "telefono", "Use un solo + al inicio, grupos de números y separadores sin repetir");
        }
        boolean hasLocation = Stream.of(form.getDepartamento(), form.getProvincia(), form.getDistrito()).anyMatch(v -> v != null && !v.isBlank());
        if (hasLocation && !GeographyCatalog.instance().contains(form.getDepartamento(), form.getProvincia(), form.getDistrito()))
            valid = error(context, "distrito", "Seleccione un departamento, provincia y distrito que correspondan entre sí");
        return valid;
    }

    private boolean dueDate(LocalDate date, LocalDate due, ConstraintValidatorContext context) {
        return date == null || due == null || !due.isBefore(date)
                || error(context, "fechaVencimiento", "El vencimiento no puede ser anterior a la fecha del documento");
    }

    private boolean different(Long origin, Long destination, String field, ConstraintValidatorContext context) {
        return origin == null || destination == null || !Objects.equals(origin, destination)
                || error(context, field, "El origen y el destino deben ser diferentes");
    }

    private boolean production(ProduccionForm form, ConstraintValidatorContext context) {
        boolean valid = true;
        if (form.getCantidadBuena() != null && form.getCantidadRechazada() != null
                && (long) form.getCantidadBuena() + form.getCantidadRechazada() <= 0)
            valid = error(context, "cantidadBuena", "Registre al menos una unidad producida o rechazada");
        if (form.getCantidadRechazada() != null && form.getCantidadRechazada() > 0
                && (form.getMotivoRechazo() == null || form.getMotivoRechazo().isBlank()))
            valid = error(context, "motivoRechazo", "Indique el motivo de las unidades rechazadas");
        return valid;
    }

    private BigDecimal line(BigDecimal quantity, BigDecimal price) {
        return quantity == null || price == null ? BigDecimal.ZERO
                : quantity.multiply(price).setScale(2, RoundingMode.HALF_UP);
    }

    private boolean totals(Stream<BigDecimal> lines, ConstraintValidatorContext context) {
        BigDecimal max = new BigDecimal("9999999999.99");
        var amounts = lines.filter(Objects::nonNull).toList();
        if (amounts.stream().anyMatch(amount -> amount.abs().compareTo(max) > 0)
                || amounts.stream().reduce(BigDecimal.ZERO, BigDecimal::add).abs().compareTo(max) > 0)
            return error(context, "detalles", "El importe de una línea o el total supera el máximo permitido de 9 999 999 999.99");
        return true;
    }

    private boolean error(ConstraintValidatorContext context, String field, String message) {
        context.buildConstraintViolationWithTemplate(message).addPropertyNode(field).addConstraintViolation();
        return false;
    }
}
