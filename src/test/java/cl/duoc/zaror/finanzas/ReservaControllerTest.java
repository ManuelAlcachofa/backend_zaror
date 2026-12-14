package cl.duoc.zaror.finanzas;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservaControllerTest {

    @Autowired
    private MockMvc mvc;

    private static String reserva(String fecha, String inicio, String fin, String motivo, String estado) {
        return "{\"nombreUsuario\":\"vecina1\",\"vecino\":\"Vecina Demo\",\"fecha\":\"" + fecha
                + "\",\"horaInicio\":\"" + inicio + "\",\"horaFin\":\"" + fin
                + "\",\"motivo\":\"" + motivo + "\",\"estado\":\"" + estado + "\"}";
    }

    private static String edicion(String fecha, String inicio, String fin, String motivo) {
        return reserva(fecha, inicio, fin, motivo, "PENDIENTE");
    }

    private String crear(String json) throws Exception {
        String respuesta = mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");
    }

    private String cuerpoEstado(String estado) {
        return "{\"estado\":\"" + estado + "\"}";
    }

    @Test
    void sinReservasLaListaEstaVacia() throws Exception {
        mvc.perform(get("/api/reservas")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void crearDevuelve201() throws Exception {
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                        .content(reserva("2026-12-05", "15:00", "20:00", "Cumpleaños", "PENDIENTE")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.estado", is("PENDIENTE")));
    }

    @Test
    void sinEstadoLaReservaQuedaPendiente() throws Exception {
        String json = "{\"nombreUsuario\":\"vecina1\",\"vecino\":\"Vecina\",\"fecha\":\"2026-12-05\","
                + "\"horaInicio\":\"15:00\",\"horaFin\":\"20:00\",\"motivo\":\"Cumpleaños\"}";
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado", is("PENDIENTE")));
    }

    @Test
    void laListaVieneOrdenadaPorFechaYHora() throws Exception {
        crear(reserva("2026-12-12", "10:00", "14:00", "B", "PENDIENTE"));
        crear(reserva("2026-12-05", "18:00", "20:00", "C", "PENDIENTE"));
        crear(reserva("2026-12-05", "09:00", "12:00", "A", "PENDIENTE"));
        mvc.perform(get("/api/reservas"))
                .andExpect(jsonPath("$[0].motivo", is("A")))
                .andExpect(jsonPath("$[1].motivo", is("C")))
                .andExpect(jsonPath("$[2].motivo", is("B")));
    }

    @Test
    void horaDeTerminoAnteriorALaDeInicioDa400() throws Exception {
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                        .content(reserva("2026-12-05", "20:00", "15:00", "X", "PENDIENTE")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void horaDeTerminoIgualALaDeInicioDa400() throws Exception {
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                        .content(reserva("2026-12-05", "15:00", "15:00", "X", "PENDIENTE")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void formatoDeFechaOHoraIncorrectoDa400() throws Exception {
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                        .content(reserva("05/12/2026", "15:00", "20:00", "X", "PENDIENTE")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                        .content(reserva("2026-12-05", "25:00", "26:00", "X", "PENDIENTE")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void motivoVacioDa400() throws Exception {
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                        .content(reserva("2026-12-05", "15:00", "20:00", "  ", "PENDIENTE")))
                .andExpect(status().isBadRequest());
    }

    // ---------- solapes ----------

    @Test
    void noSeCreaUnaReservaQueSeSolapaConUnaConfirmada() throws Exception {
        crear(reserva("2026-12-05", "15:00", "20:00", "Cumpleaños", "CONFIRMADA"));
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                        .content(reserva("2026-12-05", "19:00", "22:00", "Otra", "PENDIENTE")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("Ya existe un arriendo confirmado en ese horario")));
    }

    @Test
    void horariosQueSoloSeTocanNoSeSolapan() throws Exception {
        crear(reserva("2026-12-05", "15:00", "20:00", "Cumpleaños", "CONFIRMADA"));
        crear(reserva("2026-12-05", "20:00", "22:00", "Seguida", "PENDIENTE"));
    }

    @Test
    void elMismoHorarioOtroDiaNoEsConflicto() throws Exception {
        crear(reserva("2026-12-05", "15:00", "20:00", "Cumpleaños", "CONFIRMADA"));
        crear(reserva("2026-12-06", "15:00", "20:00", "Otro día", "PENDIENTE"));
    }

    @Test
    void unaPendienteNoBloqueaAOtra() throws Exception {
        crear(reserva("2026-12-05", "15:00", "20:00", "Primera", "PENDIENTE"));
        crear(reserva("2026-12-05", "16:00", "19:00", "Segunda", "PENDIENTE"));
    }

    @Test
    void unaReservaRechazadaPuedeCruzarseConUnaConfirmada() throws Exception {
        crear(reserva("2026-12-05", "15:00", "20:00", "Cumpleaños", "CONFIRMADA"));
        crear(reserva("2026-12-05", "16:00", "19:00", "Rechazada", "RECHAZADA"));
    }

    // ---------- estado ----------

    @Test
    void confirmarCambiaElEstado() throws Exception {
        String id = crear(reserva("2026-12-05", "15:00", "20:00", "Cumpleaños", "PENDIENTE"));
        mvc.perform(patch("/api/reservas/" + id + "/estado").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoEstado("CONFIRMADA")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("CONFIRMADA")));
    }

    @Test
    void noSePuedeConfirmarUnaQueSeSolapaConOtraConfirmada() throws Exception {
        crear(reserva("2026-12-05", "15:00", "20:00", "Primera", "CONFIRMADA"));
        String id = crear(reserva("2026-12-05", "18:00", "21:00", "Segunda", "PENDIENTE"));
        mvc.perform(patch("/api/reservas/" + id + "/estado").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoEstado("CONFIRMADA")))
                .andExpect(status().isConflict());
    }

    @Test
    void sePuedeRechazarSiempre() throws Exception {
        crear(reserva("2026-12-05", "15:00", "20:00", "Primera", "CONFIRMADA"));
        String id = crear(reserva("2026-12-05", "18:00", "21:00", "Segunda", "PENDIENTE"));
        mvc.perform(patch("/api/reservas/" + id + "/estado").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoEstado("RECHAZADA")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("RECHAZADA")));
    }

    @Test
    void reconfirmarLaMismaReservaNoChocaConsigoMisma() throws Exception {
        String id = crear(reserva("2026-12-05", "15:00", "20:00", "Cumpleaños", "CONFIRMADA"));
        mvc.perform(patch("/api/reservas/" + id + "/estado").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoEstado("CONFIRMADA")))
                .andExpect(status().isOk());
    }

    @Test
    void estadoDesconocidoDa400() throws Exception {
        String id = crear(reserva("2026-12-05", "15:00", "20:00", "X", "PENDIENTE"));
        mvc.perform(patch("/api/reservas/" + id + "/estado").contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpoEstado("ANULADA")))
                .andExpect(status().isBadRequest());
    }

    // ---------- editar y eliminar ----------

    @Test
    void editarCambiaLosDatosYVuelveAPendiente() throws Exception {
        String id = crear(reserva("2026-12-05", "15:00", "20:00", "Cumpleaños", "CONFIRMADA"));
        mvc.perform(put("/api/reservas/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(edicion("2026-12-06", "10:00", "12:00", "Reunión")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fecha", is("2026-12-06")))
                .andExpect(jsonPath("$.motivo", is("Reunión")))
                .andExpect(jsonPath("$.estado", is("PENDIENTE")));
    }

    @Test
    void editarNoChocaConLaPropiaReserva() throws Exception {
        String id = crear(reserva("2026-12-05", "15:00", "20:00", "Cumpleaños", "CONFIRMADA"));
        mvc.perform(put("/api/reservas/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(edicion("2026-12-05", "16:00", "19:00", "Más corto")))
                .andExpect(status().isOk());
    }

    @Test
    void editarHaciaUnHorarioOcupadoDa409() throws Exception {
        crear(reserva("2026-12-05", "15:00", "20:00", "Primera", "CONFIRMADA"));
        String id = crear(reserva("2026-12-06", "15:00", "20:00", "Segunda", "PENDIENTE"));
        mvc.perform(put("/api/reservas/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(edicion("2026-12-05", "16:00", "18:00", "Segunda")))
                .andExpect(status().isConflict());
    }

    @Test
    void buscarUnIdInexistenteDa404() throws Exception {
        mvc.perform(get("/api/reservas/9999")).andExpect(status().isNotFound());
    }

    @Test
    void eliminarDa204YLuegoNoExiste() throws Exception {
        String id = crear(reserva("2026-12-05", "15:00", "20:00", "X", "PENDIENTE"));
        mvc.perform(delete("/api/reservas/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/reservas/" + id)).andExpect(status().isNotFound());
    }
}
