package mx.itson.tienda.compra.infrastructure;

import java.util.UUID;
import mx.itson.tienda.compra.domain.Carrito;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code carrito}. */
public interface CarritoRepository extends JpaRepository<Carrito, UUID> {
}
