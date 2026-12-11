package mx.itson.tienda.pago.application;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import mx.itson.tienda.pago.domain.BinCatalogo;
import mx.itson.tienda.pago.domain.NumeroTarjeta;
import mx.itson.tienda.pago.domain.Pago;
import mx.itson.tienda.pago.infrastructure.BinCatalogoRepository;
import mx.itson.tienda.pago.infrastructure.PagoRepository;
import org.springframework.stereotype.Service;

/**
 * Cobro simulado del paso c: valida la tarjeta, identifica el banco por su BIN
 * y deja el registro del pago a {@link PagoService}.
 * No se conecta a ningún banco real.
 */
@Service
public class CobroService {

    private final BinCatalogoRepository bins;
    private final PagoRepository pagos;
    private final PagoService pagoService;

    /**
     * Crea el servicio con sus dependencias (las inyecta Spring).
     *
     * @param bins        catálogo de BIN para identificar banco y ciudad
     * @param pagos       repositorio de pagos, para consultar el ticket
     * @param pagoService servicio que guarda el pago y avisa del ticket
     */
    public CobroService(BinCatalogoRepository bins, PagoRepository pagos, PagoService pagoService) {
        this.bins = bins;
        this.pagos = pagos;
        this.pagoService = pagoService;
    }

    /**
     * Cobra un carrito con la tarjeta capturada.
     * <ol>
     *   <li>Valida el número (13 a 19 dígitos y Luhn).</li>
     *   <li>Busca el banco con los primeros 8 dígitos; si no existe, con los primeros 6.</li>
     *   <li>Genera un folio {@code T-XXXXXXXX} con 8 caracteres hexadecimales al azar
     *       (no es consecutivo).</li>
     *   <li>Registra el pago con {@link PagoService#registrar(Pago)}.</li>
     * </ol>
     *
     * <p>Pendiente: no revisa que el carrito exista ni que {@code total} coincida con
     * el total del carrito; hoy el total lo manda el cliente.</p>
     *
     * @param carritoId     carrito que se paga
     * @param numeroTarjeta número tal como lo escribió el cliente
     * @param total         monto a cobrar; debe ser mayor que cero
     * @return el pago registrado, del que sale el ticket
     * @throws TarjetaRechazadaException si el número es inválido ("Número de tarjeta inválido")
     *                                   o su BIN no está en el catálogo ("Banco no identificado")
     * @throws PagoDuplicadoException    si el carrito ya fue pagado
     * @throws NullPointerException      si {@code numeroTarjeta}, {@code carritoId} o {@code total} es {@code null}
     * @throws IllegalArgumentException  si {@code total} es cero o negativo
     */
    public Pago cobrar(UUID carritoId, String numeroTarjeta, BigDecimal total) {
        NumeroTarjeta tarjeta = new NumeroTarjeta(numeroTarjeta);
        if (!tarjeta.esValida()) {
            throw new TarjetaRechazadaException("Número de tarjeta inválido");
        }
        BinCatalogo bin = buscarBin(tarjeta.digitos());
        String folio = "T-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return pagoService.registrar(new Pago(carritoId, folio, bin, tarjeta.ultimos4(), total));
    }

    /**
     * Identifica el banco emisor y la ciudad de una tarjeta a partir de sus primeros dígitos
     * (paso c), sin cobrar ni guardar nada.
     * <ol>
     *   <li>Valida el número (13 a 19 dígitos y Luhn).</li>
     *   <li>Busca el BIN con los primeros 8 dígitos; si no existe, con los primeros 6.</li>
     * </ol>
     * El resultado no incluye ningún dígito de la tarjeta.
     *
     * @param numeroTarjeta número tal como lo escribió el cliente
     * @return banco emisor y ciudad del BIN encontrado
     * @throws TarjetaRechazadaException si el número es inválido ("Número de tarjeta inválido")
     *                                   o su BIN no está en el catálogo ("Banco no identificado")
     * @throws NullPointerException      si {@code numeroTarjeta} es {@code null}
     */
    public EmisorTarjeta identificarEmisor(String numeroTarjeta) {
        NumeroTarjeta tarjeta = new NumeroTarjeta(numeroTarjeta);
        if (!tarjeta.esValida()) {
            throw new TarjetaRechazadaException("Número de tarjeta inválido");
        }
        BinCatalogo bin = buscarBin(tarjeta.digitos());
        return new EmisorTarjeta(bin.getBancoEmisor(), bin.getCiudad());
    }

    /** Busca el BIN con los primeros 8 dígitos y, si no existe, con los primeros 6. */
    private BinCatalogo buscarBin(String digitos) {
        return bins.findById(digitos.substring(0, 8))
                .or(() -> bins.findById(digitos.substring(0, 6)))
                .orElseThrow(() -> new TarjetaRechazadaException("Banco no identificado"));
    }

    /**
     * Ticket (pago) de un carrito, para volver a mostrarlo.
     *
     * @param carritoId carrito a consultar
     * @return el pago, o vacío si el carrito no se ha pagado
     */
    public Optional<Pago> ticketDe(UUID carritoId) {
        return pagos.findByCarritoId(carritoId);
    }
}
