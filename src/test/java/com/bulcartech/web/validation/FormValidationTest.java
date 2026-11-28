package com.bulcartech.web.validation;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.dto.finanzas.*;
import com.bulcartech.web.dto.inventario.*;
import com.bulcartech.web.dto.produccion.ProduccionForm;
import com.bulcartech.web.dto.terceros.PersonaForm;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class FormValidationTest {
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Test void emailRequiresCompletePublicDomainButRemainsOptional() {
        var form = new PersonaForm();
        for (String email : new String[]{"@", "ana", "ana@", "@empresa.com", "ana@empresa", "ana@@empresa.com", "ana..perez@empresa.com", "ana@-empresa.com", "ana@empresa..com", "ana perez@empresa.com", "a".repeat(65)+"@empresa.com"}) {
            form.setEmail(email);
            assertFalse(VALIDATOR.validateProperty(form,"email").isEmpty(), email);
        }
        for (String email : new String[]{"", "ana@empresa.com", "ana.perez+ventas@sub.empresa.com.pe", "ANA@EMPRESA.PE"}) {
            form.setEmail(email);
            assertTrue(VALIDATOR.validateProperty(form,"email").isEmpty(), email);
        }
    }

    @Test void pendingSaleAndExpenseIgnorePaymentFieldsUntilConfirmation() {
        var sale = new VentaForm(); sale.setFormaPago("credito"); sale.setGuardarPendiente(true);
        sale.setFechaVencimiento(sale.getFecha().minusDays(1));
        assertFalse(VALIDATOR.validate(sale).stream().anyMatch(v -> v.getPropertyPath().toString().equals("fechaVencimiento")));
        var expense = new GastoForm(); expense.setFormaPago("credito"); expense.setGuardarPendiente(true);
        expense.setFechaVencimiento(expense.getFecha().minusDays(1));
        assertFalse(VALIDATOR.validate(expense).stream().anyMatch(v -> v.getPropertyPath().toString().equals("fechaVencimiento")));
        expense.setGuardarPendiente(false);
        assertTrue(VALIDATOR.validate(expense).stream().anyMatch(v -> v.getPropertyPath().toString().equals("fechaVencimiento")));
    }

    @Test void monetaryAmountsRejectMoreThanTwoDecimalsAndOverflow() {
        var form = new PagoCuentaPorCobrarForm();
        form.setMonto(new BigDecimal("1.001"));
        assertFalse(VALIDATOR.validateProperty(form, "monto").isEmpty());
        form.setMonto(new BigDecimal("10000000000.00"));
        assertFalse(VALIDATOR.validateProperty(form, "monto").isEmpty());
        form.setMonto(new BigDecimal("1234.56"));
        assertTrue(VALIDATOR.validateProperty(form, "monto").isEmpty());
    }

    @Test void stockQuantitiesRespectThreeDecimalsAndPositiveIdentifiers() {
        var form = new TransferItemForm();
        form.setCantidad(new BigDecimal("1.0001"));
        assertFalse(VALIDATOR.validateProperty(form, "cantidad").isEmpty());
        form.setCantidad(new BigDecimal("0.001"));
        assertTrue(VALIDATOR.validateProperty(form, "cantidad").isEmpty());
        form.setProductoId(-1L);
        assertFalse(VALIDATOR.validateProperty(form, "productoId").isEmpty());
    }

    @Test void operationDatesCannotBeInTheFutureButHistoricalDatesRemainValid() {
        var form = new CompraForm();
        form.setFecha(LocalDate.now().plusDays(1));
        assertFalse(VALIDATOR.validateProperty(form, "fecha").isEmpty());
        form.setFecha(LocalDate.now().minusYears(1));
        assertTrue(VALIDATOR.validateProperty(form, "fecha").isEmpty());
    }

    @Test void productionHoursAreLimitedToOneDay() {
        var form = new ProduccionForm();
        form.setHoras(new BigDecimal("24.01"));
        assertFalse(VALIDATOR.validateProperty(form, "horas").isEmpty());
        form.setHoras(new BigDecimal("8.50"));
        assertTrue(VALIDATOR.validateProperty(form, "horas").isEmpty());
    }

    @Test void dniNeedsEightDigitsAndARealNameButAccentsAndApostrophesAreAccepted() {
        var form = person();
        form.setNumeroDocumento("123");
        assertFalse(VALIDATOR.validate(form).isEmpty());
        form.setNumeroDocumento("12345678");
        form.setNombreCompleto("María D'Ávila");
        assertTrue(VALIDATOR.validate(form).isEmpty());
        form.setNombreCompleto("123456");
        assertFalse(VALIDATOR.validate(form).isEmpty());
    }

    @Test void ceRequiresNineDigitsIncludingLeadingZeros() {
        var form = person();
        form.setTipoDocumento("CE");
        form.setNumeroDocumento("000123456");
        assertTrue(VALIDATOR.validate(form).isEmpty());
        for (String invalidCe : new String[]{"00123456", "0000123456", "A00123456"}) {
            form.setNumeroDocumento(invalidCe);
            assertTrue(VALIDATOR.validate(form).stream()
                    .anyMatch(violation -> violation.getPropertyPath().toString().equals("numeroDocumento")));
        }
    }

    @Test void companyRequiresRucAndBusinessNameButNotAPersonalName() {
        var form = person();
        form.setTipoPersona("JURIDICA");
        assertFalse(VALIDATOR.validate(form).isEmpty());
        form.setTipoDocumento("RUC");
        form.setNumeroDocumento("20123456789");
        form.setRazonSocial("Constructora 123 S.A.C.");
        form.setNombreCompleto(null);
        assertTrue(VALIDATOR.validate(form).isEmpty());
    }

    @Test void creditDueDateCannotPrecedeItsDocumentDate() {
        var form = new VentaForm();
        form.setFormaPago("credito");
        form.setFecha(LocalDate.now().minusDays(20));
        form.setFechaVencimiento(form.getFecha().minusDays(1));
        assertTrue(VALIDATOR.validate(form).stream().anyMatch(v -> v.getPropertyPath().toString().equals("fechaVencimiento")));
    }

    @Test void cashSaleIgnoresAnUnusedCreditDueDate() {
        var form = new VentaForm(); form.setFormaPago("contado");
        form.setFechaVencimiento(form.getFecha().minusDays(1));
        assertFalse(VALIDATOR.validate(form).stream().anyMatch(v -> v.getPropertyPath().toString().equals("fechaVencimiento")));
    }

    @Test void malformedPhonePunctuationIsRejected() {
        var form = person(); form.setTelefono("++51--987654321");
        assertFalse(VALIDATOR.validate(form).isEmpty());
        form.setTelefono("+51 (1) 234-5678");
        assertTrue(VALIDATOR.validate(form).isEmpty());
    }

    @Test void geographyMustBeACompleteAndConsistentTuple() {
        var form = person(); form.setDepartamento("Lima"); form.setProvincia("Arequipa"); form.setDistrito("Miraflores");
        assertFalse(VALIDATOR.validate(form).isEmpty());
        form.setProvincia("Lima");
        assertTrue(VALIDATOR.validate(form).isEmpty());
        form.setDistrito(null);
        assertFalse(VALIDATOR.validate(form).isEmpty());
    }

    @Test void receiptNumberRejectsLettersAndClientCodeRejectsSpaces() {
        var sale = new VentaForm(); sale.setNumeroDocumento("abc");
        assertFalse(VALIDATOR.validateProperty(sale,"numeroDocumento").isEmpty());
        var client = new com.bulcartech.web.dto.terceros.ClienteForm(); client.setCodigoCliente("CLI con espacios");
        assertFalse(VALIDATOR.validateProperty(client,"codigoCliente").isEmpty());
    }

    @Test void consumptionCannotUsePrecisionThatStockCannotStore() {
        var form = new com.bulcartech.web.dto.produccion.ConsumoForm(); form.setCantidad(new BigDecimal("0.0001"));
        assertFalse(VALIDATOR.validateProperty(form,"cantidad").isEmpty());
    }

    @Test void transfersRejectTheSameOriginAndDestination() {
        var form = new TransferenciaFinancieraForm();
        form.setCuentaOrigenId(1L); form.setCuentaDestinoId(1L);
        assertTrue(VALIDATOR.validate(form).stream().anyMatch(v -> v.getPropertyPath().toString().equals("cuentaDestinoId")));
    }

    @Test void optionalPhoneAllowsInternationalNumbersButRejectsText() {
        var form = person(); form.setTelefono("+51 987 654 321");
        assertTrue(VALIDATOR.validate(form).isEmpty());
        form.setTelefono("llámame");
        assertFalse(VALIDATOR.validate(form).isEmpty());
    }

    @Test void orderTotalCannotOverflowTheDatabaseEvenWhenIndividualFieldsFit() {
        var form = new VentaForm();
        var item = new VentaItemForm(); item.setProductoId(1L);
        item.setCantidad(new BigDecimal("999999999.999"));
        item.setPrecioFinalUnitario(new BigDecimal("99999999.99"));
        form.setDetalles(java.util.List.of(item));
        assertTrue(VALIDATOR.validate(form).stream().anyMatch(v -> v.getPropertyPath().toString().equals("detalles")));
    }

    private PersonaForm person() {
        var form = new PersonaForm(); form.setTipoDocumento("DNI");
        form.setNumeroDocumento("12345678"); form.setNombreCompleto("Ana Pérez");
        return form;
    }
}
