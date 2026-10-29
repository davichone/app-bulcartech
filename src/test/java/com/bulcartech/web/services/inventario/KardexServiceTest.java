package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dao.KardexReadDao;
import com.bulcartech.web.entities.inventario.KardexInventario;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class KardexServiceTest {
    @Test void keepsFiltersPageSizeAndStableOrderingAndClampsNegativePages() {
        KardexReadDao dao = mock(KardexReadDao.class);
        when(dao.search(anyString(), eq(3L), any())).thenReturn(Page.empty());
        var result = new KardexService(dao).search("  arena  ", 3L, -1);
        ArgumentCaptor<Pageable> page = ArgumentCaptor.forClass(Pageable.class);
        verify(dao).search(eq("arena"), eq(3L), page.capture());
        assertTrue(result.isEmpty());
        assertEquals(0, page.getValue().getPageNumber());
        assertEquals(30, page.getValue().getPageSize());
        assertEquals(Sort.by(Sort.Order.desc("fecha"), Sort.Order.desc("id")), page.getValue().getSort());
    }

    @Test void acceptsNullSearchAndRetainsRequestedPage() {
        KardexReadDao dao = mock(KardexReadDao.class);
        when(dao.search(eq(""), isNull(), any())).thenReturn(Page.<KardexInventario>empty());
        new KardexService(dao).search(null, null, 2);
        verify(dao).search(eq(""), isNull(), argThat(page -> page.getPageNumber() == 2));
    }
}
