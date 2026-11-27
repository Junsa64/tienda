package mx.itson.tienda.catalogo.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Producto que la tienda ofrece (tabla {@code producto}).
 * Lo que el cliente ve en la lista del paso a: nombre y costo.
 */
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    /** Siempre BigDecimal para dinero; debe ser mayor que cero. */
    @Column(name = "costo", nullable = false, precision = 10, scale = 2)
    private BigDecimal costo;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    protected Producto() {
        // requerido por JPA
    }

    public Producto(String nombre, BigDecimal costo) {
        if (nombre == null || nombre.isBlank() || nombre.length() > 120) {
            throw new IllegalArgumentException("El nombre es obligatorio y de máximo 120 caracteres");
        }
        Objects.requireNonNull(costo, "El costo es obligatorio");
        if (costo.signum() <= 0) {
            throw new IllegalArgumentException("El costo debe ser mayor que cero");
        }
        this.nombre = nombre;
        this.costo = costo;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public boolean isActivo() {
        return activo;
    }
}
