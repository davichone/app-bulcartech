package com.bulcartech.web.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.bulcartech.web.services.UserService;
import com.bulcartech.web.security.ClientAddressResolver;
import com.bulcartech.web.security.LoginAttemptService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import com.bulcartech.web.security.AccessPolicy;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Controller
public class LoginController {
    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    private UserService userService;
    private final AccessPolicy policy;
    private final LoginAttemptService attempts;
    private final ClientAddressResolver addresses;

    @Autowired
    public LoginController(UserService userService, AccessPolicy policy, LoginAttemptService attempts,
                           ClientAddressResolver addresses) {
        this.userService = userService;
        this.policy = policy;
        this.attempts = attempts;
        this.addresses = addresses;
    }

    public LoginController(UserService userService, AccessPolicy policy) {
        this(userService, policy, null, null);
    }

    @GetMapping({"/", "/login"})
    public String mostrarLogin(@RequestParam(name = "loginOutcome", required = false) String loginOutcome,
                               Model model, HttpServletRequest request) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();




        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:" + policy.home(auth);
        }

        model.addAttribute("loginFailed", "failed".equals(loginOutcome));
        model.addAttribute("loginBlocked", "blocked".equals(loginOutcome));
        if ("failed".equals(loginOutcome) && attempts != null) {
            try {
                model.addAttribute("remainingAttempts", attempts.getRemainingAttempts(addresses.resolve(request)));
            } catch (RuntimeException failure) {
                log.warn("No se pudo consultar cuántos intentos de inicio de sesión quedan", failure);
            }
        }
        return "login";
    }

    @GetMapping("/inventory/stock")
    public String mostrarInventario(Model model) {
        model.addAttribute("activeModule", "inventory_stock");
        return "redirect:/inventario/stock";
    }
}
