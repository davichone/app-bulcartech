package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.finanzas.*;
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
@RequestMapping("/finanzas/caja-bancos")
@RequiredArgsConstructor
public class CajaBancoController {

    private final FinanzasService service;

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
    public String movimiento(@Valid @ModelAttribute MovimientoManualForm form, BindingResult errors, RedirectAttributes redirect) {
        if (errors.hasErrors()) return validationError(errors, redirect);
        return execute(() -> service.registrarManual(form), "Movimiento registrado", redirect);
    }

    @PostMapping("/transferencia")
    public String transferencia(@Valid @ModelAttribute TransferenciaFinancieraForm form, BindingResult errors, RedirectAttributes redirect) {
        if (errors.hasErrors()) return validationError(errors, redirect);
        return execute(() -> service.transferir(form), "Transferencia registrada", redirect);
    }

    @PostMapping("/movimientos/{id}/revertir")
    public String revertir(@PathVariable Long id, @Valid @ModelAttribute ReversionMovimientoForm form,
                           BindingResult errors,
                           RedirectAttributes redirect) {
        if (errors.hasErrors()) return validationError(errors, redirect);
        return execute(() -> service.revertirManual(id, form), "Movimiento revertido", redirect);
    }

    private String validationError(BindingResult errors, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", errors.getAllErrors().get(0).getDefaultMessage());
        return "redirect:/finanzas/caja-bancos";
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
