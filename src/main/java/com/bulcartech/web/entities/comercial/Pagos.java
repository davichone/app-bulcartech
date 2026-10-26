package com.bulcartech.web.entities.comercial;

import jakarta.persistence.*;
import lombok.Data;


/**
 * El campo "pagos.monto" se repite desde "ventas.total"  para verificar:
 *  if(venta.total == pagos.monto)
 *  entonces continua el flujo
 */
@Entity
@Table(name ="pagos", schema = "comercial")
@Data
public class Pagos {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ventas", nullable = false)
    private Venta venta;

    @Column(name ="payment_id", nullable = false)
    private String payment_id;

    @Column(name = " order_id", nullable = false)
    private String order_id;

    @Column(name = "status_mp", nullable = false)
    private String status_mp;

    @Column(name = "createAt", nullable = false)
    private String createAt;

    @Column(name = "medio_de_pago", nullable = false)
    private String medioDePago;

    @Column(name = "monto", nullable = false)
    private String monto;

}
