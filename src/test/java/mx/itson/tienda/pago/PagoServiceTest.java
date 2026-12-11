package mx.itson.tienda.pago;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import mx.itson.tienda.pago.application.NotificadorTicket;
import mx.itson.tienda.pago.application.PagoService;
import mx.itson.tienda.pago.domain.BinCatalogo;
import mx.itson.tienda.pago.domain.Pago;
import mx.itson.tienda.pago.infrastructure.BinCatalogoRepository;
import mx.itson.tienda.pago.infrastructure.PagoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * TDD del aviso de ticket. Se usa un notificador falso (doble de prueba) que
 * solo anota los avisos, para no mandar correos reales al probar.
 */
@SpringBootTest
@Transactional
class PagoServiceTest {

    /** Doble de prueba: cumple el contrato y solo guarda lo que recibe. */
    static class NotificadorFalso implements NotificadorTicket {
        final List<String> avisos = new ArrayList<>();

        @Override
        public void avisar(String folio, BigDecimal total) {
            avisos.add(folio + "|" + total);
        }
    }

    @Autowired
    private PagoRepository pagos;

    @Autowired
    private BinCatalogoRepository bins;

    @Test
    void registrarUnPagoLoGuardaYAvisaConElFolioYElTotalDelTicket() {
        NotificadorFalso notificador = new NotificadorFalso();
        PagoService servicio = new PagoService(pagos, notificador);
        BinCatalogo bin = bins.save(new BinCatalogo("411111", "Banco Ejemplo", "Navojoa"));
        Pago pago = new Pago(UUID.randomUUID(), "T-000123", bin, "1111", new BigDecimal("900.00"));

        servicio.registrar(pago);

        assertTrue(pagos.findByFolio("T-000123").isPresent());
        assertEquals(List.of("T-000123|900.00"), notificador.avisos);
    }
}
