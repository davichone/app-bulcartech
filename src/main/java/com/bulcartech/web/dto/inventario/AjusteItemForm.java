package com.bulcartech.web.dto.inventario;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class AjusteItemForm {
    @NotNull private Long productoId;
    @NotBlank private String naturaleza;
    @NotNull @DecimalMin("0.001") private BigDecimal cantidad;
    public Long getProductoId(){return productoId;} public void setProductoId(Long v){productoId=v;}
    public String getNaturaleza(){return naturaleza;} public void setNaturaleza(String v){naturaleza=v;}
    public BigDecimal getCantidad(){return cantidad;} public void setCantidad(BigDecimal v){cantidad=v;}
}
