package com.bulcartech.web.controllers;

import com.bulcartech.web.services.inventario.KardexService;
import com.bulcartech.web.services.inventario.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class KardexController {
    private final KardexService kardexService;
    private final StockService stockService;

    public KardexController(KardexService kardexService, StockService stockService) {
        this.kardexService = kardexService;
        this.stockService = stockService;
    }

    @GetMapping("/inventario/kardex")
    public String kardex(@RequestParam(defaultValue = "") String search,
                         @RequestParam(required = false) Long almacenId,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        model.addAttribute("movimientos", kardexService.search(search, almacenId, page));
        model.addAttribute("almacenes", stockService.activeWarehouses());
        model.addAttribute("search", search);
        model.addAttribute("almacenId", almacenId);
        model.addAttribute("activeModule", "inventory_kardex");
        return "inventario/kardex";
    }
}
