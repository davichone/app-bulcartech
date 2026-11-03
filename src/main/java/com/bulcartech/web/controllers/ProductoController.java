package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.inventario.ProductoForm;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.bulcartech.web.services.inventario.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/inventario/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String search, Model model) {
        prepareList(model, search);
        return "inventario/productos";
    }

    @PreAuthorize("@viewAccessPolicy.canAccess(authentication, 'ADMIN')")
    @GetMapping("/{id}/editar")
    public String edit(@PathVariable Long id, Model model) {
        prepareList(model, "");
        model.addAttribute("form", productoService.getForm(id));
        model.addAttribute("openProductModal", true);
        return "inventario/productos";
    }

    @PostMapping("/guardar")
    public String save(@Valid @ModelAttribute("form") ProductoForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                productoService.save(form);
                redirect.addFlashAttribute("success", "Producto guardado correctamente");
                return "redirect:/inventario/productos";
            } catch (InventoryBusinessException exception) {
                result.reject("business", exception.getMessage());
            }
        }
        prepareList(model, "");
        model.addAttribute("openProductModal", true);
        return "inventario/productos";
    }

    private void prepareList(Model model, String search) {
        model.addAttribute("productos", productoService.search(search));
        model.addAttribute("categorias", productoService.categories());
        model.addAttribute("unidades", productoService.units());
        model.addAttribute("search", search);
        model.addAttribute("activeModule", "inventory_products");
        if (!model.containsAttribute("form")) model.addAttribute("form", new ProductoForm());
    }
}
