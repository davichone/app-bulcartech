package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.terceros.ClienteForm;
import com.bulcartech.web.services.terceros.BusinessRuleException;
import com.bulcartech.web.services.terceros.ClienteService;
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
@RequestMapping("/clientes")
@RequiredArgsConstructor

public class ClienteController {
    private final ClienteService clienteService;

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String search, Model model) {
        prepareList(model, search);
        return "clientes/list";
    }

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping("/{id}/editar")
    public String edit(@PathVariable Long id, Model model) {
        prepareList(model, "");
        model.addAttribute("form", clienteService.getForm(id));
        model.addAttribute("openCreateModal", true);
        return "clientes/list";
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("form") ClienteForm form,
                       BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return showErrors(form, model);
        }
        try {
            clienteService.save(form);
        } catch (BusinessRuleException exception) {
            result.reject("business", exception.getMessage());
            return showErrors(form, model);
        }
        redirect.addFlashAttribute("success", "Cliente guardado correctamente");
        return "redirect:/clientes";
    }

    private void prepareList(Model model, String search) {
        model.addAttribute("clientes", clienteService.search(search));
        model.addAttribute("search", search);
        model.addAttribute("activeModule", "terceros_clientes");
        if (!model.containsAttribute("form")) model.addAttribute("form", new ClienteForm());
    }

    private String showErrors(ClienteForm form, Model model) {
        prepareList(model, "");
        model.addAttribute("openCreateModal", true);
        return "clientes/list";
    }
}
