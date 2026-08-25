package com.bulcartech.web.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bulcartech.web.services.UserService;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    private UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping({ "/", "/login" })
    public String mostrarLogin() {
        // Obtenemos el contexto de seguridad para saber si el usuario ya inició sesión
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Validación de cortesía: Si ya está autenticado, lo mandamos directo al
        // dashboard.
        // Spring Security llama "anonymousUser" a los visitantes sin loguear.
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/dashboard";
        }

        return "login"; // Renderiza tu archivo login.html
    }

    @GetMapping("/inventory/stock")
    public String mostrarInventario(Model model) {
        // Le dice al menú: "Apaga el botón de Dashboard y resalta el de Inventario"
        model.addAttribute("activeModule", "inventory_stock");
        return "redirect:/inventario/stock";
    }
}
