package mx.itson.tienda.pago;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.UUID;
import mx.itson.tienda.pago.application.CobroService;
import mx.itson.tienda.pago.application.PagoDuplicadoException;
import mx.itson.tienda.pago.application.TarjetaRechazadaException;
import mx.itson.tienda.pago.domain.BinCatalogo;
import mx.itson.tienda.pago.domain.Pago;
import mx.itson.tienda.pago.infrastructure.BinCatalogoRepository;
import mx.itson.tienda.pago.infrastructure.PagoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pruebas de {@link CobroService#cobrar(UUID, String, BigDecimal)} y
 * {@link CobroService#ticketDe(UUID)}. {@code identificarEmisor} ya tiene
 * su clase de pruebas ({@code CobroServiceEmisorTest}).
 * Usa el BIN 411111 que carga {@code data.sql} (Banco Ejemplo, Navojoa).
 */
@SpringBootTest
@Transactional
class CobroServiceTest {

    /** Tarjeta de prueba con Luhn válido y BIN 411111. */
    private static final String TARJETA_VALIDA = "4111 1111 1111 1111";

    private static final BigDecimal TOTAL = new BigDecimal("900.00");

    @Autowired
    private CobroService cobroService;

    @Autowired
    private PagoRepository pagos;

    @Autowired
    private BinCatalogoRepository bins;

    @Test
    void cobrarRegistraElPagoConBancoCiudadUltimos4YTotal() {
        UUID carrito = UUID.randomUUID();

        Pago pago = cobroService.cobrar(carrito, TARJETA_VALIDA, TOTAL);

        assertEquals(carrito, pago.getCarritoId());
        assertEquals("Banco Ejemplo", pago.getBancoEmisor());
        assertEquals("Navojoa", pago.getCiudad());
        assertEquals("1111", pago.getUltimos4());
        assertEquals(0, TOTAL.compareTo(pago.getTotal()));
        assertEquals(1, pagos.count());
    }

    @Test
    void cobrarGeneraUnFolioConFormatoTGuionYOchoHexadecimalesEnMayusculas() {
        Pago pago = cobroService.cobrar(UUID.randomUUID(), TARJETA_VALIDA, TOTAL);

        assertTrue(pago.getFolio().matches("T-[0-9A-F]{8}"), "Folio inesperado: " + pago.getFolio());
    }

    @Test
    void doscobrosDeCarritosDistintosTienenFoliosDistintos() {
        Pago primero = cobroService.cobrar(UUID.randomUUID(), TARJETA_VALIDA, TOTAL);
        Pago segundo = cobroService.cobrar(UUID.randomUUID(), TARJETA_VALIDA, TOTAL);

        assertNotEquals(primero.getFolio(), segundo.getFolio());
    }

    @Test
    void cobrarPrefiereElBinDe8DigitosSobreElDe6() {
        bins.save(new BinCatalogo("41111111", "Banco Preciso", "Hermosillo"));

        Pago pago = cobroService.cobrar(UUID.randomUUID(), TARJETA_VALIDA, TOTAL);

        assertEquals("Banco Preciso", pago.getBancoEmisor());
        assertEquals("Hermosillo", pago.getCiudad());
    }

    @Test
    void cobrarAceptaElNumeroConGuionesYSoloGuardaBinYUltimos4() {
        Pago pago = cobroService.cobrar(UUID.randomUUID(), "4111-1111-1111-1111", TOTAL);

        assertEquals("1111", pago.getUltimos4());
        assertEquals("411111", pago.getBin().getBin());
    }

    @Test
    void unNumeroInvalidoSeRechazaSinGuardarNingunPago() {
        TarjetaRechazadaException error = assertThrows(TarjetaRechazadaException.class,
                () -> cobroService.cobrar(UUID.randomUUID(), "4111 1111 1111 1112", TOTAL));

        assertEquals("Número de tarjeta inválido", error.getMessage());
        assertEquals(0, pagos.count());
    }

    @Test
    void unBinQueNoEstaEnElCatalogoSeRechazaSinGuardarNingunPago() {
        // 4000 0000 0000 0002 cumple Luhn y su BIN no está en data.sql
        TarjetaRechazadaException error = assertThrows(TarjetaRechazadaException.class,
                () -> cobroService.cobrar(UUID.randomUUID(), "4000 0000 0000 0002", TOTAL));

        assertEquals("Banco no identificado", error.getMessage());
        assertEquals(0, pagos.count());
    }

    @Test
    void cobrarUnCarritoYaPagadoLanzaPagoDuplicadoYDejaUnSoloPago() {
        UUID carrito = UUID.randomUUID();
        Pago primero = cobroService.cobrar(carrito, TARJETA_VALIDA, TOTAL);

        assertThrows(PagoDuplicadoException.class,
                () -> cobroService.cobrar(carrito, TARJETA_VALIDA, TOTAL));

        assertEquals(1, pagos.count());
        assertEquals(primero.getFolio(), pagos.findByCarritoId(carrito).orElseThrow().getFolio());
    }

    @Test
    void unTotalDeCeroSeRechazaSinGuardarNingunPago() {
        assertThrows(IllegalArgumentException.class,
                () -> cobroService.cobrar(UUID.randomUUID(), TARJETA_VALIDA, BigDecimal.ZERO));

        assertEquals(0, pagos.count());
    }

    @Test
    void unTotalNegativoSeRechazaSinGuardarNingunPago() {
        assertThrows(IllegalArgumentException.class,
                () -> cobroService.cobrar(UUID.randomUUID(), TARJETA_VALIDA, new BigDecimal("-1.00")));

        assertEquals(0, pagos.count());
    }

    @Test
    void cobrarConNumeroDeTarjetaNuloLanzaNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> cobroService.cobrar(UUID.randomUUID(), null, TOTAL));
    }

    @Test
    void cobrarConCarritoNuloLanzaNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> cobroService.cobrar(null, TARJETA_VALIDA, TOTAL));
    }

    @Test
    void cobrarConTotalNuloLanzaNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> cobroService.cobrar(UUID.randomUUID(), TARJETA_VALIDA, null));
    }

    @Test
    void ticketDeDevuelveElPagoDelCarritoCobrado() {
        UUID carrito = UUID.randomUUID();
        Pago pago = cobroService.cobrar(carrito, TARJETA_VALIDA, TOTAL);

        Pago ticket = cobroService.ticketDe(carrito).orElseThrow();

        assertEquals(pago.getFolio(), ticket.getFolio());
        assertEquals("1111", ticket.getUltimos4());
    }

    @Test
    void ticketDeDevuelveVacioSiElCarritoNoSeHaPagado() {
        assertFalse(cobroService.ticketDe(UUID.randomUUID()).isPresent());
    }
}
