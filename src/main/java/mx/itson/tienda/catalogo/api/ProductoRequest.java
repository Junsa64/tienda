package mx.itson.tienda.catalogo.api;

import java.math.BigDecimal;

/**
 * Cuerpo de {@code POST /api/productos}.
 *
 * @param nombre nombre del producto, de 1 a 120 caracteres
 * @param costo  costo, mayor que cero
 */
public record ProductoRequest(String nombre, BigDecimal costo) {
}
