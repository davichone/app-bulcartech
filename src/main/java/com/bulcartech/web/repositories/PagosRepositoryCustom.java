package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.Pagos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface PagosRepositoryCustom {
    Page<Pagos> buscarHistorial(String estado, String texto, LocalDateTime desde,
                                LocalDateTime hastaExclusivo, Pageable pageable);
}
