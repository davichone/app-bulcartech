package com.bulcartech.web.services.inventario;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.RequestAttributes;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import java.io.*;
import java.util.*;

@Service
@DependsOnDatabaseInitialization
@DependsOn("entityManagerFactory")
public class ProductPhotoStore {
    public static final long MAX_BYTES=5L*1024*1024;
    private final JdbcTemplate jdbc;
    public ProductPhotoStore(JdbcTemplate jdbc) { this.jdbc=jdbc; }
    public record Photo(String token,String mime,byte[] content) { }

    @PostConstruct public void initialize() {
        new ResourceDatabasePopulator(new ClassPathResource("bd/producto-imagenes.sql")).execute(jdbc.getDataSource());
    }

    public Photo prepare(MultipartFile file) {
        if(file==null) return null;
        if(file.isEmpty()) {
            if(file.getOriginalFilename()==null || file.getOriginalFilename().isBlank()) return null;
            throw new InventoryBusinessException("La fotografía seleccionada está vacía");
        }
        if(file.getSize()>MAX_BYTES) throw new InventoryBusinessException("La fotografía admite como máximo 5 MB");
        try(var input=ImageIO.createImageInputStream(new ByteArrayInputStream(file.getBytes()))) {
            var readers=ImageIO.getImageReaders(input);
            if(!readers.hasNext()) throw new InventoryBusinessException("Seleccione una imagen JPG o PNG válida");
            ImageReader reader=readers.next();
            try {
                String format=reader.getFormatName().toLowerCase(Locale.ROOT);
                if(!Set.of("jpeg","jpg","png").contains(format)) throw new InventoryBusinessException("Solo se admiten fotografías JPG o PNG");
                reader.setInput(input,true,true);
                int width=reader.getWidth(0),height=reader.getHeight(0);
                if(width<1 || height<1 || width>4000 || height>4000 || (long)width*height>12_000_000)
                    throw new InventoryBusinessException("Use una imagen de hasta 4000 píxeles por lado y 12 megapíxeles");
                var image=reader.read(0);
                var output=new ByteArrayOutputStream();
                String normalized=format.equals("png")?"png":"jpeg";
                if(!ImageIO.write(image,normalized,output)) throw new IOException("Unsupported image writer");
                byte[] bytes=output.toByteArray();
                if(bytes.length>MAX_BYTES) throw new InventoryBusinessException("La fotografía procesada supera 5 MB; reduzca su tamaño");
                return new Photo(UUID.randomUUID().toString(),"image/"+normalized,bytes);
            } finally {reader.dispose();}
        } catch(IOException | IllegalArgumentException exception) {
            throw new InventoryBusinessException("No se pudo leer la fotografía. Seleccione un archivo JPG o PNG válido");
        }
    }

    public void save(long productId,Photo photo) {
        if(photo==null) return;
        int updated=jdbc.update("update inventario.producto_imagenes set token=?,mime=?,contenido=?,updated_at=current_timestamp where producto_id=?",
                photo.token(),photo.mime(),photo.content(),productId);
        if(updated==0) jdbc.update("insert into inventario.producto_imagenes(producto_id,token,mime,contenido) values (?,?,?,?)",
                productId,photo.token(),photo.mime(),photo.content());
    }

    public String token(Long productId) {
        if(productId==null) return null;
        RequestAttributes request=RequestContextHolder.getRequestAttributes();
        String key=ProductPhotoStore.class.getName()+".tokens";
        if(request!=null) {
            Object cached=request.getAttribute(key,RequestAttributes.SCOPE_REQUEST);
            if(cached instanceof Map<?,?> versions) return (String)versions.get(productId);
            Map<Long,String> versions=new HashMap<>();
            jdbc.query("select producto_id,token from inventario.producto_imagenes",row->{versions.put(row.getLong(1),row.getString(2));});
            request.setAttribute(key,versions,RequestAttributes.SCOPE_REQUEST);
            return versions.get(productId);
        }
        return jdbc.query("select token from inventario.producto_imagenes where producto_id=?",(row,index)->row.getString(1),productId).stream().findFirst().orElse(null);
    }

    public Optional<Photo> find(long productId,String token) {
        try { UUID.fromString(token); } catch(IllegalArgumentException exception) {return Optional.empty();}
        return jdbc.query("select token,mime,contenido from inventario.producto_imagenes where producto_id=? and token=?",
                (row,index)->new Photo(row.getString(1),row.getString(2),row.getBytes(3)),productId,token).stream().findFirst();
    }
}
