package com.bulcartech.web.services.dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class DashboardActualizacionService {
    private final JdbcTemplate jdbc;

    // Cada resumen confirma por separado. Un fallo deja sus avisos para el siguiente intento.
    @Transactional(timeout = 45)
    public boolean mensual(LocalDate periodo) {
        return Boolean.TRUE.equals(jdbc.queryForObject("select reportes.actualizar_dashboard_mes(?)", Boolean.class, periodo));
    }

    @Transactional(timeout = 45)
    public boolean financiero() {
        return Boolean.TRUE.equals(jdbc.queryForObject("select reportes.actualizar_dashboard_financiero()", Boolean.class));
    }
}
