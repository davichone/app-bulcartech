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
        model.addAttribute("accesos", service.accesses(actor));
        model.addAttribute("passwordPolicy", com.bulcartech.web.security.PasswordPolicy.DESCRIPTION);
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

    @PostMapping("/crear")
    public String create(@Valid @ModelAttribute com.bulcartech.web.dto.seguridad.CreateUserForm form,
                         BindingResult errors, Authentication actor, RedirectAttributes redirect) {
        if(errors.hasErrors()) {
            redirect.addFlashAttribute("error",errors.getAllErrors().getFirst().getDefaultMessage());
            redirect.addFlashAttribute("createUsername",form.getUsername());
            redirect.addFlashAttribute("createRoleId",form.getRoleId());
            return "redirect:/administracion/usuarios";
        }
        return execute(() -> service.create(form.getUsername(),form.getRoleId(),form.getPassword(),form.getConfirmation(),actor),
                "Cuenta creada y activa. Entregue la contraseña de forma privada.",redirect);
    }

    @PostMapping("/{id}/estado")
    public String state(@PathVariable Long id, @RequestParam boolean active, Authentication actor, RedirectAttributes redirect) {
        return execute(() -> service.setActive(id,active,actor),active ? "Cuenta activada" : "Cuenta desactivada; sus sesiones se cerrarán",redirect);
    }

    @PostMapping("/{id}/contrasena")
    public String password(@PathVariable Long id, @RequestParam String password, @RequestParam String confirmation,
                           Authentication actor, RedirectAttributes redirect) {
        return execute(() -> service.resetPassword(id,password,confirmation,actor),"Contraseña restablecida; sus sesiones se cerrarán",redirect);
    }

    @PostMapping("/roles/{id}/permisos")
    public String permissions(@PathVariable Long id, @RequestParam(required=false) java.util.List<String> permissions,
                             Authentication actor, RedirectAttributes redirect) {
        return execute(() -> service.saveAccess(id,permissions,actor),"Accesos guardados para todas las cuentas del rol. Deberán iniciar sesión nuevamente.",redirect);
    }

    private String execute(Runnable action, String message, RedirectAttributes redirect) {
        try { action.run(); redirect.addFlashAttribute("success",message); }
        catch(InventoryBusinessException exception) { redirect.addFlashAttribute("error",exception.getMessage()); }
        catch(org.springframework.dao.DataIntegrityViolationException exception) {
            redirect.addFlashAttribute("error","No se pudo guardar. Compruebe si la cuenta ya existe y vuelva a intentarlo.");
        }
        return "redirect:/administracion/usuarios";
    }
}
