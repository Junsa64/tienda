package mx.itson.tienda.pago.application;

import mx.itson.tienda.pago.domain.Pago;
import mx.itson.tienda.pago.infrastructure.PagoRepository;
import org.springframework.stereotype.Service;

/**
 * Registra el pago simulado y avisa que se emitió el ticket (paso d).
 * Aquí vive la regla RF-10: un carrito se paga una sola vez.
 */
@Service
public class PagoService {

    private final PagoRepository pagos;
    private final NotificadorTicket notificador;

    /**
     * Crea el servicio con sus dependencias (las inyecta Spring).
     *
     * @param pagos       repositorio de la tabla {@code pago}
     * @param notificador a quién avisar del ticket; en las pruebas es un notificador falso
     */
    public PagoService(PagoRepository pagos, NotificadorTicket notificador) {
        this.pagos = pagos;
        this.notificador = notificador;
    }

    /**
     * Guarda el pago y, solo si se guardó, avisa al notificador con el folio y el total.
     * Si el carrito ya tenía un pago no guarda nada ni avisa.
     *
     * <p>La revisión de duplicado se hace antes de guardar. Si dos peticiones del
     * mismo carrito llegan al mismo tiempo, las dos pueden pasar la revisión; en ese
     * caso la llave única de {@code pago.carrito_id} detiene la segunda con una
     * {@code DataIntegrityViolationException}, no con {@link PagoDuplicadoException}.</p>
     *
     * @param pago pago ya armado (folio, BIN, últimos 4 y total)
     * @return el pago guardado, con su id
     * @throws PagoDuplicadoException si el carrito ya fue pagado
     */
    public Pago registrar(Pago pago) {
        if (pagos.existsByCarritoId(pago.getCarritoId())) {
            throw new PagoDuplicadoException(pago.getCarritoId());
        }
        Pago guardado = pagos.save(pago);
        notificador.avisar(guardado.getFolio(), guardado.getTotal());
        return guardado;
    }
}
