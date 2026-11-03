package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.services.comercial.DevolucionCompraService;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/compras/devoluciones")
@RequiredArgsConstructor

public class DevolucionCompraController {
    private final DevolucionCompraService service;
    private final FinanzasService finanzas;


    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model m) {
        prepare(m, page);
        return "compras/devoluciones";
    }

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping("/nueva")
    public String nueva(@RequestParam Long compraId, Model m, RedirectAttributes r) {
        try {
            prepare(m, 0);
            var compra = service.compra(compraId);
            var lines = service.lineas(compraId);
            if (lines.isEmpty()) throw new InventoryBusinessException("La compra ya fue devuelta completamente");
            DevolucionCompraForm form = new DevolucionCompraForm();
            form.setCompraId(compraId);
            form.setDetalles(lines.stream().map(x -> {
                DevolucionCompraItemForm i = new DevolucionCompraItemForm();
                i.setCompraDetalleId(x.detalle().getId());
                return i;
            }).toList());
            m.addAttribute("form", form);
            m.addAttribute("compraSeleccionada", compra);
            m.addAttribute("lineas", lines);
            m.addAttribute("openModal", true);
            return "compras/devoluciones";
        } catch (InventoryBusinessException e) {
            r.addFlashAttribute("error", e.getMessage());
            return "redirect:/compras";
        }
    }

    @PostMapping("/guardar")
    public String save(@ModelAttribute DevolucionCompraForm form, RedirectAttributes r) {
        try {
            service.create(form);
            r.addFlashAttribute("success", "Devolución de compra registrada correctamente");
        } catch (InventoryBusinessException e) {
            r.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/compras/devoluciones";
    }

    //preparar datos para la vista
    private void prepare(Model m, int p) {
        var d = service.list(p);
        m.addAttribute("devoluciones", d.devoluciones());
        m.addAttribute("detalles", d.detalles());
        m.addAttribute("cuentasFinancieras", finanzas.cuentasActivas());
        m.addAttribute("activeModule", "purchases");
    }
}
