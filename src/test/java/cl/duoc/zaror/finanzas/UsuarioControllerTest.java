package cl.duoc.zaror.finanzas;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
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

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UsuarioControllerTest {

    @Autowired
    private MockMvc mvc;

    private static String usuario(String login, String clave, String nombre, String rol) {
        return "{\"nombreUsuario\":\"" + login + "\",\"clave\":\"" + clave
                + "\",\"nombre\":\"" + nombre + "\",\"rol\":\"" + rol + "\"}";
    }

    /** Crea un usuario y devuelve su id. */
    private String crear(String login, String rol) throws Exception {
        String respuesta = mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content(usuario(login, "1234", "Nombre " + login, rol)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return respuesta.replaceAll(".*\"id\":(\\d+).*", "$1");
    }

    private String edicion(String nombre, String rol, String nuevaClave) {
        String clave = nuevaClave == null ? "null" : "\"" + nuevaClave + "\"";
        return "{\"nombre\":\"" + nombre + "\",\"rol\":\"" + rol + "\",\"nuevaClave\":" + clave + "}";
    }

    @Test
    void sinUsuariosLaListaEstaVacia() throws Exception {
        mvc.perform(get("/api/usuarios")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void crearDevuelve201() throws Exception {
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content(usuario("vecina1", "1234", "Vecina Demo", "VECINO")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombreUsuario", is("vecina1")))
                .andExpect(jsonPath("$.rol", is("VECINO")));
    }

    @Test
    void nombreDeUsuarioRepetidoDa409() throws Exception {
        crear("vecina1", "VECINO");
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content(usuario("vecina1", "9999", "Otra persona", "VECINO")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", is("Ese nombre de usuario ya está en uso")));
    }

    @Test
    void nombreDeUsuarioInvalidoDa400() throws Exception {
        for (String malo : new String[] {"abc", "Con Espacios", "MAYUSCULAS", "a".repeat(21)}) {
            mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                            .content(usuario(malo, "1234", "Nombre", "VECINO")))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void claveCortaDa400() throws Exception {
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content(usuario("vecina1", "123", "Nombre", "VECINO")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rolDesconocidoDa400() throws Exception {
        mvc.perform(post("/api/usuarios").contentType(MediaType.APPLICATION_JSON)
                        .content(usuario("vecina1", "1234", "Nombre", "PRESIDENTE")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscarUnIdInexistenteDa404() throws Exception {
        mvc.perform(get("/api/usuarios/9999")).andExpect(status().isNotFound());
    }

    @Test
    void editarCambiaNombreYRolYConservaLaClaveSiVieneVacia() throws Exception {
        String id = crear("vecina1", "VECINO");
        mvc.perform(put("/api/usuarios/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(edicion("Nuevo Nombre", "TESORERIA", null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre", is("Nuevo Nombre")))
                .andExpect(jsonPath("$.rol", is("TESORERIA")))
                .andExpect(jsonPath("$.clave", is("1234")));
    }

    @Test
    void editarPuedeCambiarLaClave() throws Exception {
        String id = crear("vecina1", "VECINO");
        mvc.perform(put("/api/usuarios/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(edicion("Nombre", "VECINO", "nueva1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clave", is("nueva1")));
    }

    @Test
    void editarConUnaClaveCortaDa400() throws Exception {
        String id = crear("vecina1", "VECINO");
        mvc.perform(put("/api/usuarios/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(edicion("Nombre", "VECINO", "ab")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void noSePuedeDegradarALaUltimaDirectiva() throws Exception {
        String id = crear("secretaria", "DIRECTIVA");
        mvc.perform(put("/api/usuarios/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(edicion("Secretaria", "VECINO", null)))
                .andExpect(status().isConflict());
    }

    @Test
    void sePuedeDegradarUnaDirectivaSiHayOtra() throws Exception {
        String id = crear("secretaria", "DIRECTIVA");
        crear("presidente", "DIRECTIVA");
        mvc.perform(put("/api/usuarios/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(edicion("Secretaria", "VECINO", null)))
                .andExpect(status().isOk());
    }

    @Test
    void noSePuedeEliminarALaUltimaDirectiva() throws Exception {
        String id = crear("secretaria", "DIRECTIVA");
        mvc.perform(delete("/api/usuarios/" + id)).andExpect(status().isConflict());
    }

    @Test
    void sePuedeEliminarUnVecino() throws Exception {
        String id = crear("vecina1", "VECINO");
        mvc.perform(delete("/api/usuarios/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/usuarios/" + id)).andExpect(status().isNotFound());
    }

    // ---------- login ----------

    @Test
    void loginCorrectoDevuelveElUsuarioSinClave() throws Exception {
        crear("tesorero", "TESORERIA");
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"tesorero\",\"clave\":\"1234\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol", is("TESORERIA")))
                .andExpect(jsonPath("$.clave", nullValue()));
    }

    @Test
    void loginIgnoraMayusculasEnElNombreDeUsuario() throws Exception {
        crear("tesorero", "TESORERIA");
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\" Tesorero \",\"clave\":\"1234\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void loginConClaveIncorrectaDa401() throws Exception {
        crear("tesorero", "TESORERIA");
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"tesorero\",\"clave\":\"0000\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void loginConUsuarioInexistenteDa401() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"nadie\",\"clave\":\"1234\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginSinDatosDa400() throws Exception {
        mvc.perform(post("/api/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }
}
