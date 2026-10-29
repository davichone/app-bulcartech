package com.bulcartech.web.controllers;

import com.bulcartech.web.services.pasarela.PagosService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Map;

@Controller
@RequestMapping("/ventas/pagos-pasarela")
@RequiredArgsConstructor
public class PagosPasarelaController {

    private static final Map<String, String> ESTADOS = Map.ofEntries(
            Map.entry("creando", "Creando enlace"),
            Map.entry("pending", "Pendiente"),
            Map.entry("in_process", "En proceso"),
            Map.entry("approved", "Aprobado"),
            Map.entry("rejected", "Rechazado"),
            Map.entry("cancelled", "Cancelado"),
            Map.entry("refunded", "Reembolsado"),
            Map.entry("charged_back", "Contracargo"),
            Map.entry("error", "Error"),
            Map.entry("unknown", "Desconocido")
    );

    private final PagosService pagosService;

    @GetMapping
    public String historial(@RequestParam(required = false) String estado,
                            @RequestParam(required = false) String texto,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                            @RequestParam(defaultValue = "0") int page,
                            Model model) {
        var pageable = PageRequest.of(Math.max(0, page), 25,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        var resultados = pagosService.buscarHistorial(
                estado,
                texto,
                desde == null ? null : desde.atStartOfDay(),
                hasta == null ? null : hasta.plusDays(1).atStartOfDay(),
                pageable
        );

        model.addAttribute("pagos", resultados);
        model.addAttribute("estado", estado);
        model.addAttribute("texto", texto);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("estados", ESTADOS);
        model.addAttribute("activeModule", "sales_gateway_payments");
        return "ventas/pagos-pasarela";
    }
}
