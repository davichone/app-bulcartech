package com.bulcartech.web.config;

import com.bulcartech.web.entities.finanzas.CuentaFinanciera;
import com.bulcartech.web.repositories.CuentaFinancieraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;


@Component
@RequiredArgsConstructor
public class MercadoPagoAccountInitializer implements ApplicationRunner {

    private final CuentaFinancieraRepository accounts;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (accounts.findFirstByNombreIgnoreCaseAndBancoIgnoreCaseAndMonedaIgnoreCase(
                "Mercado Pago", "Mercado Pago", "PEN").isPresent()) return;

        CuentaFinanciera account = new CuentaFinanciera();

        account.setTipo("banco");
        account.setNombre("Mercado Pago");
        account.setBanco("Mercado Pago");
        account.setMoneda("PEN");
        account.setSaldoActual(BigDecimal.ZERO);
        account.setActivo(true);
        accounts.save(account);
    }
}
