package com.bulcartech.web.api.android.extraccion.dto;

import com.bulcartech.web.services.extraccion.ExtraccionService;

import java.util.List;

public record AndroidExtraccionPageResponse(List<AndroidExtraccionResponse> registros, int page, int size,
        long totalElements, int totalPages, ExtraccionService.Resumen resumen) { }
