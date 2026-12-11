package mx.itson.tienda.pago.api;

import mx.itson.tienda.pago.application.CobroService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST para identificar el banco emisor de una tarjeta antes de pagar.
 * Solo recibe y responde: las reglas viven en {@link CobroService}.
 * Los errores de negocio los traduce {@link ErroresPago}.
 * El número de tarjeta no se guarda ni se registra.
 */
@RestController
@RequestMapping("/api/tarjetas")
public class TarjetaController {

    private final CobroService cobro;

    /**
     * Crea el controlador; Spring inyecta el servicio.
     *
     * @param cobro servicio que valida la tarjeta e identifica su emisor
     */
    public TarjetaController(CobroService cobro) {
        this.cobro = cobro;
    }

    /**
     * {@code POST /api/tarjetas/emisor}: identifica el banco y la ciudad de una tarjeta.
     * Va por POST (y no GET) para que el número no quede en la URL ni en los logs.
     * <ul>
     *   <li>200: banco, ciudad y tarjeta enmascarada ({@code •••• 1111}).</li>
     *   <li>422: número de tarjeta inválido o banco no identificado.</li>
     *   <li>500: falta {@code numeroTarjeta}, igual que en el pago, porque no hay validación de entrada.</li>
     * </ul>
     *
     * @param peticion número de tarjeta
     * @return banco emisor, ciudad y tarjeta enmascarada
     */
    @PostMapping("/emisor")
    public EmisorResponse emisor(@RequestBody EmisorRequest peticion) {
        return EmisorResponse.de(cobro.identificarEmisor(peticion.numeroTarjeta()), peticion.numeroTarjeta());
    }
}
