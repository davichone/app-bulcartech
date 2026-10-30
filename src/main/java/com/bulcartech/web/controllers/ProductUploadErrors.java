package com.bulcartech.web.controllers;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice(assignableTypes=ProductoController.class)
public class ProductUploadErrors {
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String oversized(RedirectAttributes redirect) {
        redirect.addFlashAttribute("error","La fotografía admite como máximo 5 MB. Seleccione una imagen más pequeña.");
        return "redirect:/inventario/productos";
    }
}
