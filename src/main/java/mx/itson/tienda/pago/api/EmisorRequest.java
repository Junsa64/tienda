package mx.itson.tienda.pago.api;

/**
 * Cuerpo de {@code POST /api/tarjetas/emisor}.
 *
 * @param numeroTarjeta número completo; puede traer espacios o guiones. No se guarda ni se registra.
 */
public record EmisorRequest(String numeroTarjeta) {
}
