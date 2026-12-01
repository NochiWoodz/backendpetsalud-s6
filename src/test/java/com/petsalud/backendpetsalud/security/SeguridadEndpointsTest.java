package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.controller.CitaController;
import com.petsalud.backendpetsalud.controller.ExpedienteMedicoController;
import com.petsalud.backendpetsalud.controller.ProductoController;
import com.petsalud.backendpetsalud.controller.UsuarioController;
import com.petsalud.backendpetsalud.service.CitaService;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;
import com.petsalud.backendpetsalud.service.ProductoService;
import com.petsalud.backendpetsalud.service.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Valida la autenticacion y la autorizacion por rol de la API sin base de datos: se carga solo la
 * capa web con SecurityConfig real y los servicios simulados. Un acceso permitido se reconoce porque
 * NO responde 401 (sin autenticar) ni 403 (sin permiso).
 */
@WebMvcTest(controllers = {ExpedienteMedicoController.class, UsuarioController.class,
        ProductoController.class, CitaController.class})
@Import(SecurityConfig.class)
class SeguridadEndpointsTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private UsuarioDetailsService usuarioDetailsService;
    @MockBean
    private ExpedienteMedicoService expedienteMedicoService;
    @MockBean
    private UsuarioService usuarioService;
    @MockBean
    private ProductoService productoService;
    @MockBean
    private CitaService citaService;

    private void assertPermitido(ResultActions r) throws Exception {
        int s = r.andReturn().getResponse().getStatus();
        assertFalse(s == 401 || s == 403, "Se esperaba acceso permitido pero se obtuvo " + s);
    }

    // ---------- autenticacion ----------

    @Test
    @DisplayName("sinAutenticar_endpointProtegido_responde401")
    void sinAutenticar_endpointProtegido_responde401() throws Exception {
        mvc.perform(get("/api/citas/1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/expedientes/1")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/productos/1")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("registroDeUsuario_sinAutenticar_esPublico")
    void registroDeUsuario_sinAutenticar_esPublico() throws Exception {
        String cuerpo = "{\"email\":\"nuevo@petsalud.cl\",\"password\":\"Clave123!\",\"nombre\":\"Ana\",\"rol\":\"CLIENTE\"}";
        assertPermitido(mvc.perform(post("/api/usuarios/registro")
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)));
    }

    // ---------- expedientes: solo VETERINARIO y ADMIN ----------

    @Test
    @WithMockUser(authorities = "CLIENTE")
    @DisplayName("cliente_consultaExpediente_responde403")
    void cliente_consultaExpediente_responde403() throws Exception {
        mvc.perform(get("/api/expedientes/1")).andExpect(status().isForbidden());
        mvc.perform(get("/api/expedientes/mascota/3")).andExpect(status().isForbidden());
        mvc.perform(delete("/api/expedientes/1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "VETERINARIO")
    @DisplayName("veterinario_consultaExpediente_estaPermitido")
    void veterinario_consultaExpediente_estaPermitido() throws Exception {
        assertPermitido(mvc.perform(get("/api/expedientes/mascota/3")));
        assertPermitido(mvc.perform(get("/api/expedientes/1")));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("admin_consultaExpediente_estaPermitido")
    void admin_consultaExpediente_estaPermitido() throws Exception {
        assertPermitido(mvc.perform(get("/api/expedientes/mascota/3")));
    }

    // ---------- gestion de usuarios: solo ADMIN ----------

    @Test
    @WithMockUser(authorities = {"CLIENTE"})
    @DisplayName("cliente_listaOEliminaUsuarios_responde403")
    void cliente_listaOEliminaUsuarios_responde403() throws Exception {
        mvc.perform(get("/api/usuarios")).andExpect(status().isForbidden());
        mvc.perform(delete("/api/usuarios/1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "VETERINARIO")
    @DisplayName("veterinario_listaUsuarios_responde403")
    void veterinario_listaUsuarios_responde403() throws Exception {
        mvc.perform(get("/api/usuarios")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("admin_listaUsuarios_estaPermitido")
    void admin_listaUsuarios_estaPermitido() throws Exception {
        assertPermitido(mvc.perform(get("/api/usuarios")));
    }

    // ---------- catalogo: escritura solo ADMIN ----------

    @Test
    @WithMockUser(authorities = "CLIENTE")
    @DisplayName("cliente_modificaProductos_responde403_peroPuedeConsultar")
    void cliente_modificaProductos_responde403_peroPuedeConsultar() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/productos/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/productos/1")).andExpect(status().isForbidden());
        assertPermitido(mvc.perform(get("/api/productos")));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    @DisplayName("admin_modificaProductos_estaPermitido")
    void admin_modificaProductos_estaPermitido() throws Exception {
        assertPermitido(mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content("{}")));
        assertPermitido(mvc.perform(delete("/api/productos/1")));
    }

    // ---------- citas: cualquier usuario autenticado ----------

    @Test
    @WithMockUser(authorities = "CLIENTE")
    @DisplayName("cliente_consultaSusCitas_estaPermitido")
    void cliente_consultaSusCitas_estaPermitido() throws Exception {
        assertPermitido(mvc.perform(get("/api/citas/mascota/3")));
    }

    @Test
    @DisplayName("matrizDeRoles_documentada_esConsistente")
    void matrizDeRoles_documentada_esConsistente() {
        // Verificacion trivial de que los nombres de rol usados en las reglas existen en el enum
        for (String nombre : new String[]{"CLIENTE", "VETERINARIO", "ADMIN"}) {
            assertTrue(com.petsalud.backendpetsalud.entity.Rol.esValido(nombre));
        }
    }
}
