package com.bulcartech.web.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import com.bulcartech.web.services.UserService;
import org.springframework.ui.Model;
import com.bulcartech.web.security.AccessPolicy;


@Controller
public class LoginController {

    private UserService userService;
    private final AccessPolicy policy;

    public LoginController(UserService userService, AccessPolicy policy) {
        this.userService = userService;
        this.policy = policy;
    }

    @GetMapping({"/", "/login"})
    public String mostrarLogin() {
        // obtener conexto de seguridad
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // validación de cortesía: Si ya está autenticado, lo mandamos directo al
        // dashboard.
        // spring Security llama "anonymousUser" a los visitantes sin loguear.
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:" + policy.home(auth);
        }

        return "login";
    }

    @GetMapping("/inventory/stock")
    public String mostrarInventario(Model model) {
        model.addAttribute("activeModule", "inventory_stock");
        return "redirect:/inventario/stock";
    }
}
