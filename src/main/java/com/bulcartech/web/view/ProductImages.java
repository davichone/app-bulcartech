package com.bulcartech.web.view;

import com.bulcartech.web.entities.inventario.Producto;
import org.springframework.stereotype.Component;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Map;
import static java.util.Map.entry;

@Component("productImages")
public class ProductImages {
    private final com.bulcartech.web.services.inventario.ProductPhotoStore uploads;
    public ProductImages() {this.uploads=null;}
    @org.springframework.beans.factory.annotation.Autowired
    public ProductImages(com.bulcartech.web.services.inventario.ProductPhotoStore uploads) {this.uploads=uploads;}
    private static final Map<String,String> CATALOG=Map.ofEntries(
            entry("BAD","adoquin-catalogo.jpg"),
            entry("A01","arena-fina-individual.jpg"),
            entry("AGRAF2026","arena-fina-zarandeada.jpg"),
            entry("AGRAG2026","arena-gruesa-lavada.webp"),
            entry("B10","bloque-10.jpg"),
            entry("B12","bloque-12.jpg"),
            entry("BLQV122026","bloque-12-alternativo.png"),
            entry("BLQV142026","bloque-14.jpg"),
            entry("BLQV192026","bloque-19.jpg"),
            entry("CEMI2026","cemento.png"),
            entry("ADIPL2026","aditivo.png"),
            entry("COMDB52026","diesel-b5.jpg"),
            entry("AGRPC2026","piedra-media.png"));

    public String path(Producto product) {
        String token=uploads==null || product==null?null:uploads.token(product.getId());
        if(token!=null)return "/img/productos/cargadas/"+product.getId()+"/"+token;
        String code=product==null || product.getCodigo()==null?"":product.getCodigo().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]","");
        String selected=CATALOG.get(code);
        if(selected!=null)return "/img/productos/fotos/"+selected;
        String name=product==null || product.getNombre()==null?"":Normalizer.normalize(product.getNombre(),Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
        String image="materiales";
        if(name.contains("adoquin")) image="adoquin";
        else if(name.contains("bloque")) {
            for(String size:new String[]{"10","12","14","19"})
                if(name.matches(".*(?<![0-9])"+size+"(?![0-9]).*"))return "/img/productos/fotos/bloque-"+size+".jpg";
            image="bloque";
        }
        else if(name.contains("arena") && name.contains("zarandeada"))return "/img/productos/fotos/arena-fina-zarandeada.jpg";
        else if(name.contains("arena")) image=name.contains("fina")?"arena-fina":"arena-gruesa";
        else if(name.contains("piedra") || name.contains("grava")) image="piedra";
        else if(name.contains("cemento")) image="cemento";
        else if(name.contains("aditivo") || name.contains("plastificante")) image="aditivo";
        else if(name.contains("diesel") || name.contains("combustible")) image="diesel";
        String extension=java.util.Set.of("aditivo","cemento").contains(image)?".png":".jpg";
        return "/img/productos/fotos/"+image+extension;
    }

    public boolean packaged(Producto product) {
        String image=path(product);
        return image.endsWith("aditivo.png") || image.endsWith("cemento.png") || image.endsWith("diesel.jpg")
                || image.endsWith("diesel-b5.jpg") || image.contains("/bloque-") || image.startsWith("/img/productos/cargadas/");
    }

    public String pathForForm(com.bulcartech.web.dto.inventario.ProductoForm form) {
        var product=new Producto();product.setId(form.getId());product.setCodigo(form.getCodigo());product.setNombre(form.getNombre());
        return path(product);
    }
}
