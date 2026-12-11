package mx.itson.tienda.pago.application;

import java.math.BigDecimal;

/**
 * Contrato para avisar que se emitió un ticket de pago (paso d).
 * El servicio de pago depende de esta interfaz, no de una clase concreta:
 * hoy el aviso va al log, mañana puede ser un correo sin tocar el servicio.
 */
public interface NotificadorTicket {

    /**
     * Avisa que se emitió un ticket. Nunca recibe el número de tarjeta.
     *
     * @param folio folio del ticket, por ejemplo {@code T-D73F3A0E}
     * @param total total cobrado
     */
    void avisar(String folio, BigDecimal total);
}
