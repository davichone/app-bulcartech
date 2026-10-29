package com.bulcartech.web.controllers;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class AccessController {
    @RequestMapping("/acceso-denegado")
    public String denied(HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        return "seguridad/acceso-denegado";
    }

    @RequestMapping("/sin-permisos")
    public String unassigned() { return "seguridad/sin-permisos"; }
}
