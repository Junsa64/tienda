package mx.itson.tienda.catalogo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import mx.itson.tienda.catalogo.api.ProductoController;
import mx.itson.tienda.catalogo.application.ProductoService;
import mx.itson.tienda.catalogo.domain.Producto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** API del catálogo (paso a): el controlador solo recibe la petición y responde. */
@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProductoService servicio;

    @Test
    void postRegistraUnProductoYResponde201ConElProductoEnJson() throws Exception {
        when(servicio.registrar(eq("Teclado"), any()))
                .thenReturn(new Producto("Teclado", new BigDecimal("450.00")));

        mvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Teclado\",\"costo\":450.00}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Teclado"))
                .andExpect(jsonPath("$.costo").value(450.00));
    }

    @Test
    void getListaLosProductosActivosConNombreYCosto() throws Exception {
        when(servicio.listarActivos()).thenReturn(List.of(
                new Producto("Audífonos", new BigDecimal("299.90")),
                new Producto("Teclado", new BigDecimal("450.00"))));

        mvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Audífonos"))
                .andExpect(jsonPath("$[0].costo").value(299.90));
    }
}
