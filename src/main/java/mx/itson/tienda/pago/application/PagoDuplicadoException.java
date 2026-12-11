package mx.itson.tienda.pago.application;

import java.util.UUID;

/**
 * Se lanza cuando se intenta pagar un carrito que ya tiene un pago registrado (RF-10).
 * La API la convierte en HTTP 409 (ver {@code ErroresPago}).
 */
public class PagoDuplicadoException extends RuntimeException {

    /**
     * Crea la excepción con el mensaje "El carrito {id} ya fue pagado".
     *
     * @param carritoId carrito que ya estaba pagado; va en el mensaje
     */
    public PagoDuplicadoException(UUID carritoId) {
        super("El carrito " + carritoId + " ya fue pagado");
    }
}
