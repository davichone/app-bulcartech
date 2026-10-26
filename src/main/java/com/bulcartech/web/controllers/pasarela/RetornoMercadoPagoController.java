package com.bulcartech.web.controllers.pasarela;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RetornoMercadoPagoController {

    // private final VentaRepository ventaRepository; // Tu repositorio o servicio

    @GetMapping("/api/pagos/exito")
    public String pagoExitoso(
            @RequestParam(required = false) String payment_id,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String preference_id) {

        System.out.println("Pago exitoso recibido. Estado: " + status + ", ID de Pago: " + payment_id + ", Preference ID: " + preference_id);

        // AQUí ACTUALIZAS TU BASE DE DATOS:
        // Buscas la venta o la orden asociada a ese 'preference_id' (o usando un external_reference)
        // y cambias su estado a "PAGADO" o "APROBADO".
        // Ejemplo: ventaService.actualizarEstado(preference_id, "PAGADO");

        // Rediriges al usuario de vuelta a la vista de ventas de tu intranet
        return "redirect:/ventas";
    }

    @GetMapping("/api/pagos/failure")
    public String pagoFallido() {
        // Opcional: manejar si el pago fue rechazado
        return "redirect:/ventas?error=pago_rechazado";
    }
}