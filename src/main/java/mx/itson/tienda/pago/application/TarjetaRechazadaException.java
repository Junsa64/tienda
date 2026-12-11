package mx.itson.tienda.pago.application;

/**
 * La tarjeta no se puede usar: número inválido o banco no identificado (RF-06 y RF-08).
 * La API la convierte en HTTP 422 (ver {@code ErroresPago}).
 */
public class TarjetaRechazadaException extends RuntimeException {

    /**
     * Crea la excepción con el motivo del rechazo.
     *
     * @param motivo texto que verá el cliente, por ejemplo "Banco no identificado"
     */
    public TarjetaRechazadaException(String motivo) {
        super(motivo);
    }
}
