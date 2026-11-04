package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.produccion.*;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.bulcartech.web.services.produccion.ProduccionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/produccion/registros")
@RequiredArgsConstructor
public class ProduccionController {

    private final ProduccionService service;

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'PRODUCTION')")
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, @RequestParam(required = false) Long productoId, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta, @RequestParam(defaultValue = "false") boolean historial, Model m) {
        prepare(m, historial ? page : 0, productoId, desde, hasta, historial);
        return "produccion/registros";
    }

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'PRODUCTION')")
    @GetMapping("/movil")
    public String mobile(Model m) {
        prepareMobile(m);
        return "produccion/movil-registro";
    }

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'PRODUCTION')")
    @GetMapping("/movil/historial")
    public String mobileHistory(@RequestParam(defaultValue = "0") int page, Model m) {
        var data = service.list(page);
        m.addAttribute("registros", data.registros());
        m.addAttribute("detalles", data.detalles());
        m.addAttribute("consumos", data.consumos());
        m.addAttribute("activeMobilePage", "history");
        m.addAttribute("mobileHomeUrl", "/produccion/registros/movil");
        return "produccion/movil-historial";
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("form") ProduccionForm f, BindingResult e, Model m, RedirectAttributes r) {
        if (!e.hasErrors()) try {
            service.create(f);
            r.addFlashAttribute("success", "Producción registrada y stock actualizado");
            return "redirect:/produccion/registros";
        } catch (InventoryBusinessException x) {
            e.reject("business", x.getMessage());
        }
        if (f.getConsumos() == null || f.getConsumos().isEmpty())
            f.setConsumos(new java.util.ArrayList<>(java.util.List.of(new ConsumoForm())));
        prepare(m, 0);
        m.addAttribute("openProductionModal", true);
        return "produccion/registros";
    }

    @PostMapping("/movil/guardar")
    public String saveMobile(@Valid @ModelAttribute("form") ProduccionForm f, BindingResult e,
                             Model m, RedirectAttributes r) {
        if (!e.hasErrors()) try {
            service.create(f);
            r.addFlashAttribute("success", "Producción registrada y stock actualizado");
            return "redirect:/produccion/registros/movil";
        } catch (InventoryBusinessException x) {
            e.reject("business", x.getMessage());
        }
        if (f.getConsumos() == null || f.getConsumos().isEmpty())
            f.setConsumos(new java.util.ArrayList<>(java.util.List.of(new ConsumoForm())));
        prepareMobile(m);
        return "produccion/movil-registro";
    }

    private void prepareMobile(Model m) {
        m.addAttribute("almacenes", service.almacenes());
        m.addAttribute("responsables", service.responsables());
        m.addAttribute("terminados", service.terminados());
        m.addAttribute("insumos", service.insumos());
        m.addAttribute("activeMobilePage", "production");
        m.addAttribute("mobileHomeUrl", "/produccion/registros/movil");
        if (!m.containsAttribute("form")) m.addAttribute("form", new ProduccionForm());
    }

    private void prepare(Model m, int p) {
        prepare(m, p, null, null, null, false);
    }

    private void prepare(Model m, int p, Long productoId, LocalDate desde, LocalDate hasta, boolean historial) {
        var d = service.list(p, productoId, desde, hasta);
        m.addAttribute("registros", d.registros());
        m.addAttribute("detalles", d.detalles());
        m.addAttribute("consumos", d.consumos());
        m.addAttribute("resumen", d.resumen());
        m.addAttribute("almacenes", service.almacenes());
        m.addAttribute("responsables", service.responsables());
        m.addAttribute("terminados", service.terminados());
        m.addAttribute("insumos", service.insumos());
        m.addAttribute("productoId", productoId);
        m.addAttribute("desde", desde);
        m.addAttribute("hasta", hasta);
        m.addAttribute("historial", historial);
        m.addAttribute("activeModule", "production_records");
        if (!m.containsAttribute("form")) m.addAttribute("form", new ProduccionForm());
    }
}
