package com.bulcartech.web.services.pasarela;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.resources.preference.Preference;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class MercadoPagoService {

    public String crearLinkDePago(String titulo, BigDecimal precio, int cantidad) {
        try {

            PreferenceItemRequest itemRequest = PreferenceItemRequest.builder()
                    .title(titulo)
                    .quantity(cantidad)
                    .unitPrice(precio)
                    .currencyId("PEN")
                    .build();

            List<PreferenceItemRequest> items = new ArrayList<>();
            items.add(itemRequest);

            PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                    .success("https://tu-dominio-o-ngrok.com/api/pagos/exito")
                    .pending("https://tu-dominio-o-ngrok.com/api/pagos/pending")
                    .failure("https://tu-dominio-o-ngrok.com/api/pagos/failure")
                    .build();

            PreferenceRequest preferenceRequest = PreferenceRequest.builder()
                    .items(items)
                    .backUrls(backUrls)
                    .autoReturn("approved")
                    .build();

            PreferenceClient client = new PreferenceClient();
            Preference preference = client.create(preferenceRequest);

            // Retorna la URL directa para que se la envíes al cliente (Sandbox)
            return preference.getSandboxInitPoint();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}