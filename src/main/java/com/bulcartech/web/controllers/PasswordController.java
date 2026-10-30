package com.bulcartech.web.controllers;

import com.bulcartech.web.security.PasswordPolicy;
import com.bulcartech.web.services.PasswordManagementService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/cuenta/contrasena")
public class PasswordController {
    private final PasswordManagementService service;
    public PasswordController(PasswordManagementService service) { this.service=service; }
    @GetMapping public String form(Model model) {
        model.addAttribute("passwordPolicy", PasswordPolicy.DESCRIPTION);
        return "seguridad/contrasena";
    }
    @PostMapping public String change(@RequestParam String currentPassword, @RequestParam String newPassword,
            @RequestParam String confirmation, Authentication actor, Model model,
            HttpServletRequest request, HttpServletResponse response) {
        try { service.change(actor,currentPassword,newPassword,confirmation); }
        catch (InventoryBusinessException exception) { model.addAttribute("error",exception.getMessage()); return form(model); }
        new SecurityContextLogoutHandler().logout(request,response,actor);
        return "redirect:/login?passwordChanged";
    }
}
