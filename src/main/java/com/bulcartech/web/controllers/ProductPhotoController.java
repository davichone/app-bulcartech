package com.bulcartech.web.controllers;

import com.bulcartech.web.services.inventario.ProductPhotoStore;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;

@RestController
@RequestMapping("/img/productos/cargadas")
public class ProductPhotoController {
    private final ProductPhotoStore photos;
    public ProductPhotoController(ProductPhotoStore photos) {this.photos=photos;}
    @GetMapping("/{id}/{token}")
    public ResponseEntity<byte[]> image(@PathVariable long id,@PathVariable String token) {
        return photos.find(id,token).map(photo->ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.mime()))
                .header("X-Content-Type-Options","nosniff")
                .cacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable())
                .body(photo.content())).orElseGet(()->ResponseEntity.notFound().build());
    }
}
