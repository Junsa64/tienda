package mx.itson.tienda.pago.domain;

/**
 * Número de tarjeta que el cliente captura en el paso c del caso de uso.
 * Es un valor de paso: nunca se guarda completo en la base de datos;
 * de él solo salen el BIN (para buscar el banco) y los últimos 4 dígitos.
 *
 * <p>El constructor no valida nada. Si {@code valor} es {@code null}, los
 * métodos públicos lanzan {@link NullPointerException}; por eso hoy una
 * petición sin número de tarjeta termina en un error 500.</p>
 */
public final class NumeroTarjeta {

    private static final int LONGITUD_MINIMA = 13;
    private static final int LONGITUD_MAXIMA = 19;

    private final String valor;

    /**
     * Guarda el número tal como lo escribió el cliente, sin validarlo.
     *
     * @param valor número capturado; puede traer espacios o guiones
     */
    public NumeroTarjeta(String valor) {
        this.valor = valor;
    }

    /**
     * Regla: el número es válido si, quitando espacios y guiones, tiene de 13 a 19
     * dígitos y su dígito verificador cumple el algoritmo de Luhn.
     * Letras, puntos u otros símbolos lo hacen inválido.
     *
     * <p>Ojo: la revisión usa {@link Character#isDigit(char)}, que también acepta dígitos de
     * otros alfabetos, por ejemplo los de ancho completo ("４１１１…"). Un número escrito así
     * puede salir válido aquí; después no se encuentra su banco y el cobro lo rechaza con 422.
     * Pendiente: aceptar solo los dígitos 0 a 9.</p>
     *
     * @return {@code true} si la longitud (13 a 19, ambos incluidos) y Luhn se cumplen
     * @throws NullPointerException si el número es {@code null}
     */
    public boolean esValida() {
        String digitos = soloDigitos();
        return tieneLongitudPermitida(digitos) && cumpleLuhn(digitos);
    }

    /**
     * Solo los dígitos del número, sin espacios ni guiones.
     * No valida: conviene llamarlo después de {@link #esValida()}.
     *
     * @return el número sin separadores
     * @throws NullPointerException si el número es {@code null}
     */
    public String digitos() {
        return soloDigitos();
    }

    /**
     * Los últimos 4 dígitos, lo único que se guarda y se muestra en el ticket.
     * Debe llamarse después de {@link #esValida()}: con menos de 4 caracteres lanza
     * {@link StringIndexOutOfBoundsException}.
     *
     * @return los 4 últimos dígitos del número sin separadores
     * @throws NullPointerException si el número es {@code null}
     */
    public String ultimos4() {
        String digitos = soloDigitos();
        return digitos.substring(digitos.length() - 4);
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
