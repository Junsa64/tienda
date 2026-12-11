package mx.itson.tienda.pago.api;

import mx.itson.tienda.pago.application.EmisorTarjeta;
import mx.itson.tienda.pago.domain.NumeroTarjeta;

/**
 * Respuesta de {@code POST /api/tarjetas/emisor}. No contiene el número completo.
 *
 * @param bancoEmisor banco que emitió la tarjeta
 * @param ciudad      ciudad del banco
 * @param tarjeta     tarjeta enmascarada, por ejemplo {@code •••• 1111}
 */
public record EmisorResponse(String bancoEmisor, String ciudad, String tarjeta) {

    /**
     * Arma la respuesta con la tarjeta enmascarada (solo los últimos 4 dígitos).
     * Debe llamarse después de identificar el emisor, que ya validó el número.
     *
     * @param emisor        banco y ciudad identificados
     * @param numeroTarjeta número tal como lo escribió el cliente (ya validado)
     * @return la respuesta lista para serializar
     */
    static EmisorResponse de(EmisorTarjeta emisor, String numeroTarjeta) {
        return new EmisorResponse(emisor.bancoEmisor(), emisor.ciudad(),
                "•••• " + new NumeroTarjeta(numeroTarjeta).ultimos4());
    }
}
