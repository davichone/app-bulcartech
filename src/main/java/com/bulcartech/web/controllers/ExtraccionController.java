package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.extraccion.ExtraccionForm;
import com.bulcartech.web.services.extraccion.ExtraccionService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/extraccion/registros")
@RequiredArgsConstructor
public class ExtraccionController {
    private final ExtraccionService service;

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'EXTRACTION')")
    @GetMapping
    public String list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                       @RequestParam(required = false) Long canteraId,
                       @RequestParam(required = false) Long almacenId,
                       @RequestParam(required = false) Long productoId,
                       @RequestParam(defaultValue = "false") boolean historial,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        prepare(model, desde, hasta, canteraId, almacenId, productoId, page, historial);
        return "extraccion/registros";
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("form") ExtraccionForm form, BindingResult errors,
                       Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                service.create(form);
                redirect.addFlashAttribute("success", "Extracción registrada y stock actualizado");
                return "redirect:/extraccion/registros";
            } catch (InventoryBusinessException exception) {
                errors.reject("business", exception.getMessage());
            }
        }
        prepare(model, null, null, null, null, null, 0, false);
        model.addAttribute("openExtractionModal", true);
        return "extraccion/registros";
    }

    private void prepare(Model model, LocalDate desde, LocalDate hasta, Long canteraId, Long almacenId,
                         Long productoId, int page, boolean historial) {
        ExtraccionService.Data data = service.search(desde, hasta, canteraId, almacenId,
                productoId, page, historial);
        model.addAttribute("registros", data.registros());
        model.addAttribute("detallesPorRegistro", data.detalles());
        model.addAttribute("resumen", data.resumen());
        model.addAttribute("canteras", service.canteras());
        model.addAttribute("almacenes", service.almacenes());
        model.addAttribute("productos", service.productos());
        model.addAttribute("operadores", service.operadores());
        model.addAttribute("maquinas", service.maquinas());
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("canteraId", canteraId);
        model.addAttribute("almacenId", almacenId);
        model.addAttribute("productoId", productoId);
        model.addAttribute("historial", historial);
        model.addAttribute("activeModule", "extraction_records");
        if (!model.containsAttribute("form")) model.addAttribute("form", new ExtraccionForm());
    }
}
