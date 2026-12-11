package mx.itson.tienda.pago;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import mx.itson.tienda.pago.api.PagoController;
import mx.itson.tienda.pago.application.CobroService;
import mx.itson.tienda.pago.application.PagoDuplicadoException;
import mx.itson.tienda.pago.domain.BinCatalogo;
import mx.itson.tienda.pago.domain.Pago;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** API de pago (pasos c y d): 201 con el ticket, 409 si el carrito ya se pagó. */
@WebMvcTest(PagoController.class)
class PagoControllerTest {

    private static final UUID CARRITO = UUID.fromString("3f1c2b9e-1111-4a2b-9c3d-123456789abc");
    private static final String CUERPO = "{\"numeroTarjeta\":\"4111 1111 1111 1111\",\"total\":900.00}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CobroService cobro;

    private Pago pagoDeEjemplo() {
        BinCatalogo bin = new BinCatalogo("411111", "Banco Ejemplo", "Navojoa");
        return new Pago(CARRITO, "T-000123", bin, "1111", new BigDecimal("900.00"));
    }

    @Test
    void postPagaElCarritoYResponde201ConElTicketSinElNumeroCompleto() throws Exception {
        when(cobro.cobrar(eq(CARRITO), eq("4111 1111 1111 1111"), any())).thenReturn(pagoDeEjemplo());

        mvc.perform(post("/api/carritos/" + CARRITO + "/pago")
                        .contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.folio").value("T-000123"))
                .andExpect(jsonPath("$.bancoEmisor").value("Banco Ejemplo"))
                .andExpect(jsonPath("$.tarjeta").value("•••• 1111"))
                .andExpect(content().string(not(containsString("4111111111111111"))))
                .andExpect(content().string(not(containsString("4111 1111 1111 1111"))));
    }

    @Test
    void postResponde409SiElCarritoYaFuePagado() throws Exception {
        when(cobro.cobrar(eq(CARRITO), any(), any())).thenThrow(new PagoDuplicadoException(CARRITO));

        mvc.perform(post("/api/carritos/" + CARRITO + "/pago")
                        .contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value(containsString("ya fue pagado")));
    }

    @Test
    void getDevuelveElTicketDelCarrito() throws Exception {
        when(cobro.ticketDe(CARRITO)).thenReturn(Optional.of(pagoDeEjemplo()));

        mvc.perform(get("/api/carritos/" + CARRITO + "/pago"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.folio").value("T-000123"))
                .andExpect(jsonPath("$.total").value(900.00));
    }
}
