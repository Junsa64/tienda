package mx.itson.tienda.pago.application;

import mx.itson.tienda.pago.domain.Pago;
import mx.itson.tienda.pago.infrastructure.PagoRepository;
import org.springframework.stereotype.Service;

/** Registra el pago simulado y avisa que se emitió el ticket. */
@Service
public class PagoService {

    private final PagoRepository pagos;
    private final NotificadorTicket notificador;

    public PagoService(PagoRepository pagos, NotificadorTicket notificador) {
        this.pagos = pagos;
        this.notificador = notificador;
    }

    public Pago registrar(Pago pago) {
        Pago guardado = pagos.save(pago);
        notificador.avisar(guardado.getFolio(), guardado.getTotal());
        return guardado;
    }
}
