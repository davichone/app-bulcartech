package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.finanzas.*;
import com.bulcartech.web.services.finanzas.*;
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
@RequestMapping("/finanzas/gastos")
@RequiredArgsConstructor
public class GastoController {
    private final GastoService service;
    private final FinanzasService finanzas;


    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page, Model model) {
        prepare(model, page);
        return "finanzas/gastos";
    }

    @PostMapping("/guardar")
    public String create(@Valid @ModelAttribute("form") GastoForm form, BindingResult errors,
                         Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) try {
            service.create(form);
            redirect.addFlashAttribute("success", form.isGuardarPendiente()
                    ? "Gasto guardado como pendiente" : "Gasto confirmado y finanzas actualizadas");
            return "redirect:/finanzas/gastos";
        } catch (InventoryBusinessException ex) {
            errors.reject("business", ex.getMessage());
        }
        ensureItem(form);
        prepare(model, 0);
        model.addAttribute("openCreateModal", true);
        return "finanzas/gastos";
    }

    @GetMapping("/{id}/editar")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            prepare(model, 0);
            model.addAttribute("editForm", service.formForEdit(id));
            model.addAttribute("editId", id);
            model.addAttribute("openEditModal", true);
            return "finanzas/gastos";
        } catch (InventoryBusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/finanzas/gastos";
        }
    }

    @PostMapping("/{id}/actualizar")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("editForm") GastoForm form,
                         BindingResult errors, Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) try {
            service.update(id, form);
            redirect.addFlashAttribute("success", "Gasto pendiente actualizado");
            return "redirect:/finanzas/gastos";
        } catch (InventoryBusinessException ex) {
            errors.reject("business", ex.getMessage());
        }
        ensureItem(form);
        prepare(model, 0);
        model.addAttribute("editId", id);
        model.addAttribute("openEditModal", true);
        return "finanzas/gastos";
    }

    @PostMapping("/{id}/confirmar")
    public String confirm(@PathVariable Long id, @Valid @ModelAttribute ConfirmacionGastoForm form,
                          BindingResult errors,
                          RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            redirect.addFlashAttribute("error", errors.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/finanzas/gastos";
        }
        return execute(() -> service.confirm(id, form), "Gasto confirmado", redirect);
    }

    @PostMapping("/{id}/anular")
    public String cancel(@PathVariable Long id, RedirectAttributes redirect) {
        return execute(() -> service.cancel(id), "Gasto anulado", redirect);
    }

    private String execute(Runnable action, String message, RedirectAttributes redirect) {
        try {
            action.run();
            redirect.addFlashAttribute("success", message);
        } catch (InventoryBusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/finanzas/gastos";
    }

    private void prepare(Model model, int page) {
        var data = service.list(page);
        model.addAttribute("gastos", data.gastos());
        model.addAttribute("detalles", data.detalles());
        model.addAttribute("categorias", service.categorias());
        model.addAttribute("proveedores", service.proveedores());
        model.addAttribute("almacenes", service.almacenes());
        model.addAttribute("responsables", service.responsables());
        model.addAttribute("cuentasFinancieras", finanzas.cuentasActivas());
        model.addAttribute("activeModule", "finanzas_expenses");
        if (!model.containsAttribute("form")) model.addAttribute("form", new GastoForm());
    }

    private void ensureItem(GastoForm form) {
        if (form.getDetalles() == null || form.getDetalles().isEmpty())
            form.setDetalles(new ArrayList<>(List.of(new GastoItemForm())));
    }
}
