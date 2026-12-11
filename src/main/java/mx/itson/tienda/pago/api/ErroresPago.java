package mx.itson.tienda.pago.api;

import java.util.Map;
import mx.itson.tienda.pago.application.PagoDuplicadoException;
import mx.itson.tienda.pago.application.TarjetaRechazadaException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduce las excepciones de negocio del pago a respuestas HTTP con cuerpo
 * {@code {"error": "mensaje"}}. Aplica a {@link PagoController} y a {@link TarjetaController}.
 * Cualquier otra excepción (por ejemplo un {@code NullPointerException}) sigue siendo 500.
 */
@RestControllerAdvice(assignableTypes = {PagoController.class, TarjetaController.class})
public class ErroresPago {

    /**
     * Carrito ya pagado (RF-10): responde 409.
     *
     * @param e excepción lanzada por el servicio
     * @return cuerpo con el mensaje; estado 409 Conflict
     */
    @ExceptionHandler(PagoDuplicadoException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> pagoDuplicado(PagoDuplicadoException e) {
        return Map.of("error", e.getMessage());
    }

    /**
     * Tarjeta inválida o banco no identificado (RF-06 y RF-08): responde 422.
     *
     * @param e excepción lanzada por el servicio
     * @return cuerpo con el motivo; estado 422 Unprocessable Content
     */
    @ExceptionHandler(TarjetaRechazadaException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public Map<String, String> tarjetaRechazada(TarjetaRechazadaException e) {
        return Map.of("error", e.getMessage());
    }
}
