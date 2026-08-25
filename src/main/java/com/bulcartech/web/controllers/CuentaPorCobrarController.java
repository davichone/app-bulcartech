package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.finanzas.PagoCuentaPorCobrarForm;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/finanzas/cuentas-por-cobrar")
public class CuentaPorCobrarController {
    private final FinanzasService service;

    public CuentaPorCobrarController(FinanzasService service) { this.service = service; }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("deudas", service.cuentasPorCobrar(page));
        model.addAttribute("cuentasFinancieras", service.cuentasActivas());
        model.addAttribute("activeModule", "finanzas_receivables");
        return "finanzas/cuentas-por-cobrar";
    }

    @PostMapping("/{id}/cobrar")
    public String cobrar(@PathVariable Long id, @ModelAttribute PagoCuentaPorCobrarForm form,
                         RedirectAttributes redirect) {
        try {
            service.cobrar(id, form);
            redirect.addFlashAttribute("success", "Cobro registrado correctamente");
        } catch (InventoryBusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/finanzas/cuentas-por-cobrar";
    }
}
