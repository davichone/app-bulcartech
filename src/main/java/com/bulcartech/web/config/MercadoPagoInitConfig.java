package com.bulcartech.web.config;

import com.mercadopago.MercadoPagoConfig;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MercadoPagoInitConfig {

    @Value("${mercadopago.access-token}")
    private String accessToken;

    //  execute metodo de forma automatica, despues de que el contenedor
    // de spring cree el bean y inyectado las dependencias.
    @PostConstruct
    public void init() {
        // inicializar SDK con el token
        MercadoPagoConfig.setAccessToken(accessToken);
    }
}

