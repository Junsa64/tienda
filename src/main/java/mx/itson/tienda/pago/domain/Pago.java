package mx.itson.tienda.pago.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Pago simulado (tabla {@code pago}); de aquí sale el ticket del paso d.
 * Nunca se guarda el número completo de la tarjeta: solo BIN y últimos 4.
 * El carrito se guarda solo por su id porque pertenece al módulo compra.
 */
@Entity
@Table(name = "pago")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id del carrito en el módulo compra; un carrito se paga una sola vez. */
    @Column(name = "carrito_id", nullable = false, unique = true)
    private UUID carritoId;

    @Column(name = "folio", nullable = false, unique = true, length = 20)
    private String folio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bin", nullable = false)
    private BinCatalogo bin;

    @Column(name = "ultimos4", nullable = false, length = 4, columnDefinition = "CHAR(4)")
    private String ultimos4;

    /** Copia del banco al momento del pago, para que el ticket no cambie. */
    @Column(name = "banco_emisor", nullable = false, length = 80)
    private String bancoEmisor;

    @Column(name = "ciudad", nullable = false, length = 80)
    private String ciudad;

    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "pagado_en", nullable = false, updatable = false)
    private Instant pagadoEn = Instant.now();

    protected Pago() {
        // requerido por JPA
    }

    public Pago(UUID carritoId, String folio, BinCatalogo bin, String ultimos4, BigDecimal total) {
        this.carritoId = Objects.requireNonNull(carritoId, "El carrito es obligatorio");
        this.folio = Objects.requireNonNull(folio, "El folio es obligatorio");
        this.bin = Objects.requireNonNull(bin, "El BIN es obligatorio");
        if (ultimos4 == null || !ultimos4.matches("\\d{4}")) {
            throw new IllegalArgumentException("Los últimos 4 deben ser 4 dígitos");
        }
        Objects.requireNonNull(total, "El total es obligatorio");
        if (total.signum() <= 0) {
            throw new IllegalArgumentException("El total debe ser mayor que cero");
        }
        this.ultimos4 = ultimos4;
        this.bancoEmisor = bin.getBancoEmisor();
        this.ciudad = bin.getCiudad();
        this.total = total;
    }

    public Long getId() {
        return id;
    }

    public UUID getCarritoId() {
        return carritoId;
    }

    public String getFolio() {
        return folio;
    }

    public BinCatalogo getBin() {
        return bin;
    }

    public String getUltimos4() {
        return ultimos4;
    }

    public String getBancoEmisor() {
        return bancoEmisor;
    }

    public String getCiudad() {
        return ciudad;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public Instant getPagadoEn() {
        return pagadoEn;
    }
}
