package com.bulcartech.web.api.android.produccion.controller;

import com.bulcartech.web.api.android.produccion.dto.AndroidProduccionRequest;
import com.bulcartech.web.api.android.produccion.dto.AndroidProduccionResponse;
import com.bulcartech.web.api.android.produccion.dto.AndroidProduccionCreatedResponse;
import com.bulcartech.web.api.android.produccion.dto.AndroidProduccionPageResponse;
import com.bulcartech.web.api.android.produccion.dto.AndroidProduccionFormOptionsResponse;
import com.bulcartech.web.dto.produccion.ConsumoForm;
import com.bulcartech.web.dto.produccion.ProduccionForm;
import com.bulcartech.web.entities.produccion.ProduccionDetalle;
import com.bulcartech.web.entities.produccion.ProduccionConsumo;
import com.bulcartech.web.entities.produccion.RegistroProduccion;
import com.bulcartech.web.services.produccion.ProduccionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path = "/api/android/v1/produccion/registros", produces = "application/json")
public class AndroidProduccionController {
    private final ProduccionService service;

    public AndroidProduccionController(ProduccionService service) {
        this.service = service;
    }

    @GetMapping("/formulario")
    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'PRODUCTION')")
    public AndroidProduccionFormOptionsResponse formOptions() {
        var almacenes = service.almacenes().stream()
                .map(a -> new AndroidProduccionFormOptionsResponse.AlmacenOption(a.getId(), a.getCodigo(), a.getNombre()))
                .toList();
        var responsables = service.responsables().stream()
                .map(e -> new AndroidProduccionFormOptionsResponse.ResponsableOption(
                        e.getId(), e.getPersona().getNombreMostrado()))
                .toList();
        var terminados = service.terminados().stream().map(this::productoOption).toList();
        var insumos = service.insumos().stream().map(this::productoOption).toList();
        return new AndroidProduccionFormOptionsResponse(almacenes, responsables, terminados, insumos);
    }

    private AndroidProduccionFormOptionsResponse.ProductoOption productoOption(com.bulcartech.web.entities.inventario.Producto p) {
        return new AndroidProduccionFormOptionsResponse.ProductoOption(p.getId(), p.getCodigo(), p.getNombre(),
                p.getUnidadMedida().getNombre());
    }

    @PostMapping(consumes = "application/json")
    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'PRODUCTION')")
    public ResponseEntity<AndroidProduccionCreatedResponse> create(@Valid @RequestBody AndroidProduccionRequest request) {
        ProduccionForm form = new ProduccionForm();
        form.setAlmacenId(request.almacenId());
        form.setResponsableId(request.responsableId());
        form.setFecha(request.fecha());
        form.setHoras(request.horas());
        form.setProductoId(request.productoId());
        form.setCantidadBuena(request.cantidadBuena());
        form.setCantidadRechazada(request.cantidadRechazada());
        form.setMotivoRechazo(request.motivoRechazo());
        form.setObservaciones(request.observaciones());
        form.setConsumos(request.consumos().stream().map(item -> {
            ConsumoForm consumo = new ConsumoForm();
            consumo.setProductoId(item.productoId());
            consumo.setCantidad(item.cantidad());
            return consumo;
        }).toList());
        Long id = service.create(form);
        return ResponseEntity.status(HttpStatus.CREATED).body(new AndroidProduccionCreatedResponse(id, "Producción registrada y stock actualizado"));
    }

    @GetMapping
    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'PRODUCTION')")
    public AndroidProduccionPageResponse list(@RequestParam(defaultValue = "0") int page,
                                              @RequestParam(required = false) Long productoId,
                                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        var data = service.list(Math.max(page, 0), productoId, desde, hasta);
        var registros = data.registros().map(registro -> toResponse(registro, data.detalles().get(registro.getId()), data.consumos()));
        return new AndroidProduccionPageResponse(registros.getContent(), registros.getNumber(), registros.getSize(),
                registros.getTotalElements(), registros.getTotalPages(), data.resumen());
    }

    private AndroidProduccionResponse toResponse(RegistroProduccion r, List<ProduccionDetalle> detalles,
                                                 java.util.Map<Long, List<ProduccionConsumo>> consumos) {
        List<AndroidProduccionResponse.Detalle> ds = (detalles == null ? List.<ProduccionDetalle>of() : detalles).stream().map(d ->
                new AndroidProduccionResponse.Detalle(d.getId(), d.getProducto().getId(), d.getProducto().getNombre(),
                        d.getCantidadBuena(), d.getCantidadRechazada(), d.getMotivoRechazo(),
                        consumos.getOrDefault(d.getId(), List.of()).stream().map(c -> new AndroidProduccionResponse.Consumo(
                                c.getInsumo().getId(), c.getInsumo().getNombre(), c.getCantidadConsumida())).toList())
        ).toList();
        return new AndroidProduccionResponse(r.getId(), r.getFecha(), r.getAlmacen().getId(), r.getHoras(),
                r.getResponsable() == null ? null : r.getResponsable().getId(), r.getObservaciones(), ds);
    }
}
