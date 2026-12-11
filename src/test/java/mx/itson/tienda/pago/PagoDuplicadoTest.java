package mx.itson.tienda.pago;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.UUID;
import mx.itson.tienda.pago.application.PagoDuplicadoException;
import mx.itson.tienda.pago.application.PagoService;
import mx.itson.tienda.pago.domain.BinCatalogo;
import mx.itson.tienda.pago.domain.Pago;
import mx.itson.tienda.pago.infrastructure.BinCatalogoRepository;
import mx.itson.tienda.pago.infrastructure.PagoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

/**
 * RF-10: un doble clic en "Pagar" no debe generar dos compras ni dos tickets.
 * Usa @DataJpaTest (solo JPA y H2) y el notificador falso que ya existe en PagoServiceTest.
 */
@DataJpaTest
class PagoDuplicadoTest {

    @Autowired
    private PagoRepository pagos;

    @Autowired
    private BinCatalogoRepository bins;

    @Test
    void registrarUnSegundoPagoDelMismoCarritoLanzaExcepcionSinGuardarNiAvisar() {
        PagoServiceTest.NotificadorFalso notificador = new PagoServiceTest.NotificadorFalso();
        PagoService servicio = new PagoService(pagos, notificador);
        BinCatalogo bin = bins.save(new BinCatalogo("411111", "Banco Ejemplo", "Navojoa"));
        UUID carrito = UUID.randomUUID();
        pagos.save(new Pago(carrito, "T-000001", bin, "1111", new BigDecimal("900.00")));

        Pago segundo = new Pago(carrito, "T-000002", bin, "1111", new BigDecimal("900.00"));

        assertThrows(PagoDuplicadoException.class, () -> servicio.registrar(segundo));
        assertEquals(1, pagos.count());
        assertTrue(notificador.avisos.isEmpty());
    }
}
