package mx.itson.tienda.pago.infrastructure;

import java.math.BigDecimal;
import mx.itson.tienda.pago.application.NotificadorTicket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Implementación real del aviso: por ahora solo escribe en el log.
 * Así se puede probar la aplicación sin mandar correos reales.
 * Nunca recibe ni escribe el número de tarjeta.
 */
@Component
public class NotificadorTicketLog implements NotificadorTicket {

    private static final Logger log = LoggerFactory.getLogger(NotificadorTicketLog.class);

    /**
     * Escribe en el log (nivel INFO): "Ticket {folio} emitido por un total de {total}".
     *
     * @param folio folio del ticket
     * @param total total cobrado
     */
    @Override
    public void avisar(String folio, BigDecimal total) {
        log.info("Ticket {} emitido por un total de {}", folio, total);
    }
}
