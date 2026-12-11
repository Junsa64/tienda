package mx.itson.tienda.pago;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import mx.itson.tienda.pago.application.CobroService;
import mx.itson.tienda.pago.application.EmisorTarjeta;
import mx.itson.tienda.pago.application.TarjetaRechazadaException;
import mx.itson.tienda.pago.domain.BinCatalogo;
import mx.itson.tienda.pago.infrastructure.BinCatalogoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * TDD de {@link CobroService#identificarEmisor(String)}: con los primeros dígitos
 * de la tarjeta se obtiene el banco emisor y la ciudad (paso c), sin cobrar nada.
 * Usa el BIN 411111 que carga {@code data.sql} (Banco Ejemplo, Navojoa).
 */
@SpringBootTest
@Transactional
class CobroServiceEmisorTest {

    /** Tarjeta de prueba con Luhn válido y BIN 411111. */
    private static final String TARJETA_VALIDA = "4111 1111 1111 1111";

    @Autowired
    private CobroService cobroService;

    @Autowired
    private BinCatalogoRepository bins;

    @Test
    void identificaBancoYCiudadConLosPrimeros6Digitos() {
        EmisorTarjeta emisor = cobroService.identificarEmisor(TARJETA_VALIDA);

        assertEquals(new EmisorTarjeta("Banco Ejemplo", "Navojoa"), emisor);
    }

    @Test
    void prefiereElBinDe8DigitosSobreElDe6() {
        bins.save(new BinCatalogo("41111111", "Banco Preciso", "Hermosillo"));

        EmisorTarjeta emisor = cobroService.identificarEmisor(TARJETA_VALIDA);

        assertEquals(new EmisorTarjeta("Banco Preciso", "Hermosillo"), emisor);
    }

    @Test
    void unNumeroInvalidoSeRechazaConNumeroDeTarjetaInvalido() {
        TarjetaRechazadaException error = assertThrows(TarjetaRechazadaException.class,
                () -> cobroService.identificarEmisor("4111 1111 1111 1112"));

        assertEquals("Número de tarjeta inválido", error.getMessage());
    }

    @Test
    void unBinQueNoEstaEnElCatalogoSeRechazaConBancoNoIdentificado() {
        // 4000 0000 0000 0002 cumple Luhn y su BIN no está en data.sql
        TarjetaRechazadaException error = assertThrows(TarjetaRechazadaException.class,
                () -> cobroService.identificarEmisor("4000 0000 0000 0002"));

        assertEquals("Banco no identificado", error.getMessage());
    }
}
