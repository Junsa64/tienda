package mx.itson.tienda.pago.infrastructure;

import java.util.Optional;
import java.util.UUID;
import mx.itson.tienda.pago.domain.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code pago}. */
public interface PagoRepository extends JpaRepository<Pago, Long> {

    Optional<Pago> findByCarritoId(UUID carritoId);

    Optional<Pago> findByFolio(String folio);
}
