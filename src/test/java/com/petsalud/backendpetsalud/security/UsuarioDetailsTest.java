package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/** Pruebas de la capa de autenticacion: UserDetails, UserDetailsService y cifrado BCrypt. */
@ExtendWith(MockitoExtension.class)
class UsuarioDetailsTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioDetailsService detailsService;

    private Usuario usuario(Rol rol) {
        return Usuario.builder().id(1L).email("ana@petsalud.cl").password("hash").nombre("Ana").rol(rol).build();
    }

    @ParameterizedTest
    @EnumSource(Rol.class)
    @DisplayName("getAuthorities_segunRol_exponeElNombreDelRol")
    void getAuthorities_segunRol_exponeElNombreDelRol(Rol rol) {
        UsuarioDetails details = new UsuarioDetails(usuario(rol));

        assertEquals(1, details.getAuthorities().size());
        GrantedAuthority authority = details.getAuthorities().iterator().next();
        assertEquals(rol.name(), authority.getAuthority());
    }

    @Test
    @DisplayName("usuarioDetails_datosYEstadoDeCuenta_correctos")
    void usuarioDetails_datosYEstadoDeCuenta_correctos() {
        UsuarioDetails details = new UsuarioDetails(usuario(Rol.CLIENTE));

        assertEquals("ana@petsalud.cl", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertTrue(details.isEnabled());
        assertTrue(details.isAccountNonExpired());
        assertTrue(details.isAccountNonLocked());
        assertTrue(details.isCredentialsNonExpired());
    }

    @Test
    @DisplayName("loadUserByUsername_emailRegistrado_retornaDetallesConRol")
    void loadUserByUsername_emailRegistrado_retornaDetallesConRol() {
        when(usuarioRepository.findByEmail("ana@petsalud.cl")).thenReturn(Optional.of(usuario(Rol.VETERINARIO)));

        UserDetails details = detailsService.loadUserByUsername("ana@petsalud.cl");

        assertEquals("ana@petsalud.cl", details.getUsername());
        assertEquals("VETERINARIO", details.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    @DisplayName("loadUserByUsername_emailInexistente_lanzaUsernameNotFoundException")
    void loadUserByUsername_emailInexistente_lanzaUsernameNotFoundException() {
        when(usuarioRepository.findByEmail("nadie@petsalud.cl")).thenReturn(Optional.empty());

        UsernameNotFoundException ex = assertThrows(UsernameNotFoundException.class,
                () -> detailsService.loadUserByUsername("nadie@petsalud.cl"));
        assertTrue(ex.getMessage().contains("nadie@petsalud.cl"));
    }

    @Test
    @DisplayName("passwordEncoder_bcrypt_noGuardaTextoPlanoYVerificaCorrectamente")
    void passwordEncoder_bcrypt_noGuardaTextoPlanoYVerificaCorrectamente() {
        var encoder = new SecurityConfig().passwordEncoder();

        String hash = encoder.encode("Clave123!");

        assertInstanceOf(BCryptPasswordEncoder.class, encoder);
        assertNotEquals("Clave123!", hash);
        assertTrue(hash.startsWith("$2"));
        assertTrue(encoder.matches("Clave123!", hash));
        assertFalse(encoder.matches("otraClave", hash));
        // Dos cifrados de la misma clave difieren (sal aleatoria)
        assertNotEquals(hash, encoder.encode("Clave123!"));
    }

    @Test
    @DisplayName("usuario_toStringYJson_noExponenPassword")
    void usuario_toStringYJson_noExponenPassword() throws Exception {
        Usuario u = usuario(Rol.CLIENTE);
        u.setPassword("secreto-que-no-debe-salir");

        assertFalse(u.toString().contains("secreto-que-no-debe-salir"));
        String json = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(u);
        assertFalse(json.contains("secreto-que-no-debe-salir"));
        assertFalse(json.contains("\"password\""));
    }
}
