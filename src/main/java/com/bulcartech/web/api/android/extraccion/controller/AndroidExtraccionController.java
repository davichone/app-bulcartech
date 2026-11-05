package com.bulcartech.web.api.android.extraccion.controller;

import com.bulcartech.web.api.android.extraccion.dto.AndroidExtraccionCreatedResponse;
import com.bulcartech.web.api.android.extraccion.dto.AndroidExtraccionFormOptionsResponse;
import com.bulcartech.web.api.android.extraccion.dto.AndroidExtraccionPageResponse;
import com.bulcartech.web.api.android.extraccion.dto.AndroidExtraccionRequest;
import com.bulcartech.web.api.android.extraccion.dto.AndroidExtraccionResponse;
import com.bulcartech.web.dto.extraccion.ExtraccionDetalleForm;
import com.bulcartech.web.dto.extraccion.ExtraccionForm;
import com.bulcartech.web.entities.extraccion.ExtraccionDetalle;
import com.bulcartech.web.entities.extraccion.RegistroExtraccion;
import com.bulcartech.web.services.extraccion.ExtraccionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(path = "/api/android/v1/extraccion/registros", produces = "application/json")
public class AndroidExtraccionController {
    private final ExtraccionService service;

    public AndroidExtraccionController(ExtraccionService service) { this.service = service; }

    @GetMapping("/formulario")
    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'EXTRACTION')")
    public AndroidExtraccionFormOptionsResponse formOptions() {
        var canteras = service.canteras().stream()
                .map(c -> new AndroidExtraccionFormOptionsResponse.CanteraOption(c.getId(), c.getNombre())).toList();
        var almacenes = service.almacenes().stream()
                .map(a -> new AndroidExtraccionFormOptionsResponse.AlmacenOption(a.getId(), a.getCodigo(), a.getNombre())).toList();
        var productos = service.productos().stream()
                .map(p -> new AndroidExtraccionFormOptionsResponse.ProductoOption(p.getId(), p.getCodigo(),
                        p.getNombre(), p.getUnidadMedida().getNombre())).toList();
        var operadores = service.operadores().stream()
                .map(e -> new AndroidExtraccionFormOptionsResponse.OperadorOption(e.getId(), e.getPersona().getNombreMostrado())).toList();
        var maquinas = service.maquinas().stream()
                .map(m -> new AndroidExtraccionFormOptionsResponse.MaquinaOption(m.getId(), m.getCodigo(), m.getTipoMaquina().getNombre())).toList();
        return new AndroidExtraccionFormOptionsResponse(canteras, almacenes, productos, operadores, maquinas);
    }

    @PostMapping(consumes = "application/json")
    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'EXTRACTION')")
    public ResponseEntity<AndroidExtraccionCreatedResponse> create(@Valid @RequestBody AndroidExtraccionRequest request) {
        ExtraccionForm form = new ExtraccionForm();
        form.setCanteraId(request.canteraId());
        form.setAlmacenDestinoId(request.almacenDestinoId());
        form.setOperadorId(request.operadorId());
        form.setMaquinaId(request.maquinaId());
        form.setFecha(request.fecha());
        form.setObservaciones(request.observaciones());
        form.setDetalles(request.detalles().stream().map(item -> {
            ExtraccionDetalleForm detalle = new ExtraccionDetalleForm();
            detalle.setProductoId(item.productoId());
            detalle.setCantidad(item.cantidad());
            return detalle;
        }).toList());
        Long id = service.create(form);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AndroidExtraccionCreatedResponse(id, "Extracción registrada y stock actualizado"));
    }

    @GetMapping
    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'EXTRACTION')")
    public AndroidExtraccionPageResponse list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) Long canteraId,
            @RequestParam(required = false) Long almacenId,
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        var data = service.search(desde, hasta, canteraId, almacenId, productoId, Math.max(page, 0), true);
        var registros = data.registros().map(r -> toResponse(r, data.detalles().get(r.getId())));
        return new AndroidExtraccionPageResponse(registros.getContent(), registros.getNumber(), registros.getSize(),
                registros.getTotalElements(), registros.getTotalPages(), data.resumen());
    }

    private AndroidExtraccionResponse toResponse(RegistroExtraccion r, List<ExtraccionDetalle> detalles) {
        List<AndroidExtraccionResponse.Detalle> ds = (detalles == null ? List.<ExtraccionDetalle>of() : detalles)
                .stream().map(d -> new AndroidExtraccionResponse.Detalle(d.getId(), d.getProducto().getId(),
                        d.getProducto().getNombre(), d.getCantidadExtraida())).toList();
        return new AndroidExtraccionResponse(r.getId(), r.getFecha(), r.getCantera().getId(), r.getCantera().getNombre(),
                r.getAlmacenDestino().getId(), r.getAlmacenDestino().getNombre(),
                r.getOperador() == null ? null : r.getOperador().getId(),
                r.getOperador() == null ? null : r.getOperador().getPersona().getNombreMostrado(),
                r.getMaquina() == null ? null : r.getMaquina().getId(),
                r.getMaquina() == null ? null : r.getMaquina().getCodigo(), r.getObservaciones(), ds);
    }
}
