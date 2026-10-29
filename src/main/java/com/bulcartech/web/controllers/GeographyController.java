package com.bulcartech.web.controllers;

import com.bulcartech.web.validation.GeographyCatalog;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class GeographyController {
    @GetMapping("/js/ubicaciones.json")
    public List<GeographyCatalog.Place> locations() { return GeographyCatalog.instance().places(); }
}
