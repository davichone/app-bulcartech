package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.finanzas.PagoCuentaPorPagarForm;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/finanzas/cuentas-por-pagar")
@RequiredArgsConstructor
public class CuentaPorPagarController {
    private final FinanzasService service;


    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("deudas", service.cuentasPorPagar(page));
        model.addAttribute("cuentasFinancieras", service.cuentasActivas());
        model.addAttribute("activeModule", "finanzas_payables");
        return "finanzas/cuentas-por-pagar";
    }

    @PostMapping("/{id}/pagar")
    public String pagar(@PathVariable Long id, @Valid @ModelAttribute PagoCuentaPorPagarForm form,
                        BindingResult errors,
                        RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            redirect.addFlashAttribute("error", errors.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/finanzas/cuentas-por-pagar";
        }
        try {
            service.pagar(id, form);
            redirect.addFlashAttribute("success", "Pago registrado correctamente");
        } catch (InventoryBusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/finanzas/cuentas-por-pagar";
    }
}
