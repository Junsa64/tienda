package mx.itson.tienda.catalogo.application;

import java.math.BigDecimal;
import java.util.List;
import mx.itson.tienda.catalogo.domain.Producto;
import mx.itson.tienda.catalogo.infrastructure.ProductoRepository;
import org.springframework.stereotype.Service;

/** Casos de uso del catálogo: listar y registrar productos. */
@Service
public class ProductoService {

    private final ProductoRepository productos;

    /**
     * Crea el servicio; Spring inyecta el repositorio.
     *
     * @param productos repositorio de la tabla {@code producto}
     */
    public ProductoService(ProductoRepository productos) {
        this.productos = productos;
    }

    /**
     * Lista del paso a.
     *
     * @return productos con {@code activo = true}, ordenados por nombre de A a Z
     */
    public List<Producto> listarActivos() {
        return productos.findByActivoTrueOrderByNombreAsc();
    }

    /**
     * Registra un producto nuevo; queda activo.
     *
     * @param nombre nombre, de 1 a 120 caracteres
     * @param costo  costo, mayor que cero
     * @return el producto guardado, con su id
     * @throws IllegalArgumentException si el nombre es nulo, está vacío o pasa de 120 caracteres,
     *                                  o si el costo no es mayor que cero
     * @throws NullPointerException     si el costo es {@code null}
     */
    public Producto registrar(String nombre, BigDecimal costo) {
        return productos.save(new Producto(nombre, costo));
    }
}
