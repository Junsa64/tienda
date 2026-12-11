package mx.itson.tienda.pago.domain;

/**
 * Número de tarjeta que el cliente captura en el paso c del caso de uso.
 * Es un valor de paso: nunca se guarda completo en la base de datos.
 */
public final class NumeroTarjeta {

    private static final int LONGITUD_MINIMA = 13;
    private static final int LONGITUD_MAXIMA = 19;

    private final String valor;

    public NumeroTarjeta(String valor) {
        this.valor = valor;
    }

    /**
     * Regla: el número es válido si, quitando espacios y guiones, tiene de 13 a 19
     * dígitos y su dígito verificador cumple el algoritmo de Luhn.
     */
    public boolean esValida() {
        String digitos = soloDigitos();
        return tieneLongitudPermitida(digitos) && cumpleLuhn(digitos);
    }

    /** Quita los espacios y guiones que el cliente puede escribir para separar grupos. */
    private String soloDigitos() {
        return valor.replace(" ", "").replace("-", "");
    }

    private static boolean tieneLongitudPermitida(String digitos) {
        return digitos.length() >= LONGITUD_MINIMA
                && digitos.length() <= LONGITUD_MAXIMA
                && digitos.chars().allMatch(Character::isDigit);
    }

    /**
     * Algoritmo de Luhn: de derecha a izquierda se duplica uno sí y uno no;
     * si el doble pasa de 9 se le resta 9. La suma total debe ser múltiplo de 10.
     */
    private static boolean cumpleLuhn(String digitos) {
        int suma = 0;
        boolean duplicar = false;
        for (int i = digitos.length() - 1; i >= 0; i--) {
            int digito = digitos.charAt(i) - '0';
            if (duplicar) {
                digito = digito * 2 > 9 ? digito * 2 - 9 : digito * 2;
            }
            suma += digito;
            duplicar = !duplicar;
        }
        return suma % 10 == 0;
    }
}
