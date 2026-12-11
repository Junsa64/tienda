package mx.itson.tienda.pago.api;

import java.math.BigDecimal;

/**
 * Cuerpo de {@code POST /api/carritos/{carritoId}/pago}.
 *
 * @param numeroTarjeta número completo; puede traer espacios o guiones. No se guarda.
 * @param total         monto a cobrar, mayor que cero
 */
public record PagoRequest(String numeroTarjeta, BigDecimal total) {
}
