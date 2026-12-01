package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas de UsuarioServiceImpl con el repositorio simulado (Mockito): sin base de datos. */
@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuario(String email) {
        return Usuario.builder().id(1L).email(email).password("pw").nombre("Ana").apellido("Soto")
                .direccion("Av. Siempre Viva 742").telefono("999").rol(Rol.CLIENTE).build();
    }

    @Test
    @DisplayName("registrarUsuario_emailNuevo_guardaYRetornaUsuario")
    void registrarUsuario_emailNuevo_guardaYRetornaUsuario() {
        Usuario nuevo = usuario("ana@petsalud.cl");
        when(usuarioRepository.findByEmail("ana@petsalud.cl")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pw")).thenReturn("$2a$10$hashSimulado");
        when(usuarioRepository.save(nuevo)).thenReturn(nuevo);

        Usuario resultado = usuarioService.registrarUsuario(nuevo);

        assertSame(nuevo, resultado);
        // La contrasena se almacena cifrada, nunca en texto plano
        assertEquals("$2a$10$hashSimulado", resultado.getPassword());
        verify(passwordEncoder).encode("pw");
        verify(usuarioRepository).save(nuevo);
    }

    @Test
    @DisplayName("registrarUsuario_passwordVacia_lanzaExcepcionYNoGuarda")
    void registrarUsuario_passwordVacia_lanzaExcepcionYNoGuarda() {
        Usuario sinClave = usuario("ana@petsalud.cl");
        sinClave.setPassword(" ");
        when(usuarioRepository.findByEmail("ana@petsalud.cl")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> usuarioService.registrarUsuario(sinClave));
        verify(usuarioRepository, never()).save(any(Usuario.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    @DisplayName("registrarUsuario_emailExistente_lanzaExcepcionYNoGuarda")
    void registrarUsuario_emailExistente_lanzaExcepcionYNoGuarda() {
        Usuario existente = usuario("ana@petsalud.cl");
        when(usuarioRepository.findByEmail("ana@petsalud.cl")).thenReturn(Optional.of(existente));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(usuario("ana@petsalud.cl")));

        assertEquals("El email ya está registrado", ex.getMessage());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("obtenerUsuarioPorId_existente_retornaUsuario")
    void obtenerUsuarioPorId_existente_retornaUsuario() {
        Usuario u = usuario("ana@petsalud.cl");
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));

        Optional<Usuario> resultado = usuarioService.obtenerUsuarioPorId(1L);

        assertTrue(resultado.isPresent());
        assertSame(u, resultado.get());
    }

    @Test
    @DisplayName("obtenerUsuarioPorId_inexistente_retornaVacio")
    void obtenerUsuarioPorId_inexistente_retornaVacio() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertTrue(usuarioService.obtenerUsuarioPorId(99L).isEmpty());
    }

    @Test
    @DisplayName("obtenerUsuarioPorEmail_existente_retornaUsuario")
    void obtenerUsuarioPorEmail_existente_retornaUsuario() {
        Usuario u = usuario("ana@petsalud.cl");
        when(usuarioRepository.findByEmail("ana@petsalud.cl")).thenReturn(Optional.of(u));

        assertSame(u, usuarioService.obtenerUsuarioPorEmail("ana@petsalud.cl").orElseThrow());
    }

    @Test
    @DisplayName("actualizarUsuario_existente_actualizaDatosPeroNoEmailNiPassword")
    void actualizarUsuario_existente_actualizaDatosPeroNoEmailNiPassword() {
        Usuario guardado = usuario("ana@petsalud.cl");
        Usuario cambios = Usuario.builder().email("otro@correo.cl").password("otra").nombre("Ana María")
                .apellido("Soto Díaz").telefono("111").direccion("Nueva 123").build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(guardado));
        when(usuarioRepository.save(guardado)).thenReturn(guardado);

        Usuario resultado = usuarioService.actualizarUsuario(1L, cambios);

        assertAll(
                () -> assertEquals("Ana María", resultado.getNombre()),
                () -> assertEquals("Soto Díaz", resultado.getApellido()),
                () -> assertEquals("111", resultado.getTelefono()),
                () -> assertEquals("Nueva 123", resultado.getDireccion()),
                // por seguridad no se actualizan email ni password
                () -> assertEquals("ana@petsalud.cl", resultado.getEmail()),
                () -> assertEquals("pw", resultado.getPassword())
        );
    }

    @Test
    @DisplayName("actualizarUsuario_inexistente_lanzaExcepcion")
    void actualizarUsuario_inexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
        Usuario cambios = usuario("x@x.cl");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> usuarioService.actualizarUsuario(99L, cambios));

        assertEquals("Usuario no encontrado", ex.getMessage());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    @DisplayName("eliminarUsuario_delegaEnElRepositorio")
    void eliminarUsuario_delegaEnElRepositorio() {
        usuarioService.eliminarUsuario(5L);

        verify(usuarioRepository, times(1)).deleteById(5L);
    }

    @Test
    @DisplayName("listarUsuarios_retornaTodosLosUsuarios")
    void listarUsuarios_retornaTodosLosUsuarios() {
        List<Usuario> usuarios = List.of(usuario("a@a.cl"), usuario("b@b.cl"));
        when(usuarioRepository.findAll()).thenReturn(usuarios);

        assertEquals(2, usuarioService.listarUsuarios().size());
    }
}
