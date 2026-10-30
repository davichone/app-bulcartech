package com.bulcartech.web.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.bulcartech.web.security.RoleLandingPath;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.bulcartech.web.services.UserService;
import org.springframework.ui.Model;


@Controller
public class LoginController {

    private UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping({"/", "/login"})
    public String mostrarLogin() {
        // obtener conexto de seguridad
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // validación de cortesía: Si ya está autenticado, lo mandamos directo al
        // dashboard.
        // spring Security llama "anonymousUser" a los visitantes sin loguear.
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            String role = auth.getAuthorities().stream()
                    .map(authority -> authority.getAuthority())
                    .filter(authority -> authority.startsWith("ROLE_"))
                    .map(authority -> authority.substring("ROLE_".length()))
                    .findFirst()
                    .orElse("USER");
            return "redirect:" + RoleLandingPath.forRole(role);
        }

        return "login";
    }

    @GetMapping("/inventory/stock")
    public String mostrarInventario(Model model) {
        model.addAttribute("activeModule", "inventory_stock");
        return "redirect:/inventario/stock";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado(Model model) {
        model.addAttribute("activeModule", "");
        return "acceso-denegado";
    }
}
