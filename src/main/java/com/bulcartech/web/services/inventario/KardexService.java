package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dao.KardexReadDao;
import com.bulcartech.web.entities.inventario.KardexInventario;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class KardexService {
    private final KardexReadDao kardex;

    public KardexService(KardexReadDao kardex) {
        this.kardex = kardex;
    }

    @Transactional(readOnly = true)
    public Page<KardexInventario> search(String search, Long almacenId, int page) {
        var pageable = PageRequest.of(Math.max(page, 0), 30,
                Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id")));
        return kardex.search(StringUtils.trimToEmpty(search), almacenId, pageable);
    }
}
