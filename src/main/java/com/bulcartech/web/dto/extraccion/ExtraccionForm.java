package com.bulcartech.web.dto.extraccion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExtraccionForm {
    @NotNull
    private Long canteraId;
    @NotNull
    private Long almacenDestinoId;
    private Long operadorId;
    private Long maquinaId;
    @NotNull
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha = LocalDate.now();
    @Size(max = 1000)
    private String observaciones;
    @NotEmpty(message = "Agrega al menos un producto")
    @Valid
    private List<ExtraccionDetalleForm> detalles = new ArrayList<>(List.of(new ExtraccionDetalleForm()));

    public Long getCanteraId() { return canteraId; }
    public void setCanteraId(Long canteraId) { this.canteraId = canteraId; }
    public Long getAlmacenDestinoId() { return almacenDestinoId; }
    public void setAlmacenDestinoId(Long almacenDestinoId) { this.almacenDestinoId = almacenDestinoId; }
    public Long getOperadorId() { return operadorId; }
    public void setOperadorId(Long operadorId) { this.operadorId = operadorId; }
    public Long getMaquinaId() { return maquinaId; }
    public void setMaquinaId(Long maquinaId) { this.maquinaId = maquinaId; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public List<ExtraccionDetalleForm> getDetalles() { return detalles; }
    public void setDetalles(List<ExtraccionDetalleForm> detalles) { this.detalles = detalles; }
}
