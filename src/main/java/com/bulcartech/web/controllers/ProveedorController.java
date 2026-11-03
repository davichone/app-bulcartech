package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.terceros.ProveedorForm;
import com.bulcartech.web.services.terceros.BusinessRuleException;
import com.bulcartech.web.services.terceros.ProveedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/proveedores")
@RequiredArgsConstructor
public class ProveedorController {

    private final ProveedorService proveedorService;

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String search, Model model) {
        prepareList(model, search);
        return "proveedores/list";
    }

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping("/{id}/editar")
    public String edit(@PathVariable Long id, Model model) {
        prepareList(model, "");
        model.addAttribute("form", proveedorService.getForm(id));
        model.addAttribute("openCreateModal", true);
        return "proveedores/list";
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("form") ProveedorForm form,
                       BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showErrors(form, model);
        }
        try {
            proveedorService.save(form);
        } catch (BusinessRuleException exception) {
            result.reject("business", exception.getMessage());
            return showErrors(form, model);
        }
        redirect.addFlashAttribute("success", "Proveedor guardado correctamente");
        return "redirect:/proveedores";
    }

    private void prepareList(Model model, String search) {
        model.addAttribute("proveedores", proveedorService.search(search));
        model.addAttribute("search", search);
        model.addAttribute("activeModule", "terceros_proveedores");
        if (!model.containsAttribute("form")) model.addAttribute("form", new ProveedorForm());
    }

    private String showErrors(ProveedorForm form, Model model) {
        prepareList(model, "");
        model.addAttribute("openCreateModal", true);
        return "proveedores/list";
    }
}
