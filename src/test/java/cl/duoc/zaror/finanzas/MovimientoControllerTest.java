package cl.duoc.zaror.finanzas;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Cada prueba corre en una transacción que se revierte, así no se mezclan los datos. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MovimientoControllerTest {

    @Autowired
    private MockMvc mvc;

    private static final String LUZ =
            "{\"tipo\":\"GASTO\",\"concepto\":\"Cuenta de luz\",\"monto\":18500,\"fecha\":\"2026-11-03\"}";
    private static final String ARRIENDO =
            "{\"tipo\":\"INGRESO\",\"concepto\":\"Arriendo sede\",\"monto\":40000,\"fecha\":\"2026-12-05\"}";

    private void crear(String json) throws Exception {
        mvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
    }

    @Test
    void sinMovimientosLaListaEstaVacia() throws Exception {
        mvc.perform(get("/api/movimientos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void crearDevuelve201ConElIdAsignado() throws Exception {
        mvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content(LUZ))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.concepto", is("Cuenta de luz")))
                .andExpect(jsonPath("$.tipo", is("GASTO")));
    }

    @Test
    void laListaVieneDelMasRecienteAlMasAntiguo() throws Exception {
        crear(LUZ);
        crear(ARRIENDO);
        mvc.perform(get("/api/movimientos"))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].concepto", is("Arriendo sede")))
                .andExpect(jsonPath("$[1].concepto", is("Cuenta de luz")));
    }

    @Test
    void conceptoVacioDa400() throws Exception {
        String json = "{\"tipo\":\"GASTO\",\"concepto\":\"  \",\"monto\":100,\"fecha\":\"2026-11-03\"}";
        mvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void montoCeroDa400() throws Exception {
        String json = "{\"tipo\":\"GASTO\",\"concepto\":\"Luz\",\"monto\":0,\"fecha\":\"2026-11-03\"}";
        mvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void fechaConFormatoIncorrectoDa400() throws Exception {
        String json = "{\"tipo\":\"GASTO\",\"concepto\":\"Luz\",\"monto\":100,\"fecha\":\"03/11/2026\"}";
        mvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void tipoDesconocidoDa400() throws Exception {
        String json = "{\"tipo\":\"OTRO\",\"concepto\":\"Luz\",\"monto\":100,\"fecha\":\"2026-11-03\"}";
        mvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarUnIdInexistenteDa404() throws Exception {
        mvc.perform(get("/api/movimientos/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void actualizarCambiaLosDatos() throws Exception {
        String respuesta = mvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content(LUZ))
                .andReturn().getResponse().getContentAsString();
        String id = respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");
        mvc.perform(put("/api/movimientos/" + id).contentType(MediaType.APPLICATION_JSON).content(ARRIENDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.concepto", is("Arriendo sede")))
                .andExpect(jsonPath("$.monto", is(40000)));
    }

    @Test
    void eliminarDa204YLuegoNoExiste() throws Exception {
        String respuesta = mvc.perform(post("/api/movimientos").contentType(MediaType.APPLICATION_JSON).content(LUZ))
                .andReturn().getResponse().getContentAsString();
        String id = respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");
        mvc.perform(delete("/api/movimientos/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/movimientos/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void resumenCalculaIngresosGastosYSaldo() throws Exception {
        crear(LUZ);
        crear(ARRIENDO);
        mvc.perform(get("/api/resumen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingresos", is(40000)))
                .andExpect(jsonPath("$.gastos", is(18500)))
                .andExpect(jsonPath("$.saldo", is(21500)));
    }
}
