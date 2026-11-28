package com.bulcartech.web.services.pasarela;

import com.bulcartech.web.entities.comercial.Venta;
import com.bulcartech.web.repositories.VentaRepository;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.net.MPSearchRequest;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class MercadoPagoService {

    private final PagosService pagosService;
    private final VentaRepository ventas;

    @Value("${mercadopago.base-url:}")
    private String baseUrl;

    @Value("${mercadopago.environment:sandbox}")
    private String environment;

    @Value("${mercadopago.webhook-secret:}")
    private String webhookSecret;

    @Value("${mercadopago.access-token:}")
    private String accessToken;

    public String generarLink(Long ventaId, Long cuentaId) {
        requireConfigured();
        normalizedHttpsBaseUrl();
        if (webhookSecret == null || webhookSecret.isBlank())
            throw new IllegalStateException("Configure MERCADOPAGO_WEBHOOK_SECRET para recibir y verificar los pagos");
        PagosService.Intento intento = pagosService.crearIntento(ventaId, cuentaId);
        if (intento.reutilizado()) return intento.initPoint();

        try {
            Venta venta = ventas.findWithRelationsById(ventaId)
                    .orElseThrow(() -> new InventoryBusinessException("Venta inexistente"));
            String publicBase = normalizedHttpsBaseUrl();
            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success(publicBase + "/api/pagos/retorno?resultado=pagado")
                    .pending(publicBase + "/api/pagos/retorno?resultado=pendiente")
                    .failure(publicBase + "/api/pagos/retorno?resultado=error")
                    .build();
            PreferenceItemRequest item = PreferenceItemRequest.builder()
                    .title("Venta " + venta.getCodigo())
                    .quantity(1)
                    .currencyId("PEN")
                    .unitPrice(venta.getTotal())
                    .build();
            PreferenceRequest request = PreferenceRequest.builder()
                    .items(List.of(item))
                    .externalReference(intento.externalReference())
                    .notificationUrl(publicBase + "/api/pagos/webhook")
                    .backUrls(backUrls)
                    .autoReturn("approved")
                    .build();

            Preference preference = new PreferenceClient().create(request);
            String initPoint = "production".equalsIgnoreCase(environment)
                    ? preference.getInitPoint() : preference.getSandboxInitPoint();
            if (preference.getId() == null || initPoint == null || initPoint.isBlank())
                throw new IllegalStateException("Mercado Pago no devolvió el enlace de Checkout Pro");
            pagosService.guardarPreferencia(intento.id(), preference.getId(), initPoint);
            return initPoint;
        } catch (Exception ex) {
            pagosService.marcarErrorDeCreacion(intento.id());
            if (ex instanceof InventoryBusinessException business) throw business;
            if (ex instanceof MPApiException api) throw errorDeMercadoPago("crear el enlace", api);
            throw new IllegalStateException("No se pudo crear el enlace de Mercado Pago. Inténtelo nuevamente.", ex);
        }
    }

    public boolean verificarPagoDeVenta(Long ventaId) {
        requireConfigured();
        String referencia = pagosService.referenciaDelUltimoCheckout(ventaId);
        var busqueda = MPSearchRequest.builder().limit(50).offset(0)
                .filters(Map.of("external_reference", referencia, "sort", "date_created", "criteria", "desc",
                        "range", "date_created", "begin_date", "NOW-364DAYS", "end_date", "NOW"))
                .build();
        try {
            var resultados = new PaymentClient().search(busqueda).getResults();
            if (resultados == null) return false;
            var aprobados = resultados.stream()
                    .filter(pago -> referencia.equals(pago.getExternalReference()) && "approved".equals(pago.getStatus()))
                    .toList();
            if (aprobados.size() > 1)
                throw new InventoryBusinessException("Hay más de un pago aprobado para este enlace. Revise los cobros en Mercado Pago.");
            if (aprobados.isEmpty()) return false;
            if (!pagosService.procesarPagoVerificado(aprobados.getFirst()))
                throw new InventoryBusinessException("El pago está aprobado en Mercado Pago. La venta requiere revisión.");
            return true;
        } catch (MPApiException ex) {
            throw errorDeMercadoPago("verificar el pago", ex);
        } catch (MPException ex) {
            throw new IllegalStateException("No se pudo consultar Mercado Pago. Inténtelo nuevamente.", ex);
        }
    }

    private IllegalStateException errorDeMercadoPago(String operacion, MPApiException error) {
        int estado = error.getStatusCode();
        String detalle = switch (estado) {
            case 401, 403 -> "Revise el Access Token y el ambiente de la aplicación.";
            default -> "Mercado Pago respondió con HTTP " + estado + ".";
        };
        return new IllegalStateException("No se pudo " + operacion + ". " + detalle, error);
    }

    public void procesarNotificacion(String dataId) {
        requireConfigured();
        long id;
        try {
            id = Long.parseLong(dataId);
        } catch (RuntimeException ex) {
            throw new InventoryBusinessException("El ID de pago de Mercado Pago no es válido");
        }
        try {
            Payment payment = new PaymentClient().get(id);
            pagosService.procesarPagoVerificado(payment);
        } catch (InventoryBusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo consultar el pago en Mercado Pago", ex);
        }
    }

    public boolean validarFirmaWebhook(String signature, String requestId, String dataId) {
        if (webhookSecret == null || webhookSecret.isBlank() || signature == null || signature.isBlank()) return false;
        Map<String, String> values = new TreeMap<>();
        for (String part : signature.split(",")) {
            int separator = part.indexOf('=');
            if (separator <= 0) continue;
            values.put(part.substring(0, separator).trim(), part.substring(separator + 1).trim());
        }
        String ts = values.get("ts"), expected = values.get("v1");
        if (ts == null || expected == null) return false;

        StringBuilder manifest = new StringBuilder();
        if (dataId != null && !dataId.isBlank()) manifest.append("id:").append(dataId.toLowerCase()).append(';');
        if (requestId != null && !requestId.isBlank()) manifest.append("request-id:").append(requestId).append(';');
        manifest.append("ts:").append(ts).append(';');
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String actual = HexFormat.of().formatHex(mac.doFinal(manifest.toString().getBytes(StandardCharsets.UTF_8)));
            return MessageDigest.isEqual(actual.getBytes(StandardCharsets.US_ASCII),
                    expected.toLowerCase().getBytes(StandardCharsets.US_ASCII));
        } catch (Exception ex) {
            return false;
        }
    }

    private void requireConfigured() {
        if (accessToken == null || accessToken.isBlank())
            throw new IllegalStateException("Configure MERCADOPAGO_ACCESS_TOKEN antes de crear o consultar pagos");
    }

    private String normalizedHttpsBaseUrl() {
        if (baseUrl == null || !baseUrl.startsWith("https://"))
            throw new IllegalStateException("Configure MERCADOPAGO_BASE_URL con la URL HTTPS pública de la aplicación");
        return baseUrl.replaceAll("/+$", "");
    }
}
