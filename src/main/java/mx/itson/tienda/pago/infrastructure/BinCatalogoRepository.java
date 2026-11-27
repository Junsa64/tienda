package mx.itson.tienda.pago.infrastructure;

import mx.itson.tienda.pago.domain.BinCatalogo;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code bin_catalogo}; la llave es el BIN. */
public interface BinCatalogoRepository extends JpaRepository<BinCatalogo, String> {
}
