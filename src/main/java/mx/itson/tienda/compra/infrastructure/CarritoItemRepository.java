package mx.itson.tienda.compra.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import mx.itson.tienda.compra.domain.CarritoItem;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code carrito_item}. */
public interface CarritoItemRepository extends JpaRepository<CarritoItem, Long> {

    /** Renglones de un carrito: la lista "productos seleccionados" del paso b. */
    List<CarritoItem> findByCarritoId(UUID carritoId);

    /** Permite sumar cantidad si el producto ya estaba en el carrito. */
    Optional<CarritoItem> findByCarritoIdAndProductoId(UUID carritoId, Long productoId);
}
