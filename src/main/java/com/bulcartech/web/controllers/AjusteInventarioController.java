package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.inventario.*;
import com.bulcartech.web.services.inventario.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventario/ajustes")
@RequiredArgsConstructor
public class AjusteInventarioController {
    private final AjusteInventarioService service;
    private final StockService stock;
    private final ProductoService products;


    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        prepare(model, page);
        return "inventario/ajustes";
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("form") AjusteForm form, BindingResult errors, Model model, RedirectAttributes redirect) {

        if (!errors.hasErrors()) try {
            service.create(form);
            redirect.addFlashAttribute("success", "Ajuste aplicado correctamente");
            return "redirect:/inventario/ajustes";
        } catch (InventoryBusinessException e) {
            errors.reject("business", e.getMessage());
        }

        if (form.getDetalles() == null || form.getDetalles().isEmpty())
            form.setDetalles(new java.util.ArrayList<>(java.util.List.of(new AjusteItemForm())));
        prepare(model, 0);
        model.addAttribute("openAdjustmentModal", true);
        return "inventario/ajustes";
    }

    private void prepare(Model model, int page) {
        var data = service.list(page);
        model.addAttribute("ajustes", data.getKey());
        model.addAttribute("detalles", data.getValue());
        model.addAttribute("almacenes", stock.activeWarehouses());
        model.addAttribute("productos", products.activeProducts());
        model.addAttribute("activeModule", "inventory_adjustments");
        if (!model.containsAttribute("form")) model.addAttribute("form", new AjusteForm());
    }
}
