package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.seguridad.RoleAssignmentForm;
import com.bulcartech.web.services.UserRoleManagementService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/administracion/usuarios")
public class UserRoleController {
    private final UserRoleManagementService service;
    public UserRoleController(UserRoleManagementService service) { this.service = service; }

    @GetMapping
    public String list(Authentication actor, Model model) {
        model.addAttribute("usuarios", service.users(actor));
        model.addAttribute("roles", service.roles(actor));
        model.addAttribute("activeModule", "security_users");
        return "seguridad/usuarios";
    }

    @PostMapping("/{id}/rol")
    public String assign(@PathVariable Long id, @Valid @ModelAttribute RoleAssignmentForm form,
                         BindingResult errors, Authentication actor, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            redirect.addFlashAttribute("error", errors.getAllErrors().getFirst().getDefaultMessage());
        } else {
            try {
                service.assign(id, form.getRoleId(), actor);
                redirect.addFlashAttribute("success", "Rol guardado. El usuario deberá iniciar sesión nuevamente si su rol cambió.");
            } catch (InventoryBusinessException exception) { redirect.addFlashAttribute("error", exception.getMessage()); }
        }
        return "redirect:/administracion/usuarios";
    }
}
