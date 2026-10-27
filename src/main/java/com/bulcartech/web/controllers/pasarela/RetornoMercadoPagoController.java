package com.bulcartech.web.controllers.pasarela;

import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.bulcartech.web.services.pasarela.MercadoPagoService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class RetornoMercadoPagoController {

    private static final Logger log = LoggerFactory.getLogger(RetornoMercadoPagoController.class);
    private final MercadoPagoService mercadoPago;

    /** El retorno del navegador solo lleva al usuario de vuelta; no confirma el pago. */
    @GetMapping("/api/pagos/retorno")
    public String retornoComprador(@RequestParam(name = "resultado", required = false) String resultado) {
        if ("pagado".equalsIgnoreCase(resultado)) return "redirect:/pagos/pagado";
        if ("error".equalsIgnoreCase(resultado)) return "redirect:/pagos/error";
        return "redirect:/pagos/pendiente";
    }

    @GetMapping("/pagos/pagado")
    public String pagoPagado() {
        return "pagos/pagado";
    }

    @GetMapping("/pagos/pendiente")
    public String pagoPendiente() {
        return "pagos/pendiente";
    }

    @GetMapping("/pagos/error")
    public String pagoError() {
        return "pagos/error";
    }

    @PostMapping("/api/pagos/webhook")
    @ResponseBody
    public ResponseEntity<Void> webhook(
            @RequestParam(name = "data.id", required = false) String dataId,
            @RequestParam(name = "type", required = false) String queryType,
            @RequestParam(name = "topic", required = false) String topic,
            @RequestHeader(name = "x-signature", required = false) String signature,
            @RequestHeader(name = "x-request-id", required = false) String requestId,
            @RequestBody(required = false) Map<String, Object> body) {

        String eventType = queryType != null ? queryType : topic;
        if (eventType == null && body != null && body.get("type") != null)
            eventType = String.valueOf(body.get("type"));
        if (!"payment".equalsIgnoreCase(eventType)) return ResponseEntity.ok().build();

        if (!mercadoPago.validarFirmaWebhook(signature, requestId, dataId))
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        if (dataId == null || dataId.isBlank()) return ResponseEntity.badRequest().build();

        try {
            mercadoPago.procesarNotificacion(dataId);
            return ResponseEntity.ok().build();
        } catch (InventoryBusinessException ex) {
            // Datos válidamente firmados pero incompatibles con una venta se registran y no se reintentan.
            log.warn("Notificación de Mercado Pago no aplicada: {}", ex.getMessage());
            return ResponseEntity.ok().build();
        } catch (RuntimeException ex) {
            log.error("Error procesando notificación de Mercado Pago", ex);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }
}
