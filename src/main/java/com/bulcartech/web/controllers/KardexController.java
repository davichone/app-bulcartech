package com.bulcartech.web.controllers;

import com.bulcartech.web.repositories.KardexInventarioRepository;
import com.bulcartech.web.services.inventario.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class KardexController {

    private final KardexInventarioRepository kardexRepository;
    private final StockService stockService;

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping("/inventario/kardex")
    public String kardex(@RequestParam(defaultValue = "") String search,
                         @RequestParam(required = false) Long almacenId,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        int safePage = Math.max(page, 0);
        var pageable = PageRequest.of(safePage, 30,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id")));
        model.addAttribute("movimientos", kardexRepository.search(search.trim(), almacenId, pageable));
        model.addAttribute("almacenes", stockService.activeWarehouses());
        model.addAttribute("search", search);
        model.addAttribute("almacenId", almacenId);
        model.addAttribute("activeModule", "inventory_kardex");
        return "inventario/kardex";
    }
}
