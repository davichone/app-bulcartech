package com.bulcartech.web.dto.inventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;

public class AjusteForm {
    @NotNull private Long almacenId;
    @NotBlank @Size(max=100) private String motivo;
    @Size(max=1000) private String observaciones;
    @Valid @Size(min=1) private List<AjusteItemForm> detalles=new ArrayList<>(List.of(new AjusteItemForm()));
    public Long getAlmacenId(){return almacenId;} public void setAlmacenId(Long v){almacenId=v;}
    public String getMotivo(){return motivo;} public void setMotivo(String v){motivo=v;}
    public String getObservaciones(){return observaciones;} public void setObservaciones(String v){observaciones=v;}
    public List<AjusteItemForm> getDetalles(){return detalles;} public void setDetalles(List<AjusteItemForm> v){detalles=v;}
}
