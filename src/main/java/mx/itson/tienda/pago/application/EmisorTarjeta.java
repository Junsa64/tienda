package mx.itson.tienda.pago.application;

/**
 * Banco emisor y ciudad de una tarjeta, identificados por su BIN.
 * No contiene ningún dígito de la tarjeta.
 *
 * @param bancoEmisor nombre del banco que emitió la tarjeta
 * @param ciudad      ciudad del banco
 */
public record EmisorTarjeta(String bancoEmisor, String ciudad) {
}
