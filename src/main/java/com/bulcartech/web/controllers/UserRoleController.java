package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.seguridad.RoleAssignmentForm;
import com.bulcartech.web.dto.seguridad.EditUserForm;
import com.bulcartech.web.services.UserRoleManagementService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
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
        var accounts=service.users(actor);
        model.addAttribute("usuarios", accounts);
        model.addAttribute("totalAccounts", accounts.size());
        model.addAttribute("activeAccounts", accounts.stream().filter(UserRoleManagementService.UserRow::active).count());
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

    @PostMapping("/{id}/editar")
    public String update(@PathVariable Long id, @Valid @ModelAttribute EditUserForm form,
                         BindingResult errors, Authentication actor, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            redirect.addFlashAttribute("error", errors.getFieldErrors().getFirst().getDefaultMessage());
        } else {
            try {
                service.update(id, form.getUsername(), form.getRoleId(), form.getDni(), form.getStaffName(),
                        form.getSexo(), form.getEmail(), actor);
                redirect.addFlashAttribute("success", "Información de la cuenta actualizada.");
            } catch (InventoryBusinessException exception) {
                redirect.addFlashAttribute("error", exception.getMessage());
            } catch (org.springframework.dao.DataIntegrityViolationException exception) {
                redirect.addFlashAttribute("error", "No se pudo guardar. Compruebe que el DNI y el usuario no estén registrados en otra cuenta.");
            }
        }
        return "redirect:/administracion/usuarios";
    }

    @PostMapping("/crear")
    public String create(@Valid @ModelAttribute com.bulcartech.web.dto.seguridad.CreateUserForm form,
                         BindingResult errors, Authentication actor, RedirectAttributes redirect) {
        if (!errors.hasFieldErrors("password") && !new com.bulcartech.web.security.PasswordPolicy().accepts(form.getPassword(),form.getUsername())) {
            errors.rejectValue("password","password.policy","Use mayúscula, minúscula, número y símbolo. Evite claves comunes y el usuario.");
        }
        if (!errors.hasFieldErrors("confirmation") && !java.util.Objects.equals(form.getPassword(),form.getConfirmation()))
            errors.rejectValue("confirmation","password.confirmation","Las contraseñas no coinciden");
        var fieldErrors=new java.util.LinkedHashMap<String,String>();
        errors.getFieldErrors().forEach(error -> fieldErrors.putIfAbsent(error.getField(),error.getDefaultMessage()));
        if (!errors.hasErrors()) {
            try {
                service.create(form.getUsername(), form.getRoleId(), form.getPassword(), form.getConfirmation(),
                        form.getDni(), form.getStaffName(), form.getSexo(), form.getEmail(), actor);
                redirect.addFlashAttribute("success","Cuenta creada y activa. Entregue la contraseña de forma privada.");
                return "redirect:/administracion/usuarios";
            } catch (InventoryBusinessException exception) {
                if ("La cuenta ya existe".equals(exception.getMessage())) {
                    fieldErrors.put("username", "Este usuario ya está en uso.");
                } else {
                    redirect.addFlashAttribute("error", exception.getMessage());
                }
            } catch (org.springframework.dao.DataIntegrityViolationException exception) {
                redirect.addFlashAttribute("error", "No se pudo guardar la cuenta. Compruebe que el DNI y el usuario estén disponibles.");
            }
        }
        if (!fieldErrors.isEmpty()) redirect.addFlashAttribute("createErrors", fieldErrors);
        redirect.addFlashAttribute("createUsername",form.getUsername());
        redirect.addFlashAttribute("createRoleId",form.getRoleId());
        redirect.addFlashAttribute("createDni", form.getDni());
        redirect.addFlashAttribute("createStaffName", form.getStaffName());
        redirect.addFlashAttribute("createSexo", form.getSexo());
        redirect.addFlashAttribute("createEmail", form.getEmail());
        return "redirect:/administracion/usuarios";
    }

    @PostMapping("/personal/consultar")
    @ResponseBody
    public ResponseEntity<?> lookupStaff(@RequestParam String dni, Authentication actor) {
        try {
            return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(service.lookupStaff(dni, actor));
        } catch (InventoryBusinessException exception) {
            return ResponseEntity.badRequest().cacheControl(CacheControl.noStore())
                    .body(java.util.Map.of("mensaje", exception.getMessage()));
        } catch (IllegalStateException | org.springframework.web.client.RestClientException exception) {
            return ResponseEntity.status(503).cacheControl(CacheControl.noStore())
                    .body(java.util.Map.of("mensaje", "No se pudo consultar el DNI. Puede ingresar el nombre manualmente."));
        }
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

    @PostMapping("/{id}/eliminar")
    public String delete(@PathVariable Long id, Authentication actor, RedirectAttributes redirect) {
        try {
            service.delete(id, actor);
            redirect.addFlashAttribute("success", "Cuenta eliminada.");
        } catch (InventoryBusinessException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        } catch (org.springframework.dao.DataIntegrityViolationException exception) {
            redirect.addFlashAttribute("error", "No se puede eliminar porque la cuenta tiene registros asociados. Desactívela para conservar el historial.");
        }
        return "redirect:/administracion/usuarios";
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
