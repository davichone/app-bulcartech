package com.bulcartech.web.dto.extraccion;
import jakarta.validation.constraints.*; import org.springframework.format.annotation.DateTimeFormat; import java.math.BigDecimal; import java.time.LocalDate;
public class ExtraccionForm{
 @NotNull private Long canteraId; @NotNull private Long productoId; @NotNull private Long almacenDestinoId; private Long operadorId; private Long maquinaId;
 @NotNull @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) private LocalDate fecha=LocalDate.now(); @NotNull @DecimalMin("0.001") private BigDecimal cantidad; @Size(max=1000) private String observaciones;
 public Long getCanteraId(){return canteraId;} public void setCanteraId(Long v){canteraId=v;} public Long getProductoId(){return productoId;} public void setProductoId(Long v){productoId=v;} public Long getAlmacenDestinoId(){return almacenDestinoId;} public void setAlmacenDestinoId(Long v){almacenDestinoId=v;} public Long getOperadorId(){return operadorId;} public void setOperadorId(Long v){operadorId=v;} public Long getMaquinaId(){return maquinaId;} public void setMaquinaId(Long v){maquinaId=v;} public LocalDate getFecha(){return fecha;} public void setFecha(LocalDate v){fecha=v;} public BigDecimal getCantidad(){return cantidad;} public void setCantidad(BigDecimal v){cantidad=v;} public String getObservaciones(){return observaciones;} public void setObservaciones(String v){observaciones=v;}
}
