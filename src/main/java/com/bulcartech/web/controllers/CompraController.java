package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.services.comercial.CompraService;
import com.bulcartech.web.services.comercial.DevolucionCompraService;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/compras")
@RequiredArgsConstructor
public class CompraController {
    private final CompraService service;
    private final FinanzasService finanzas;
    private final DevolucionCompraService devoluciones;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, @RequestParam(required = false) Long almacenId,
                       @RequestParam(required = false) String tipoProducto, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                       @RequestParam(defaultValue = "false") boolean historial, Model m) {
        prepare(m, historial ? page : 0, almacenId, tipoProducto, desde, hasta, historial);
        return "compras/list";
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("form") CompraForm f, BindingResult e, Model m, RedirectAttributes r) {
        if (!e.hasErrors()) try {
            service.create(f);
            r.addFlashAttribute("success", "Compra registrada como pendiente");
            return "redirect:/compras";
        } catch (InventoryBusinessException x) {
            e.reject("business", x.getMessage());
        }
        if (f.getDetalles() == null || f.getDetalles().isEmpty())
            f.setDetalles(new java.util.ArrayList<>(java.util.List.of(new CompraItemForm())));
        prepare(m, 0);
        m.addAttribute("openPurchaseModal", true);
        return "compras/list";
    }

    @PostMapping("/{id}/recibir")
    public String receive(@PathVariable Long id, @Valid @ModelAttribute RecepcionCompraForm f,
                          BindingResult errors, RedirectAttributes r) {
        if (errors.hasErrors()) {
            r.addFlashAttribute("error", errors.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/compras";
        }
        try {
            service.receive(id, f);
            r.addFlashAttribute("success", "Compra recibida, inventario y finanzas actualizados");
        } catch (InventoryBusinessException e) {
            r.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/compras";
    }

    @PostMapping("/{id}/anular")
    public String cancel(@PathVariable Long id, RedirectAttributes r) {
        try {
            service.cancel(id);
            r.addFlashAttribute("success", "Compra anulada");
        } catch (InventoryBusinessException e) {
            r.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/compras";
    }

    @PostMapping("/{id}/anular-recibida")
    public String cancelReceived(@PathVariable Long id, @Valid @ModelAttribute AnulacionConfirmadaForm f,
                                 BindingResult errors, RedirectAttributes r) {
        if (errors.hasErrors()) {
            r.addFlashAttribute("error", errors.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/compras";
        }
        try {
            devoluciones.cancelReceived(id, f);
            r.addFlashAttribute("success", "Compra anulada; inventario y finanzas fueron revertidos");
        } catch (InventoryBusinessException e) {
            r.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/compras";
    }

    private void prepare(Model m, int page) {
        prepare(m, page, null, null, null, null, false);
    }

    private void prepare(Model m, int page, Long almacenId, String tipoProducto, LocalDate desde, LocalDate hasta, boolean historial) {
        var d = service.list(page, almacenId, tipoProducto, desde, hasta);
        m.addAttribute("compras", d.compras());
        m.addAttribute("detalles", d.detalles());
        m.addAttribute("proveedores", service.proveedores());
        m.addAttribute("almacenes", service.almacenes());
        m.addAttribute("compradores", service.compradores());
        m.addAttribute("productos", service.productos());
        m.addAttribute("cuentasFinancieras", finanzas.cuentasActivas());
        m.addAttribute("activeModule", historial ? "purchases_history" : "purchases_recent");
        m.addAttribute("almacenId", almacenId);
        m.addAttribute("tipoProducto", tipoProducto);
        m.addAttribute("desde", desde);
        m.addAttribute("hasta", hasta);
        m.addAttribute("historial", historial);
        if (!m.containsAttribute("form")) m.addAttribute("form", new CompraForm());
    }
}
