package mx.itson.tienda.pago.api;

import java.util.UUID;
import mx.itson.tienda.pago.application.CobroService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST del pago de un carrito (pasos c y d del caso de uso "Comprar producto").
 * Solo recibe y responde: las reglas viven en {@link CobroService}.
 * Los errores de negocio los traduce {@link ErroresPago}.
 */
@RestController
@RequestMapping("/api/carritos/{carritoId}/pago")
public class PagoController {

    private final CobroService cobro;

    /**
     * Crea el controlador; Spring inyecta el servicio.
     *
     * @param cobro servicio que valida la tarjeta y registra el pago
     */
    public PagoController(CobroService cobro) {
        this.cobro = cobro;
    }

    /**
     * {@code POST /api/carritos/{carritoId}/pago}: paga el carrito y devuelve el ticket.
     * <ul>
     *   <li>201: pago registrado; el ticket muestra la tarjeta enmascarada ({@code •••• 1111}).</li>
     *   <li>409: el carrito ya fue pagado.</li>
     *   <li>422: número de tarjeta inválido o banco no identificado.</li>
     * </ul>
     * Hoy, si falta {@code numeroTarjeta} o {@code total}, la respuesta es 500 porque no hay
     * validación de entrada.
     *
     * @param carritoId carrito que se paga (UUID en la ruta)
     * @param peticion  número de tarjeta y total
     * @return el ticket del pago
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse pagar(@PathVariable UUID carritoId, @RequestBody PagoRequest peticion) {
        return TicketResponse.de(cobro.cobrar(carritoId, peticion.numeroTarjeta(), peticion.total()));
    }

    /**
     * {@code GET /api/carritos/{carritoId}/pago}: vuelve a mostrar el ticket.
     *
     * @param carritoId carrito a consultar
     * @return 200 con el ticket, o 404 sin cuerpo si el carrito no se ha pagado
     */
    @GetMapping
    public ResponseEntity<TicketResponse> ticket(@PathVariable UUID carritoId) {
        return cobro.ticketDe(carritoId)
                .map(pago -> ResponseEntity.ok(TicketResponse.de(pago)))
                .orElse(ResponseEntity.notFound().build());
    }
}
