package com.bulcartech.web.controllers;

import com.bulcartech.web.services.dashboard.DashboardService;
import com.bulcartech.web.dto.dashboard.DashboardLectura;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.stream.IntStream;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private static final Locale LOCALE_PE = Locale.forLanguageTag("es-PE");

    public record MesOpcion(int numero, String nombre) {
    }

    private final DashboardService dashboard;


    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping("/dashboard")
    public String mensual(@RequestParam(required = false) Integer anio,
                          @RequestParam(required = false) Integer mes, Model model) {
        YearMonth hoy = YearMonth.now(DashboardService.ZONA);
        int selectedYear = anio == null ? hoy.getYear() : Math.max(2000, Math.min(2100, anio));
        int selectedMonth = mes == null ? hoy.getMonthValue() : Math.max(1, Math.min(12, mes));
        YearMonth periodo = YearMonth.of(selectedYear, selectedMonth);
        DashboardLectura lectura = dashboard.consultar(periodo);
        model.addAttribute("resumen", lectura.resumen());
        model.addAttribute("lectura", lectura);
        model.addAttribute("nombreMes", periodo.getMonth().getDisplayName(TextStyle.FULL, LOCALE_PE));
        model.addAttribute("meses", IntStream.rangeClosed(1, 12)
                .mapToObj(n -> new MesOpcion(n, YearMonth.of(2000, n).getMonth()
                        .getDisplayName(TextStyle.FULL, LOCALE_PE)))
                .toList());
        model.addAttribute("anio", selectedYear);
        model.addAttribute("mes", selectedMonth);
        model.addAttribute("activeModule", "dashboard");
        return "dashboard";
    }
}
