package com.bulcartech.web.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    public String mostrarLogin(@RequestParam(name = "error", required = false) String error,
                               @RequestParam(name = "blocked", required = false) String blocked,
                               Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();




        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:" + policy.home(auth);
        }

        model.addAttribute("loginFailed", error != null);
        model.addAttribute("loginBlocked", blocked != null);
        return "login";
    }

    @GetMapping("/inventory/stock")
    public String mostrarInventario(Model model) {
        model.addAttribute("activeModule", "inventory_stock");
        return "redirect:/inventario/stock";
    }
}
