package com.bulcartech.web.services.finanzas;

import com.bulcartech.web.dto.finanzas.*;
import com.bulcartech.web.entities.comercial.Compra;
import com.bulcartech.web.entities.comercial.DevolucionVenta;
import com.bulcartech.web.entities.comercial.DevolucionCompra;
import com.bulcartech.web.entities.comercial.Venta;
import com.bulcartech.web.entities.comercial.Pagos;
import com.bulcartech.web.entities.finanzas.*;
import com.bulcartech.web.entities.general.Almacen;
import com.bulcartech.web.repositories.*;
import com.bulcartech.web.security.CurrentUserService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class FinanzasService {
    public record CajaBancoData(Page<MovimientoCajaBanco> movimientos,
                                BigDecimal totalIngresos, BigDecimal totalEgresos) {
    }

    private final CuentaFinancieraRepository cuentas;
    private final CuentaPorPagarRepository deudas;
    private final CuentaPorCobrarRepository cuentasPorCobrar;
    private final MovimientoCajaBancoRepository movimientos;
    private final AlmacenRepository almacenes;
    private final CurrentUserService currentUser;


    @Transactional(readOnly = true)
    public List<CuentaFinanciera> cuentasActivas() {
        return cuentas.findAllByActivoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Almacen> almacenesActivos() {
        return almacenes.findAllByActivoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public CajaBancoData cajaBancos(CajaBancoFiltro f, int page) {
        String tipo = clean(f.getTipo());
        String texto = clean(f.getTexto());
        texto = texto == null ? "" : texto;
        Page<MovimientoCajaBanco> lista = movimientos.buscar(f.getCuentaId(), f.getAlmacenId(), tipo,
                f.getDesde(), f.getHasta(), texto, PageRequest.of(Math.max(0, page), 25,
                        Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id"))));
        MovimientoCajaBancoRepository.TotalesMovimiento t = movimientos.totales(f.getCuentaId(), f.getAlmacenId(), tipo,
                f.getDesde(), f.getHasta(), texto);
        return new CajaBancoData(lista, t.getTotalIngresos(), t.getTotalEgresos());
    }

    @Transactional(readOnly = true)
    public Page<CuentaPorPagar> cuentasPorPagar(int page) {
        return deudas.findAll(PageRequest.of(Math.max(0, page), 20,
                Sort.by(Sort.Order.asc("estado"), Sort.Order.asc("fechaVencimiento"), Sort.Order.desc("id"))));
    }

    @Transactional
    public Page<CuentaPorCobrar> cuentasPorCobrar(int page) {
        cuentasPorCobrar.markExpired(LocalDate.now());
        return cuentasPorCobrar.findAll(PageRequest.of(Math.max(0, page), 20,
                Sort.by(Sort.Order.asc("estado"), Sort.Order.asc("fechaVencimiento"), Sort.Order.desc("id"))));
    }

    @Transactional
    public void registrarPagoContado(Compra compra, Long cuentaId) {
        registrar(cuentaId, compra.getAlmacenDestino(), "egreso", compra.getTotal(), compra.getFecha(),
                "Pago de compra " + compra.getCodigo(), "comercial.compras", compra.getId(), null, null, null, "PEN");
    }

    @Transactional
    public void registrarVentaContado(Venta venta, Long cuentaId) {
        registrar(cuentaId, venta.getAlmacen(), "ingreso", venta.getTotal(), venta.getFecha(),
                "Cobro de venta " + venta.getCodigo(), "comercial.ventas", venta.getId(),
                null, null, null, "PEN");
    }

    @Transactional
    public void registrarVentaMercadoPago(Venta venta, Pagos pago) {
        registrar(pago.getCuentaFinanciera().getId(), venta.getAlmacen(), "ingreso", pago.getMonto(),
                LocalDate.now(), "Pago Mercado Pago " + pago.getPaymentId() + " · venta " + venta.getCodigo(),
                "comercial.pagos", pago.getId(), null, UUID.randomUUID(), null, "PEN");
    }

    @Transactional
    public void registrarGastoContado(Gasto gasto, Long cuentaId) {
        registrar(cuentaId, gasto.getAlmacen(), "egreso", gasto.getMontoTotal(), gasto.getFecha(),
                "Pago de gasto " + gasto.getCodigo(), "finanzas.gastos", gasto.getId(),
                gasto.getObservaciones(), null, null, "PEN");
    }

    @Transactional
    public void registrarReembolsoVenta(DevolucionVenta devolucion, Long cuentaId, BigDecimal monto) {
        if (monto.signum() <= 0) return;
        registrar(cuentaId, devolucion.getAlmacen(), "egreso", monto, devolucion.getFecha(),
                "Reembolso " + devolucion.getCodigo(), "comercial.devoluciones_venta", devolucion.getId(),
                devolucion.getMotivo(), null, null, "PEN");
    }

    @Transactional
    public void registrarReintegroCompra(DevolucionCompra devolucion, Long cuentaId, BigDecimal monto) {
        if (monto.signum() <= 0) return;
        registrar(cuentaId, devolucion.getAlmacen(), "ingreso", monto, devolucion.getFecha(),
                "Reintegro " + devolucion.getCodigo(), "comercial.devoluciones_compra", devolucion.getId(),
                devolucion.getMotivo(), null, null, "PEN");
    }

    @Transactional
    public void crearCuentaPorCobrar(Venta venta, LocalDate vencimiento) {
        if (vencimiento == null) throw new InventoryBusinessException("Indique la fecha de vencimiento del crédito");
        if (vencimiento.isBefore(venta.getFecha()))
            throw new InventoryBusinessException("El vencimiento no puede ser anterior a la venta");
        if (cuentasPorCobrar.existsByVentaId(venta.getId()))
            throw new InventoryBusinessException("La venta ya tiene una cuenta por cobrar");
        CuentaPorCobrar cuenta = new CuentaPorCobrar();
        cuenta.setVenta(venta);
        cuenta.setMontoTotal(venta.getTotal());
        cuenta.setMontoPagado(BigDecimal.ZERO);
        cuenta.setFechaVencimiento(vencimiento);
        cuenta.setEstado("pendiente");
        cuentasPorCobrar.save(cuenta);
    }

    @Transactional
    public void crearCuentaPorPagar(Compra compra, LocalDate vencimiento) {
        if (vencimiento == null) throw new InventoryBusinessException("Indique la fecha de vencimiento del crédito");
        if (vencimiento.isBefore(compra.getFecha()))
            throw new InventoryBusinessException("El vencimiento no puede ser anterior a la compra");
        CuentaPorPagar deuda = new CuentaPorPagar();
        deuda.setCompra(compra);
        deuda.setProveedor(compra.getProveedor());
        deuda.setMontoTotal(compra.getTotal());
        deuda.setMontoPagado(BigDecimal.ZERO);
        deuda.setFechaVencimiento(vencimiento);
        deuda.setEstado("pendiente");
        deudas.save(deuda);
    }

    @Transactional
    public void crearCuentaPorPagar(Gasto gasto, LocalDate vencimiento) {
        if (gasto.getProveedor() == null)
            throw new InventoryBusinessException("Un gasto a crédito requiere proveedor");
        if (vencimiento == null) throw new InventoryBusinessException("Indique la fecha de vencimiento del crédito");
        if (vencimiento.isBefore(gasto.getFecha()))
            throw new InventoryBusinessException("El vencimiento no puede ser anterior al gasto");
        CuentaPorPagar deuda = new CuentaPorPagar();
        deuda.setGasto(gasto);
        deuda.setProveedor(gasto.getProveedor());
        deuda.setMontoTotal(gasto.getMontoTotal());
        deuda.setMontoPagado(BigDecimal.ZERO);
        deuda.setFechaVencimiento(vencimiento);
        deuda.setEstado("pendiente");
        deudas.save(deuda);
    }

    @Transactional
    public void pagar(Long deudaId, PagoCuentaPorPagarForm form) {
        CuentaPorPagar deuda = deudas.findByIdForUpdate(deudaId)
                .orElseThrow(() -> new InventoryBusinessException("Cuenta por pagar inexistente"));
        if ("pagado".equals(deuda.getEstado())) throw new InventoryBusinessException("La cuenta ya está pagada");
        Almacen almacen = deuda.getCompra() != null ? deuda.getCompra().getAlmacenDestino()
                : deuda.getGasto() != null ? deuda.getGasto().getAlmacen() : null;
        if (almacen == null) throw new InventoryBusinessException("La cuenta no tiene un origen válido");
        positive(form.getMonto(), "Ingrese un monto válido");
        BigDecimal pendiente = deuda.getMontoTotal().subtract(deuda.getMontoPagado());
        if (form.getMonto().compareTo(pendiente) > 0)
            throw new InventoryBusinessException("El abono supera el saldo pendiente de S/ " + pendiente);
        registrar(form.getCuentaFinancieraId(), almacen, "egreso", form.getMonto(),
                form.getFecha(), "Pago a " + deuda.getProveedor().getPersona().getNombreMostrado(),
                "finanzas.cuentas_por_pagar", deuda.getId(), null, null, null, "PEN");
        deuda.setMontoPagado(deuda.getMontoPagado().add(form.getMonto()));
        deuda.setEstado(deuda.getMontoPagado().compareTo(deuda.getMontoTotal()) >= 0 ? "pagado" : "parcial");
        deudas.save(deuda);
    }

    @Transactional
    public void cobrar(Long cuentaPorCobrarId, PagoCuentaPorCobrarForm form) {
        CuentaPorCobrar deuda = cuentasPorCobrar.findByIdForUpdate(cuentaPorCobrarId)
                .orElseThrow(() -> new InventoryBusinessException("Cuenta por cobrar inexistente"));
        if ("pagado".equals(deuda.getEstado()))
            throw new InventoryBusinessException("La cuenta ya está pagada");
        positive(form.getMonto(), "Ingrese un monto válido");
        BigDecimal pendiente = deuda.getMontoTotal().subtract(deuda.getMontoPagado());
        if (form.getMonto().compareTo(pendiente) > 0)
            throw new InventoryBusinessException("El abono supera el saldo pendiente de S/ " + pendiente);
        LocalDate fecha = form.getFecha() == null ? LocalDate.now() : form.getFecha();
        registrar(form.getCuentaFinancieraId(), deuda.getVenta().getAlmacen(), "ingreso", form.getMonto(), fecha,
                "Cobro de " + deuda.getVenta().getCliente().getPersona().getNombreMostrado(),
                "finanzas.cuentas_por_cobrar", deuda.getId(), null, null, null, "PEN");
        deuda.setMontoPagado(deuda.getMontoPagado().add(form.getMonto()));
        deuda.setEstado(deuda.getMontoPagado().compareTo(deuda.getMontoTotal()) >= 0 ? "pagado" : "parcial");
        cuentasPorCobrar.save(deuda);
    }

    @Transactional
    public void registrarManual(MovimientoManualForm form) {
        if (!Set.of("ingreso", "egreso").contains(form.getTipoMovimiento()))
            throw new InventoryBusinessException("Tipo de movimiento inválido");
        String concepto = clean(form.getConcepto());
        if (concepto == null) throw new InventoryBusinessException("Ingrese el concepto del movimiento");
        if (concepto.length() > 200) throw new InventoryBusinessException("El concepto admite hasta 200 caracteres");
        Almacen almacen = almacen(form.getAlmacenId());
        registrar(form.getCuentaFinancieraId(), almacen, form.getTipoMovimiento(), form.getMonto(), form.getFecha(),
                concepto, "finanzas.movimientos_manual", null, clean(form.getObservaciones()), UUID.randomUUID(), null, null);
    }

    @Transactional
    public void transferir(TransferenciaFinancieraForm form) {
        if (form.getCuentaOrigenId() == null || form.getCuentaDestinoId() == null)
            throw new InventoryBusinessException("Seleccione las cuentas de origen y destino");
        if (form.getCuentaOrigenId().equals(form.getCuentaDestinoId()))
            throw new InventoryBusinessException("Las cuentas de origen y destino deben ser diferentes");
        positive(form.getMonto(), "Ingrese un monto válido");
        Almacen almacen = almacen(form.getAlmacenId());
        List<CuentaFinanciera> bloqueadas = cuentas.findAllByIdForUpdate(
                List.of(form.getCuentaOrigenId(), form.getCuentaDestinoId()));
        if (bloqueadas.size() != 2) throw new InventoryBusinessException("Una de las cuentas no existe");
        CuentaFinanciera origen = bloqueadas.stream().filter(x -> x.getId().equals(form.getCuentaOrigenId())).findFirst().orElseThrow();
        CuentaFinanciera destino = bloqueadas.stream().filter(x -> x.getId().equals(form.getCuentaDestinoId())).findFirst().orElseThrow();
        validarCuenta(origen);
        validarCuenta(destino);
        if (!origen.getMoneda().equalsIgnoreCase(destino.getMoneda()))
            throw new InventoryBusinessException("Solo se puede transferir entre cuentas de la misma moneda");
        UUID operacion = UUID.randomUUID();
        LocalDate fecha = form.getFecha() == null ? LocalDate.now() : form.getFecha();
        String obs = clean(form.getObservaciones());
        aplicar(origen, almacen, "egreso", form.getMonto(), fecha,
                "Transferencia a " + destino.getNombre(), "finanzas.transferencias", null, obs, operacion, null);
        aplicar(destino, almacen, "ingreso", form.getMonto(), fecha,
                "Transferencia desde " + origen.getNombre(), "finanzas.transferencias", null, obs, operacion, null);
    }

    @Transactional
    public void revertirManual(Long movimientoId, ReversionMovimientoForm form) {
        MovimientoCajaBanco original = movimientos.findByIdForUpdate(movimientoId)
                .orElseThrow(() -> new InventoryBusinessException("Movimiento inexistente"));
        if (!"finanzas.movimientos_manual".equals(original.getOrigenTabla()))
            throw new InventoryBusinessException("Solo se pueden revertir movimientos manuales desde esta pantalla");
        if (original.getMovimientoReversion() != null || movimientos.existsByMovimientoReversionId(original.getId()))
            throw new InventoryBusinessException("El movimiento ya fue revertido o es una reversión");
        CuentaFinanciera cuenta = cuentas.findByIdForUpdate(original.getCuentaFinanciera().getId())
                .orElseThrow(() -> new InventoryBusinessException("Cuenta financiera inexistente"));
        String tipoContrario = "ingreso".equals(original.getTipoMovimiento()) ? "egreso" : "ingreso";
        aplicar(cuenta, original.getAlmacen(), tipoContrario, original.getMonto(), LocalDate.now(),
                "Reversión: " + original.getConcepto(), "finanzas.reversiones", original.getId(),
                clean(form.getObservaciones()), UUID.randomUUID(), original);
    }

    private void registrar(Long cuentaId, Almacen almacen, String tipo, BigDecimal monto, LocalDate fecha,
                           String concepto, String origenTabla, Long origenId, String observaciones,
                           UUID operacion, MovimientoCajaBanco reversion, String monedaEsperada) {
        if (cuentaId == null) throw new InventoryBusinessException("Seleccione una cuenta financiera");
        CuentaFinanciera cuenta = cuentas.findByIdForUpdate(cuentaId)
                .orElseThrow(() -> new InventoryBusinessException("Cuenta financiera inexistente"));
        if (monedaEsperada != null && !monedaEsperada.equalsIgnoreCase(cuenta.getMoneda()))
            throw new InventoryBusinessException("Seleccione una cuenta en " + monedaEsperada);
        aplicar(cuenta, almacen, tipo, monto, fecha, concepto, origenTabla, origenId, observaciones, operacion, reversion);
    }

    private void aplicar(CuentaFinanciera cuenta, Almacen almacen, String tipo, BigDecimal monto, LocalDate fecha,
                         String concepto, String origenTabla, Long origenId, String observaciones,
                         UUID operacion, MovimientoCajaBanco reversion) {
        validarCuenta(cuenta);
        positive(monto, "El monto debe ser mayor que cero");
        BigDecimal anterior = cuenta.getSaldoActual();
        BigDecimal posterior = "ingreso".equals(tipo) ? anterior.add(monto) : anterior.subtract(monto);
        if (posterior.signum() < 0) throw new InventoryBusinessException("Saldo insuficiente en " + cuenta.getNombre());
        cuenta.setSaldoActual(posterior);
        cuentas.save(cuenta);
        MovimientoCajaBanco m = new MovimientoCajaBanco();
        m.setCuentaFinanciera(cuenta);
        m.setAlmacen(almacen);
        m.setTipoMovimiento(tipo);
        m.setConcepto(concepto);
        m.setMonto(monto);
        m.setFecha(fecha == null ? LocalDate.now() : fecha);
        m.setOrigenTabla(origenTabla);
        m.setOrigenId(origenId);
        m.setRegistradoPor(currentUser.getCurrentUser().orElse(null));
        m.setSaldoAnterior(anterior);
        m.setSaldoPosterior(posterior);
        m.setObservaciones(observaciones);
        m.setOperacionUuid(operacion);
        m.setMovimientoReversion(reversion);
        movimientos.save(m);
    }

    private void validarCuenta(CuentaFinanciera cuenta) {
        if (!Boolean.TRUE.equals(cuenta.getActivo())) throw new InventoryBusinessException("La cuenta está inactiva");
        if (cuenta.getSaldoActual() == null) throw new InventoryBusinessException("La cuenta no tiene saldo inicial");
    }

    private Almacen almacen(Long id) {
        if (id == null) throw new InventoryBusinessException("Seleccione el almacén responsable");
        return almacenes.findById(id).orElseThrow(() -> new InventoryBusinessException("Almacén inexistente"));
    }

    private void positive(BigDecimal value, String message) {
        if (value == null || value.signum() <= 0) throw new InventoryBusinessException(message);
    }

    private String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
