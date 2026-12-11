package mx.itson.tienda.pago;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import mx.itson.tienda.pago.domain.NumeroTarjeta;
import org.junit.jupiter.api.Test;

/**
 * TDD de la regla de tarjeta (RF-06): de 13 a 19 dígitos, se aceptan espacios
 * o guiones, y el dígito verificador debe cumplir el algoritmo de Luhn.
 */
class NumeroTarjetaTest {

    @Test
    void numeroDeDieciseisDigitosConLuhnCorrectoEsValido() {
        assertTrue(new NumeroTarjeta("4111111111111111").esValida());
    }

    @Test
    void numeroConDigitoVerificadorIncorrectoNoEsValido() {
        assertFalse(new NumeroTarjeta("4111111111111112").esValida());
    }

    @Test
    void numeroDeDoceDigitosNoEsValidoAunquePaseLuhn() {
        // 411111111117 sí cumple Luhn; solo la longitud lo hace inválido.
        assertFalse(new NumeroTarjeta("411111111117").esValida());
    }

    @Test
    void numeroConEspaciosYGuionesSeNormalizaYEsValido() {
        assertTrue(new NumeroTarjeta("4111 1111-1111 1111").esValida());
    }
}
