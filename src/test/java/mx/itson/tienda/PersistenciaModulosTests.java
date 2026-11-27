package mx.itson.tienda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import mx.itson.tienda.catalogo.domain.Producto;
import mx.itson.tienda.catalogo.infrastructure.ProductoRepository;
import mx.itson.tienda.compra.domain.Carrito;
import mx.itson.tienda.compra.domain.CarritoItem;
import mx.itson.tienda.compra.domain.EstadoCarrito;
import mx.itson.tienda.compra.infrastructure.CarritoItemRepository;
import mx.itson.tienda.compra.infrastructure.CarritoRepository;
import mx.itson.tienda.pago.domain.BinCatalogo;
import mx.itson.tienda.pago.domain.Pago;
import mx.itson.tienda.pago.infrastructure.BinCatalogoRepository;
import mx.itson.tienda.pago.infrastructure.PagoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

/**
 * Comprueba en H2 que las entidades y repositorios de los tres módulos
 * guardan y leen datos. show-sql deja en el reporte el DDL que generó Hibernate.
 */
@SpringBootTest(properties = "spring.jpa.show-sql=true")
@Transactional
class PersistenciaModulosTests {

    @Autowired
    private ProductoRepository productos;

    @Autowired
    private CarritoRepository carritos;

    @Autowired
    private CarritoItemRepository items;

    @Autowired
    private BinCatalogoRepository bins;

    @Autowired
    private PagoRepository pagos;

    @Test
    void catalogoGuardaYListaProductosActivos() {
        productos.save(new Producto("Teclado", new BigDecimal("450.00")));
        productos.save(new Producto("Audífonos", new BigDecimal("299.90")));

        List<Producto> lista = productos.findByActivoTrueOrderByNombreAsc();

        assertEquals(2, lista.size());
        assertEquals("Audífonos", lista.get(0).getNombre());
        assertEquals(new BigDecimal("299.90"), lista.get(0).getCosto());
    }

    @Test
    void compraGuardaCarritoConSusRenglones() {
        Producto teclado = productos.save(new Producto("Teclado", new BigDecimal("450.00")));
        Carrito carrito = carritos.saveAndFlush(new Carrito());

        items.save(new CarritoItem(carrito, teclado.getId(), (short) 2, teclado.getCosto()));

        assertNotNull(carrito.getId());
        assertEquals(EstadoCarrito.ABIERTO, carrito.getEstado());
        assertEquals(1, items.findByCarritoId(carrito.getId()).size());
        assertTrue(items.findByCarritoIdAndProductoId(carrito.getId(), teclado.getId()).isPresent());
    }

    @Test
    void compraNoPermiteElMismoProductoDosVecesEnUnCarrito() {
        Carrito carrito = carritos.saveAndFlush(new Carrito());
        items.saveAndFlush(new CarritoItem(carrito, 1L, (short) 1, new BigDecimal("10.00")));

        assertThrows(DataIntegrityViolationException.class, () ->
                items.saveAndFlush(new CarritoItem(carrito, 1L, (short) 3, new BigDecimal("10.00"))));
    }

    @Test
    void compraRechazaCantidadFueraDeRango() {
        Carrito carrito = new Carrito();
        assertThrows(IllegalArgumentException.class, () ->
                new CarritoItem(carrito, 1L, (short) 0, new BigDecimal("10.00")));
        assertThrows(IllegalArgumentException.class, () ->
                new CarritoItem(carrito, 1L, (short) 100, new BigDecimal("10.00")));
    }

    @Test
    void pagoGuardaTicketConDatosDeTarjetaEnmascarados() {
        BinCatalogo bin = bins.save(new BinCatalogo("411111", "Banco Ejemplo", "Navojoa"));
        Carrito carrito = carritos.saveAndFlush(new Carrito());

        pagos.save(new Pago(carrito.getId(), "T-000001", bin, "1111", new BigDecimal("900.00")));

        Pago guardado = pagos.findByCarritoId(carrito.getId()).orElseThrow();
        assertEquals("Banco Ejemplo", guardado.getBancoEmisor());
        assertEquals("Navojoa", guardado.getCiudad());
        assertEquals("1111", guardado.getUltimos4());
        assertTrue(pagos.findByFolio("T-000001").isPresent());
    }
}
