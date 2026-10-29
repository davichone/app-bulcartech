package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.services.comercial.DevolucionVentaService;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/ventas/devoluciones")
@RequiredArgsConstructor
public class DevolucionVentaController {
    private final DevolucionVentaService service;
    private final FinanzasService finanzas;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model m) {
        prepare(m, page);
        return "ventas/devoluciones";
    }

    @GetMapping("/nueva")
    public String nueva(@RequestParam Long ventaId, Model m, RedirectAttributes r) {
        try {
            prepare(m, 0);
            var venta = service.venta(ventaId);
            var lines = service.lineas(ventaId);
            if (lines.isEmpty()) throw new InventoryBusinessException("La venta ya fue devuelta completamente");
            DevolucionVentaForm form = new DevolucionVentaForm();
            form.setVentaId(ventaId);
            form.setDetalles(lines.stream().map(x -> {
                DevolucionVentaItemForm i = new DevolucionVentaItemForm();
                i.setVentaDetalleId(x.detalle().getId());
                return i;
            }).toList());
            m.addAttribute("form", form);
            m.addAttribute("ventaSeleccionada", venta);
            m.addAttribute("lineas", lines);
            m.addAttribute("openModal", true);
            return "ventas/devoluciones";
        } catch (InventoryBusinessException e) {
            r.addFlashAttribute("error", e.getMessage());
            return "redirect:/ventas";
        }
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute DevolucionVentaForm form, BindingResult errors, RedirectAttributes r) {
        if (errors.hasErrors()) {
            r.addFlashAttribute("error", errors.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/ventas/devoluciones";
        }
        try {
            service.create(form);
            r.addFlashAttribute("success", "Devolución registrada correctamente");
        } catch (InventoryBusinessException e) {
            r.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ventas/devoluciones";
    }

    private void prepare(Model m, int p) {
        var d = service.list(p);
        m.addAttribute("devoluciones", d.devoluciones());
        m.addAttribute("detalles", d.detalles());
        m.addAttribute("cuentasFinancieras", finanzas.cuentasActivas());
        m.addAttribute("activeModule", "sales_returns");
    }
}
