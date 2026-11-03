package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.finanzas.*;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/finanzas/caja-bancos")
@RequiredArgsConstructor
public class CajaBancoController {

    private final FinanzasService service;

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping
    public String list(@ModelAttribute("filtro") CajaBancoFiltro filtro,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        var data = service.cajaBancos(filtro, page);
        model.addAttribute("movimientos", data.movimientos());
        model.addAttribute("totalIngresos", data.totalIngresos());
        model.addAttribute("totalEgresos", data.totalEgresos());
        model.addAttribute("cuentas", service.cuentasActivas());
        model.addAttribute("almacenes", service.almacenesActivos());
        model.addAttribute("activeModule", "finanzas_cash");
        return "finanzas/caja-bancos";
    }

    @PostMapping("/movimiento")
    public String movimiento(@ModelAttribute MovimientoManualForm form, RedirectAttributes redirect) {
        return execute(() -> service.registrarManual(form), "Movimiento registrado", redirect);
    }

    @PostMapping("/transferencia")
    public String transferencia(@ModelAttribute TransferenciaFinancieraForm form, RedirectAttributes redirect) {
        return execute(() -> service.transferir(form), "Transferencia registrada", redirect);
    }

    @PostMapping("/movimientos/{id}/revertir")
    public String revertir(@PathVariable Long id, @ModelAttribute ReversionMovimientoForm form,
                           RedirectAttributes redirect) {
        return execute(() -> service.revertirManual(id, form), "Movimiento revertido", redirect);
    }

    private String execute(Runnable action, String message, RedirectAttributes redirect) {
        try {
            action.run();
            redirect.addFlashAttribute("success", message);
        } catch (InventoryBusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/finanzas/caja-bancos";
    }
}
