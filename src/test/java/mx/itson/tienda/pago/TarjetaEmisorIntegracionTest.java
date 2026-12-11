package mx.itson.tienda.pago;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import mx.itson.tienda.pago.infrastructure.PagoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Identificación del emisor con el contexto completo y el catálogo real de BIN (data.sql). */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TarjetaEmisorIntegracionTest {

    private static final String RUTA = "/api/tarjetas/emisor";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private PagoRepository pagos;

    @Test
    void identificaElEmisorConElCatalogoRealSinGuardarPago() throws Exception {
        long antes = pagos.count();

        mvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroTarjeta\":\"4111 1111 1111 1111\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bancoEmisor").value("Banco Ejemplo"))
                .andExpect(jsonPath("$.ciudad").value("Navojoa"))
                .andExpect(jsonPath("$.tarjeta").value("•••• 1111"));

        assertEquals(antes, pagos.count());
    }

    @Test
    void unBinFueraDelCatalogoResponde422() throws Exception {
        mvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroTarjeta\":\"4000 0000 0000 0002\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("Banco no identificado"));
    }
}
