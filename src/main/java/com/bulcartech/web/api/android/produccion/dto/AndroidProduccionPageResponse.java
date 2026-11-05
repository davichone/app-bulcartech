package com.bulcartech.web.api.android.produccion.dto;

import com.bulcartech.web.services.produccion.ProduccionService;
import java.util.List;

public record AndroidProduccionPageResponse(List<AndroidProduccionResponse> registros, int page, int size,
        long totalElements, int totalPages, ProduccionService.Resumen resumen) { }
