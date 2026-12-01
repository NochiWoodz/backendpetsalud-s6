package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas de ExpedienteMedicoServiceImpl con repositorios simulados. */
@ExtendWith(MockitoExtension.class)
class ExpedienteMedicoServiceImplTest {

    @Mock
    private ExpedienteMedicoRepository expedienteRepository;
    @Mock
    private MascotaRepository mascotaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ExpedienteMedicoServiceImpl service;

    private Mascota mascota;
    private Usuario veterinario;

    @BeforeEach
    void setUp() {
        mascota = Mascota.builder().id(3L).nombre("Rex").especie("Perro").build();
        veterinario = Usuario.builder().id(2L).email("vet@petsalud.cl").nombre("Vet").rol(Rol.VETERINARIO).build();
    }

    private ExpedienteMedico registro(String diagnostico) {
        return ExpedienteMedico.builder().descripcion("Control").diagnostico(diagnostico).tratamiento("Reposo").build();
    }

    @Test
    @DisplayName("agregarRegistro_datosCompletos_asociaMascotaVeterinarioYFecha")
    void agregarRegistro_datosCompletos_asociaMascotaVeterinarioYFecha() {
        ExpedienteMedico r = registro("Sano");
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(expedienteRepository.save(r)).thenReturn(r);

        ExpedienteMedico guardado = service.agregarRegistro(3L, 2L, r);

        assertSame(mascota, guardado.getMascota());
        assertSame(veterinario, guardado.getVeterinario());
        assertNotNull(guardado.getFecha());
        verify(expedienteRepository).save(r);
    }

    @Test
    @DisplayName("agregarRegistro_mascotaInexistente_lanzaExcepcion")
    void agregarRegistro_mascotaInexistente_lanzaExcepcion() {
        when(mascotaRepository.findById(3L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.agregarRegistro(3L, 2L, registro("Sano")));
        assertEquals("Mascota no encontrada", ex.getMessage());
        verify(expedienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("agregarRegistro_veterinarioInexistente_lanzaExcepcion")
    void agregarRegistro_veterinarioInexistente_lanzaExcepcion() {
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.agregarRegistro(3L, 2L, registro("Sano")));
        assertEquals("Veterinario no encontrado", ex.getMessage());
    }

    @Test
    @DisplayName("agregarRegistro_usuarioSinRolVeterinario_lanzaExcepcion")
    void agregarRegistro_usuarioSinRolVeterinario_lanzaExcepcion() {
        veterinario.setRol(Rol.CLIENTE);
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.agregarRegistro(3L, 2L, registro("Sano")));
        assertTrue(ex.getMessage().contains("VETERINARIO"));
        verify(expedienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("agregarRegistro_registroIncompleto_lanzaExcepcionYNoGuarda")
    void agregarRegistro_registroIncompleto_lanzaExcepcionYNoGuarda() {
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));

        assertThrows(IllegalArgumentException.class, () -> service.agregarRegistro(3L, 2L, registro(" ")));
        verify(expedienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("agregarRegistro_registroNulo_lanzaExcepcion")
    void agregarRegistro_registroNulo_lanzaExcepcion() {
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));

        assertThrows(IllegalArgumentException.class, () -> service.agregarRegistro(3L, 2L, null));
        verify(expedienteRepository, never()).save(any());
    }

    @Test
    @DisplayName("consultasYEliminacion_delegaEnRepositorio")
    void consultasYEliminacion_delegaEnRepositorio() {
        ExpedienteMedico r = registro("Sano");
        when(expedienteRepository.findById(9L)).thenReturn(Optional.of(r));
        when(expedienteRepository.findByMascotaId(3L)).thenReturn(List.of(r));

        assertSame(r, service.obtenerRegistroPorId(9L).orElseThrow());
        assertEquals(1, service.listarRegistrosPorMascota(3L).size());
        service.eliminarRegistro(9L);
        verify(expedienteRepository).deleteById(9L);
    }
}
