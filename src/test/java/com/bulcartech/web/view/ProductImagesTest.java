package com.bulcartech.web.view;

import com.bulcartech.web.entities.inventario.Producto;
import org.junit.jupiter.api.Test;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.HexFormat;
import static org.junit.jupiter.api.Assertions.*;

class ProductImagesTest {
    @Test void existingCatalogHasDistinctPhotoFilesAndContents() throws Exception {
        var images=new ProductImages();var paths=new HashSet<String>();var hashes=new HashSet<String>();
        for(String code:new String[]{"B-AD","A01","AGR-AF-2026","AGR-AG-2026","B-10","B-12","BLQ-V12-2026","BLQ-V14-2026","BLQ-V19-2026","CEM-I-2026","ADI-PL-2026","COM-DB5-2026","AGR-PC-2026"}) {
            var product=new Producto();product.setCodigo(code);
            String path=images.path(product);assertTrue(paths.add(path),code);
            try(var stream=getClass().getResourceAsStream("/static"+path)) {
                assertNotNull(stream,path);
                assertTrue(hashes.add(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(stream.readAllBytes()))),code);
            }
        }
        assertEquals(13,hashes.size());
    }

    @Test void namesPreserveBlockSizeAndSandProcessingWhenCodeIsNew() {
        var images=new ProductImages();var product=new Producto();product.setNombre("Bloque de concreto de 19 cm");
        assertTrue(images.path(product).endsWith("bloque-19.jpg"));
        product.setNombre("Arena fina zarandeada");
        assertTrue(images.path(product).endsWith("arena-fina-zarandeada.jpg"));
    }
}
