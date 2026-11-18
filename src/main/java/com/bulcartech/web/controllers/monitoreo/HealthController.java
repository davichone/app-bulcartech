package com.bulcartech.web.controllers.monitoreo;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint liviano para monitores externos. No debe depender de servicios,
 * repositorios ni del DataSource, para no despertar la base de datos.
 */
@RestController
public class HealthController {

    @GetMapping("/health")
    public ResponseEntity<String> health(){
        return ResponseEntity.ok("OK");
    }
}
