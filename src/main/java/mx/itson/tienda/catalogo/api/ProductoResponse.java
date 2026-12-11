package mx.itson.tienda.catalogo.api;

import java.math.BigDecimal;
import mx.itson.tienda.catalogo.domain.Producto;

/**
 * Producto como lo devuelve la API.
 *
 * @param id     id del producto
 * @param nombre nombre
 * @param costo  costo
 */
public record ProductoResponse(Long id, String nombre, BigDecimal costo) {

    static ProductoResponse de(Producto producto) {
        return new ProductoResponse(producto.getId(), producto.getNombre(), producto.getCosto());
    }
}
