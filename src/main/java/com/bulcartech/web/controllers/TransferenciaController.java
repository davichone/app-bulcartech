package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.inventario.TransferForm;
import com.bulcartech.web.dto.inventario.TransferItemForm;
import com.bulcartech.web.services.inventario.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventario/transferencias")
public class TransferenciaController {
    private final TransferenciaService transferService;
    private final StockService stockService;
    private final ProductoService productService;

    public TransferenciaController(TransferenciaService transferService, StockService stockService,
                                   ProductoService productService) {
        this.transferService = transferService;
        this.stockService = stockService;
        this.productService = productService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String estado,
                       @RequestParam(required = false) Long almacenId,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        prepareList(model, estado, almacenId, page);
        return "inventario/transferencias";
    }

    @PostMapping("/guardar")
    public String create(@Valid @ModelAttribute("form") TransferForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                transferService.create(form);
                redirect.addFlashAttribute("success", "Transferencia creada en estado pendiente");
                return "redirect:/inventario/transferencias";
            } catch (InventoryBusinessException exception) {
                result.reject("business", exception.getMessage());
            }
        }
        if (form.getDetalles() == null || form.getDetalles().isEmpty()) {
            form.setDetalles(new java.util.ArrayList<>(java.util.List.of(new TransferItemForm())));
        }
        prepareList(model, "", null, 0);
        model.addAttribute("openTransferModal", true);
        return "inventario/transferencias";
    }

    @PostMapping("/{id}/completar")
    public String complete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            transferService.complete(id);
            redirect.addFlashAttribute("success", "Transferencia completada y stock actualizado");
        } catch (InventoryBusinessException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/inventario/transferencias";
    }

    @PostMapping("/{id}/anular")
    public String cancel(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            transferService.cancel(id);
            redirect.addFlashAttribute("success", "Transferencia anulada");
        } catch (InventoryBusinessException exception) {
            redirect.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/inventario/transferencias";
    }

    private void prepareList(Model model, String status, Long warehouseId, int page) {
        var result = transferService.search(status, warehouseId, page);
        model.addAttribute("transferencias", result.transfers());
        model.addAttribute("detalles", result.details());
        model.addAttribute("almacenes", stockService.activeWarehouses());
        model.addAttribute("productos", productService.activeProducts());
        model.addAttribute("estado", status);
        model.addAttribute("almacenId", warehouseId);
        model.addAttribute("activeModule", "inventory_transfers");
        if (!model.containsAttribute("form")) model.addAttribute("form", new TransferForm());
    }
}
