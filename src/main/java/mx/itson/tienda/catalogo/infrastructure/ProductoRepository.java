package mx.itson.tienda.catalogo.infrastructure;

import java.util.List;
import mx.itson.tienda.catalogo.domain.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla {@code producto}. */
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    /**
     * Productos que se muestran en la lista del paso a.
     *
     * @return productos con {@code activo = true}, ordenados por nombre de A a Z
     */
    List<Producto> findByActivoTrueOrderByNombreAsc();
}
