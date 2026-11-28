package com.bulcartech.web.controllers;

import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.services.comercial.VentaService;
import com.bulcartech.web.services.comercial.DevolucionVentaService;
import com.bulcartech.web.services.finanzas.FinanzasService;
import com.bulcartech.web.services.inventario.InventoryBusinessException;
import com.bulcartech.web.services.pasarela.MercadoPagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.time.LocalDate;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.format.annotation.DateTimeFormat;

@Controller
@RequestMapping("/ventas")
@RequiredArgsConstructor
public class VentaController {
    private final VentaService service;
    private final FinanzasService finanzas;
    private final DevolucionVentaService devoluciones;
    private final MercadoPagoService mercadoPago;

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(required = false) Long almacenId,
                       @RequestParam(required = false) String tipoVenta,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                       @RequestParam(defaultValue = "false") boolean historial, Model model) {
        prepare(model, historial ? page : 0, almacenId, tipoVenta, desde, hasta, historial);
        return "ventas/list";
    }

    @PostMapping("/guardar")
    public String create(@Valid @ModelAttribute("form") VentaForm form, BindingResult errors,
                         Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                service.create(form);
                redirect.addFlashAttribute("success", form.isGuardarPendiente()
                        ? "Venta guardada como pendiente"
                        : "Venta emitida; stock y finanzas actualizados");
                return "redirect:/ventas";
            } catch (InventoryBusinessException ex) {
                errors.reject("business", ex.getMessage());
            }
        }
        ensureItem(form);
        prepare(model, 0);
        model.addAttribute("openCreateModal", true);
        return "ventas/list";
    }

    @GetMapping("/{id}/editar")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            prepare(model, 0);
            model.addAttribute("editForm", service.formForEdit(id));
            model.addAttribute("editId", id);
            model.addAttribute("openEditModal", true);
            return "ventas/list";
        } catch (InventoryBusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/ventas";
        }
    }

    @PostMapping("/{id}/actualizar")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("editForm") VentaForm form, BindingResult errors,
                         Model model, RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                service.update(id, form);
                redirect.addFlashAttribute("success", "Venta pendiente actualizada");
                return "redirect:/ventas";
            } catch (InventoryBusinessException ex) {
                errors.reject("business", ex.getMessage());
            }
        }
        ensureItem(form);
        prepare(model, 0);
        model.addAttribute("editId", id);
        model.addAttribute("openEditModal", true);
        return "ventas/list";
    }

    @PostMapping("/{id}/anular")
    public String cancel(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            service.cancel(id);
            redirect.addFlashAttribute("success", "Venta anulada");
        } catch (InventoryBusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/ventas";
    }

    @PostMapping("/{id}/anular-confirmada")
    public String cancelConfirmed(@PathVariable Long id, @Valid @ModelAttribute AnulacionConfirmadaForm form,
                                  BindingResult errors,
                                  RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            redirect.addFlashAttribute("error", errors.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/ventas";
        }
        try {
            devoluciones.cancelConfirmed(id, form);
            redirect.addFlashAttribute("success", "Venta anulada; inventario y finanzas fueron revertidos");
        } catch (InventoryBusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/ventas";
    }

    @PostMapping("/{id}/emitir")
    public String issue(@PathVariable Long id, @Valid @ModelAttribute EmisionVentaForm form,
                        BindingResult errors,
                        RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            redirect.addFlashAttribute("error", errors.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/ventas";
        }
        try {
            service.issue(id, form);
            redirect.addFlashAttribute("success", "Venta emitida; stock y finanzas actualizados");
        } catch (InventoryBusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/ventas";
    }

    @GetMapping("/stock-disponible")
    @ResponseBody
    public Map<String, Object> stockDisponible(@RequestParam Long almacenId, @RequestParam Long productoId) {
        return Map.of("disponible", service.stockDisponible(almacenId, productoId));
    }

    @GetMapping(value = {"/{id}/comprobante.pdf", "/{id}/boleta.pdf"}, produces = MediaType.APPLICATION_PDF_VALUE)
    @ResponseBody
    public ResponseEntity<byte[]> descargarComprobante(@PathVariable Long id) throws IOException {
        try {
            byte[] pdf = service.generarComprobantePdf(id);
            String filename = "comprobante-venta-" + id + ".pdf";
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build().toString())
                    .body(pdf);
        } catch (NoSuchElementException exception) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException exception) {
            return ResponseEntity.status(409).build();
        }
    }

    @PostMapping("/{id}/mercadopago/link")
    public String generarLinkMercadoPago(@PathVariable Long id, @RequestParam Long cuentaFinancieraId,
                                         RedirectAttributes redirect) {
        try {
            return "redirect:" + mercadoPago.generarLink(id, cuentaFinancieraId);
        } catch (InventoryBusinessException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/ventas";
        }
    }

    @PostMapping("/{id}/mercadopago/verificar")
    public String verificarPagoMercadoPago(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            if (mercadoPago.verificarPagoDeVenta(id)) {
                redirect.addFlashAttribute("success", "Pago verificado en Mercado Pago y aplicado a la venta.");
            } else {
                redirect.addFlashAttribute("warning", "Mercado Pago todavía no registra un pago aprobado para este enlace.");
            }
        } catch (InventoryBusinessException | IllegalStateException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/ventas";
    }

    private void prepare(Model model, int page) {
        prepare(model, page, null, null, null, null, false);
    }

    private void prepare(Model model, int page, Long almacenId, String tipoVenta,
                         LocalDate desde, LocalDate hasta, boolean historial) {
        var data = service.list(page, almacenId, tipoVenta, desde, hasta);
        model.addAttribute("ventas", data.ventas());
        model.addAttribute("detalles", data.detalles());
        model.addAttribute("pagos", data.pagos());
        model.addAttribute("ventasConIntentoPago", data.ventasConIntentoPago());
        model.addAttribute("clientes", service.clientes());
        model.addAttribute("almacenes", service.almacenes());
        model.addAttribute("vendedores", service.vendedores());
        model.addAttribute("productos", service.productosVendibles());
        model.addAttribute("cuentasFinancieras", finanzas.cuentasActivas());
        model.addAttribute("activeModule", historial ? "sales_history" : "sales_recent");
        model.addAttribute("almacenId", almacenId);
        model.addAttribute("tipoVenta", tipoVenta);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        model.addAttribute("historial", historial);
        if (!model.containsAttribute("form")) model.addAttribute("form", new VentaForm());
    }

    private void ensureItem(VentaForm form) {
        if (form.getDetalles() == null || form.getDetalles().isEmpty())
            form.setDetalles(new ArrayList<>(List.of(new VentaItemForm())));
    }
}
