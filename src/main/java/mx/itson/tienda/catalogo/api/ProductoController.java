package mx.itson.tienda.catalogo.api;

import java.util.List;
import mx.itson.tienda.catalogo.application.ProductoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST del catálogo (paso a: el cliente ve los productos con nombre y costo).
 * Solo recibe y responde: las reglas viven en {@link ProductoService}.
 */
@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService servicio;

    /**
     * Crea el controlador; Spring inyecta el servicio.
     *
     * @param servicio servicio del catálogo
     */
    public ProductoController(ProductoService servicio) {
        this.servicio = servicio;
    }

    /**
     * {@code GET /api/productos}: productos activos ordenados por nombre.
     *
     * @return 200 con la lista (vacía si no hay productos)
     */
    @GetMapping
    public List<ProductoResponse> listar() {
        return servicio.listarActivos().stream().map(ProductoResponse::de).toList();
    }

    /**
     * {@code POST /api/productos}: registra un producto.
     * Hoy un nombre vacío o un costo cero, negativo o nulo responde 500, porque los errores
     * de validación del dominio todavía no se traducen a 400.
     *
     * @param peticion nombre (1 a 120 caracteres) y costo (mayor que cero)
     * @return 201 con el producto creado y su id
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoResponse registrar(@RequestBody ProductoRequest peticion) {
        return ProductoResponse.de(servicio.registrar(peticion.nombre(), peticion.costo()));
    }
}
