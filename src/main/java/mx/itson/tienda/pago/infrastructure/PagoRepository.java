package mx.itson.tienda.pago.infrastructure;

import java.util.Optional;
import java.util.UUID;
import mx.itson.tienda.pago.domain.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code pago}. */
public interface PagoRepository extends JpaRepository<Pago, Long> {

    /**
     * Busca el pago de un carrito (para volver a mostrar el ticket).
     *
     * @param carritoId carrito a buscar
     * @return su pago, o vacío si no se ha pagado
     */
    Optional<Pago> findByCarritoId(UUID carritoId);

    /**
     * Busca un pago por su folio.
     *
     * @param folio folio del ticket
     * @return el pago con ese folio, o vacío
     */
    Optional<Pago> findByFolio(String folio);

    /**
     * Para la regla RF-10 (un carrito se paga una sola vez).
     *
     * @param carritoId carrito a revisar
     * @return {@code true} si el carrito ya tiene un pago
     */
    boolean existsByCarritoId(UUID carritoId);
}
