package mx.itson.tienda.compra.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Renglón del carrito (tabla {@code carrito_item}): un producto y su cantidad.
 * El producto se guarda solo por su id porque pertenece al módulo catálogo;
 * los módulos no se referencian entre sí con entidades.
 */
@Entity
@Table(name = "carrito_item",
        uniqueConstraints = @UniqueConstraint(name = "uk_carrito_item_carrito_producto",
                columnNames = {"carrito_id", "producto_id"}))
public class CarritoItem {

    public static final short CANTIDAD_MINIMA = 1;
    public static final short CANTIDAD_MAXIMA = 99;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "carrito_id", nullable = false)
    private Carrito carrito;

    /** Id del producto en el módulo catálogo (sin relación JPA entre módulos). */
    @Column(name = "producto_id", nullable = false)
    private Long productoId;

    @Column(name = "cantidad", nullable = false)
    private short cantidad;

    /** Costo del producto al momento de agregarlo; no cambia si el catálogo cambia. */
    @Column(name = "costo_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoUnitario;

    protected CarritoItem() {
        // requerido por JPA
    }

    public CarritoItem(Carrito carrito, Long productoId, short cantidad, BigDecimal costoUnitario) {
        this.carrito = Objects.requireNonNull(carrito, "El carrito es obligatorio");
        this.productoId = Objects.requireNonNull(productoId, "El producto es obligatorio");
        if (cantidad < CANTIDAD_MINIMA || cantidad > CANTIDAD_MAXIMA) {
            throw new IllegalArgumentException("La cantidad debe estar entre 1 y 99");
        }
        Objects.requireNonNull(costoUnitario, "El costo unitario es obligatorio");
        if (costoUnitario.signum() <= 0) {
            throw new IllegalArgumentException("El costo unitario debe ser mayor que cero");
        }
        this.cantidad = cantidad;
        this.costoUnitario = costoUnitario;
    }

    public Long getId() {
        return id;
    }

    public Carrito getCarrito() {
        return carrito;
    }

    public Long getProductoId() {
        return productoId;
    }

    public short getCantidad() {
        return cantidad;
    }

    public BigDecimal getCostoUnitario() {
        return costoUnitario;
    }
}
