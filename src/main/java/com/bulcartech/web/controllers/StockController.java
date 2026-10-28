package com.bulcartech.web.controllers;

import com.bulcartech.web.services.inventario.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @GetMapping("/inventario/stock")
    public String stock(@RequestParam(defaultValue = "") String search, Model model) {
        model.addAttribute("almacenes", stockService.activeWarehouses());
        model.addAttribute("filas", stockService.consolidatedStock(search));
        model.addAttribute("search", search);
        model.addAttribute("activeModule", "inventory_stock");
        return "inventario/stock";
    }
}
