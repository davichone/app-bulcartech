package com.bulcartech.web.services.inventario;

import com.bulcartech.web.dto.inventario.ProductoForm;
import com.bulcartech.web.entities.general.UnidadMedida;
import com.bulcartech.web.entities.inventario.CategoriaProducto;
import com.bulcartech.web.entities.inventario.Producto;
import com.bulcartech.web.repositories.CategoriaProductoRepository;
import com.bulcartech.web.repositories.ProductoRepository;
import com.bulcartech.web.repositories.UnidadMedidaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaProductoRepository categoriaRepository;
    private final UnidadMedidaRepository unidadRepository;
    private final ProductPhotoStore photos;

    @Transactional(readOnly = true)
    public List<Producto> search(String search) {
        return productoRepository.search(search == null ? "" : search.trim());
    }

    @Transactional(readOnly = true)
    public List<CategoriaProducto> categories() {
        return categoriaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<UnidadMedida> units() {
        return unidadRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Producto> activeProducts() {
        return productoRepository.findAllByActivoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public ProductoForm getForm(Long id) {
        Producto product = find(id);
        ProductoForm form = new ProductoForm();
        form.setId(product.getId());
        form.setCodigo(product.getCodigo());
        form.setNombre(product.getNombre());
        form.setCategoriaId(product.getCategoria() == null ? null : product.getCategoria().getId());
        form.setUnidadMedidaId(product.getUnidadMedida().getId());
        form.setActivo(product.getActivo());
        return form;
    }

    @Transactional
    public Producto save(ProductoForm form) {
        Producto product = form.getId() == null ? new Producto() : productoRepository.findByIdForUpdate(form.getId())
                .orElseThrow(() -> new InventoryBusinessException("El producto no existe"));
        String code = form.getCodigo().trim().toUpperCase(Locale.ROOT);
        validateCode(code, product.getId());

        UnidadMedida unit = unidadRepository.findById(form.getUnidadMedidaId())
                .orElseThrow(() -> new InventoryBusinessException("La unidad de medida no existe"));
        if (form.getCategoriaId() == null) {
            throw new InventoryBusinessException("Seleccione una categoría");
        }
        CategoriaProducto category = categoriaRepository.findById(form.getCategoriaId())
                .orElseThrow(() -> new InventoryBusinessException("La categoría no existe"));

        ProductPhotoStore.Photo photo=photos.prepare(form.getImagen());
        product.setCodigo(code);
        product.setNombre(form.getNombre().trim());
        product.setCategoria(category);
        product.setUnidadMedida(unit);
        product.setActivo(Boolean.TRUE.equals(form.getActivo()));
        Producto saved=productoRepository.saveAndFlush(product);
        photos.save(saved.getId(),photo);
        return saved;
    }

    private Producto find(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new InventoryBusinessException("El producto no existe"));
    }

    private void validateCode(String code, Long id) {
        boolean duplicate = id == null
                ? productoRepository.existsByCodigoIgnoreCase(code)
                : productoRepository.existsByCodigoIgnoreCaseAndIdNot(code, id);
        if (duplicate) throw new InventoryBusinessException("El código de producto ya está en uso");
    }
}
