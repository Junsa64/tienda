package mx.itson.tienda.pago;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import mx.itson.tienda.pago.api.TarjetaController;
import mx.itson.tienda.pago.application.CobroService;
import mx.itson.tienda.pago.application.EmisorTarjeta;
import mx.itson.tienda.pago.application.TarjetaRechazadaException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** API de identificación del emisor de una tarjeta: 200 con banco, ciudad y tarjeta enmascarada. */
@WebMvcTest(TarjetaController.class)
class TarjetaControllerTest {

    private static final String RUTA = "/api/tarjetas/emisor";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CobroService cobro;

    @Test
    void postEmisorResponde200ConBancoCiudadYTarjetaEnmascarada() throws Exception {
        when(cobro.identificarEmisor("4111 1111 1111 1111"))
                .thenReturn(new EmisorTarjeta("Banco Ejemplo", "Navojoa"));

        mvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroTarjeta\":\"4111 1111 1111 1111\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bancoEmisor").value("Banco Ejemplo"))
                .andExpect(jsonPath("$.ciudad").value("Navojoa"))
                .andExpect(jsonPath("$.tarjeta").value("•••• 1111"))
                .andExpect(content().string(not(containsString("4111111111111111"))))
                .andExpect(content().string(not(containsString("4111 1111 1111 1111"))));
    }

    @Test
    void postEmisorEnmascaraAunqueElNumeroTraigaGuiones() throws Exception {
        when(cobro.identificarEmisor("4111-1111-1111-1111"))
                .thenReturn(new EmisorTarjeta("Banco Ejemplo", "Navojoa"));

        mvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroTarjeta\":\"4111-1111-1111-1111\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tarjeta").value("•••• 1111"));
    }

    @Test
    void postEmisorResponde422SiElNumeroEsInvalido() throws Exception {
        when(cobro.identificarEmisor("1234"))
                .thenThrow(new TarjetaRechazadaException("Número de tarjeta inválido"));

        mvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroTarjeta\":\"1234\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("Número de tarjeta inválido"));
    }

    @Test
    void postEmisorResponde422SiElBancoNoSeIdentifica() throws Exception {
        when(cobro.identificarEmisor("4000 0000 0000 0002"))
                .thenThrow(new TarjetaRechazadaException("Banco no identificado"));

        mvc.perform(post(RUTA).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroTarjeta\":\"4000 0000 0000 0002\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("Banco no identificado"));
    }

    @Test
    void getEmisorNoEstaPermitido() throws Exception {
        mvc.perform(get(RUTA))
                .andExpect(status().isMethodNotAllowed());
    }
}
