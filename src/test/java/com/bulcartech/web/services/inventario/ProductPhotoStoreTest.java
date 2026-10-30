package com.bulcartech.web.services.inventario;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.mock.web.MockMultipartFile;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ProductPhotoStoreTest {
    private final ProductPhotoStore photos = new ProductPhotoStore(null);

    private byte[] image(String format, int width) throws Exception {
        var output = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(width, 8, BufferedImage.TYPE_INT_RGB), format, output);
        return output.toByteArray();
    }

    @Test void acceptsActualImagesAndUsesActualMime() throws Exception {
        for (String format : new String[]{"png", "jpeg"}) {
            var photo = photos.prepare(new MockMultipartFile("imagen", "foto.txt", "text/plain", image(format, 8)));
            assertEquals("image/" + format, photo.mime());
            assertNotNull(ImageIO.read(new java.io.ByteArrayInputStream(photo.content())));
            assertNotNull(UUID.fromString(photo.token()));
        }
    }

    @Test void rejectsDisguisedFilesAndUnsupportedFormats() throws Exception {
        assertThrows(InventoryBusinessException.class, () -> photos.prepare(new MockMultipartFile("imagen", "foto.jpg", "image/jpeg", "<html>hola</html>".getBytes())));
        assertThrows(InventoryBusinessException.class, () -> photos.prepare(new MockMultipartFile("imagen", "foto.gif", "image/gif", image("gif", 8))));
    }

    @Test void enforcesSizeAndDimensions() {
        assertThrows(InventoryBusinessException.class, () -> photos.prepare(new MockMultipartFile("imagen", "foto.png", "image/png", new byte[(int) ProductPhotoStore.MAX_BYTES + 1])));
        assertThrows(InventoryBusinessException.class, () -> photos.prepare(new MockMultipartFile("imagen", "foto.png", "image/png", image("png", 4001))));
    }

    @Test void distinguishesMissingPhotoFromEmptySelectedFile() {
        assertNull(photos.prepare(null));
        assertNull(photos.prepare(new MockMultipartFile("imagen", "", "application/octet-stream", new byte[0])));
        assertThrows(InventoryBusinessException.class, () -> photos.prepare(new MockMultipartFile("imagen", "foto.png", "image/png", new byte[0])));
    }

    @Test void persistsReplacesAndRetainsPhotoAcrossStoreInstances() throws Exception {
        var jdbc = new JdbcTemplate(new DriverManagerDataSource("jdbc:h2:mem:photos" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", ""));
        jdbc.execute("create schema inventario");
        var store = new ProductPhotoStore(jdbc);
        store.initialize();
        var first = store.prepare(new MockMultipartFile("imagen", "a.png", "image/png", image("png", 8)));
        store.save(1, first);
        var reopened = new ProductPhotoStore(jdbc);
        assertArrayEquals(first.content(), reopened.find(1, first.token()).orElseThrow().content());
        reopened.save(1, null);
        assertEquals(first.token(), reopened.token(1L));
        var second = store.prepare(new MockMultipartFile("imagen", "b.jpg", "image/jpeg", image("jpeg", 16)));
        reopened.save(1, second);
        assertTrue(store.find(1, first.token()).isEmpty());
        assertTrue(store.find(1, "invalid").isEmpty());
        assertTrue(store.find(2, second.token()).isEmpty());
        assertArrayEquals(second.content(), store.find(1, second.token()).orElseThrow().content());
    }
}
