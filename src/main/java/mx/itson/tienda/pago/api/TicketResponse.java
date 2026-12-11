package mx.itson.tienda.pago.api;

import java.math.BigDecimal;
import java.time.Instant;
import mx.itson.tienda.pago.domain.Pago;

/**
 * Ticket de compra que devuelve la API (paso d). Nunca lleva el número completo de la tarjeta.
 *
 * @param folio       folio del ticket, por ejemplo {@code T-D73F3A0E}
 * @param fecha       momento del pago (UTC)
 * @param bancoEmisor banco identificado por el BIN
 * @param ciudad      ciudad del banco
 * @param tarjeta     tarjeta enmascarada: {@code •••• } más los últimos 4 dígitos
 * @param total       total cobrado
 */
public record TicketResponse(String folio, Instant fecha, String bancoEmisor, String ciudad,
                             String tarjeta, BigDecimal total) {

    static TicketResponse de(Pago pago) {
        return new TicketResponse(pago.getFolio(), pago.getPagadoEn(), pago.getBancoEmisor(),
                pago.getCiudad(), "•••• " + pago.getUltimos4(), pago.getTotal());
    }
}
