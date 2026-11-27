package mx.itson.tienda.pago.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Catálogo de BIN (tabla {@code bin_catalogo}): con los primeros dígitos de la
 * tarjeta se identifica el banco emisor y la ciudad que se muestran en el paso c.
 */
@Entity
@Table(name = "bin_catalogo")
public class BinCatalogo {

    @Id
    @Column(name = "bin", length = 8)
    private String bin;

    @Column(name = "banco_emisor", nullable = false, length = 80)
    private String bancoEmisor;

    @Column(name = "ciudad", nullable = false, length = 80)
    private String ciudad;

    protected BinCatalogo() {
        // requerido por JPA
    }

    public BinCatalogo(String bin, String bancoEmisor, String ciudad) {
        if (bin == null || !bin.matches("\\d{6,8}")) {
            throw new IllegalArgumentException("El BIN debe tener de 6 a 8 dígitos");
        }
        this.bin = bin;
        this.bancoEmisor = bancoEmisor;
        this.ciudad = ciudad;
    }

    public String getBin() {
        return bin;
    }

    public String getBancoEmisor() {
        return bancoEmisor;
    }

    public String getCiudad() {
        return ciudad;
    }
}
