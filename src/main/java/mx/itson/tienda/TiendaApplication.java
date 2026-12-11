package mx.itson.tienda;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la tienda: monolito modular con los módulos
 * catálogo, compra y pago (caso de uso 6 "Comprar producto").
 */
@SpringBootApplication
public class TiendaApplication {

	/**
	 * Arranca la aplicación Spring Boot.
	 *
	 * @param args argumentos de línea de comandos
	 */
	public static void main(String[] args) {
		SpringApplication.run(TiendaApplication.class, args);
	}

}
