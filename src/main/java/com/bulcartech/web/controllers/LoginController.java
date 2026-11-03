package com.bulcartech.web.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import com.bulcartech.web.security.LoginDestinationResolver;


@Controller
public class LoginController {

    private final LoginDestinationResolver destinationResolver;

    public LoginController(LoginDestinationResolver destinationResolver) {
        this.destinationResolver = destinationResolver;
    }

    @GetMapping({"/", "/login"})
    public String mostrarLogin(HttpServletRequest request) {
        // obtener conexto de seguridad
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // validación de cortesía: Si ya está autenticado, lo mandamos directo al
        // dashboard.
        // spring Security llama "anonymousUser" a los visitantes sin loguear.
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:" + destinationResolver.resolve(auth, request.getHeader("User-Agent"));
        }

        return "login";
    }

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping("/inventory/stock")
    public String mostrarInventario(Model model) {
        model.addAttribute("activeModule", "inventory_stock");
        return "redirect:/inventario/stock";
    }
}
