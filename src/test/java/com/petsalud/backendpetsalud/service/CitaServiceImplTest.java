package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas de CitaServiceImpl con repositorios simulados (Mockito). */
@ExtendWith(MockitoExtension.class)
class CitaServiceImplTest {

    @Mock
    private CitaRepository citaRepository;
    @Mock
    private MascotaRepository mascotaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    private static final LocalDateTime FECHA = LocalDateTime.of(2026, 12, 1, 10, 30);

    private Usuario dueno;
    private Usuario veterinario;
    private Mascota mascota;

    @BeforeEach
    void setUp() {
        dueno = Usuario.builder().id(1L).email("ana@petsalud.cl").nombre("Ana").rol(Rol.CLIENTE).build();
        veterinario = Usuario.builder().id(2L).email("vet@petsalud.cl").nombre("Vet").rol(Rol.VETERINARIO).build();
        mascota = Mascota.builder().id(3L).nombre("Rex").especie("Perro").propietario(dueno).build();
    }

    @Test
    @DisplayName("agendarCita_datosValidos_guardaCitaAgendada")
    void agendarCita_datosValidos_guardaCitaAgendada() {
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.existsByVeterinarioIdAndFechaHoraAndEstadoNot(2L, FECHA, Cita.ESTADO_CANCELADA)).thenReturn(false);
        when(citaRepository.save(any(Cita.class))).thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.agendarCita(3L, 2L, FECHA, "Vacuna");

        ArgumentCaptor<Cita> captor = ArgumentCaptor.forClass(Cita.class);
        verify(citaRepository).save(captor.capture());
        Cita guardada = captor.getValue();
        assertEquals(Cita.ESTADO_AGENDADA, guardada.getEstado());
        assertSame(mascota, guardada.getMascota());
        assertSame(veterinario, guardada.getVeterinario());
        assertEquals(FECHA, guardada.getFechaHora());
        assertEquals("Vacuna", resultado.getMotivo());
    }

    @Test
    @DisplayName("agendarCita_fechaNula_lanzaExcepcionSinConsultarRepositorios")
    void agendarCita_fechaNula_lanzaExcepcionSinConsultarRepositorios() {
        assertThrows(IllegalArgumentException.class, () -> citaService.agendarCita(3L, 2L, null, "x"));
        verifyNoInteractions(citaRepository, mascotaRepository, usuarioRepository);
    }

    @Test
    @DisplayName("agendarCita_mascotaInexistente_lanzaExcepcion")
    void agendarCita_mascotaInexistente_lanzaExcepcion() {
        when(mascotaRepository.findById(3L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(3L, 2L, FECHA, "x"));
        assertEquals("Mascota no encontrada", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    @DisplayName("agendarCita_veterinarioInexistente_lanzaExcepcion")
    void agendarCita_veterinarioInexistente_lanzaExcepcion() {
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(3L, 2L, FECHA, "x"));
        assertEquals("Veterinario no encontrado", ex.getMessage());
        verify(citaRepository, never()).save(any());
    }

    @Test
    @DisplayName("agendarCita_usuarioSinRolVeterinario_lanzaExcepcion")
    void agendarCita_usuarioSinRolVeterinario_lanzaExcepcion() {
        veterinario.setRol(Rol.CLIENTE);
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(3L, 2L, FECHA, "x"));
        assertTrue(ex.getMessage().contains("VETERINARIO"));
        verify(citaRepository, never()).save(any());
    }

    @Test
    @DisplayName("agendarCita_veterinarioConDatosIncompletos_lanzaExcepcion")
    void agendarCita_veterinarioConDatosIncompletos_lanzaExcepcion() {
        veterinario.setNombre(" ");
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));

        assertThrows(IllegalArgumentException.class, () -> citaService.agendarCita(3L, 2L, FECHA, "x"));
        verify(citaRepository, never()).save(any());
    }

    @Test
    @DisplayName("agendarCita_mascotaSinPropietario_lanzaExcepcion")
    void agendarCita_mascotaSinPropietario_lanzaExcepcion() {
        mascota.setPropietario(null);
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(3L, 2L, FECHA, "x"));
        assertTrue(ex.getMessage().contains("propietario"));
        verify(citaRepository, never()).save(any());
    }

    @Test
    @DisplayName("agendarCita_horarioOcupado_lanzaExcepcion")
    void agendarCita_horarioOcupado_lanzaExcepcion() {
        when(mascotaRepository.findById(3L)).thenReturn(Optional.of(mascota));
        when(usuarioRepository.findById(2L)).thenReturn(Optional.of(veterinario));
        when(citaRepository.existsByVeterinarioIdAndFechaHoraAndEstadoNot(2L, FECHA, Cita.ESTADO_CANCELADA)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.agendarCita(3L, 2L, FECHA, "x"));
        assertTrue(ex.getMessage().contains("horario"));
        verify(citaRepository, never()).save(any());
    }

    @Test
    @DisplayName("obtenerCitaPorId_citaExistente_retornaOptionalConCita")
    void obtenerCitaPorId_citaExistente_retornaOptionalConCita() {
        Cita cita = Cita.builder().id(9L).build();
        when(citaRepository.findById(9L)).thenReturn(Optional.of(cita));

        assertSame(cita, citaService.obtenerCitaPorId(9L).orElseThrow());
    }

    @Test
    @DisplayName("actualizarEstadoCita_estadoValido_actualizaYGuarda")
    void actualizarEstadoCita_estadoValido_actualizaYGuarda() {
        Cita cita = Cita.builder().id(9L).estado(Cita.ESTADO_AGENDADA).build();
        when(citaRepository.findById(9L)).thenReturn(Optional.of(cita));
        when(citaRepository.save(cita)).thenReturn(cita);

        Cita resultado = citaService.actualizarEstadoCita(9L, Cita.ESTADO_COMPLETADA);

        assertEquals(Cita.ESTADO_COMPLETADA, resultado.getEstado());
        verify(citaRepository).save(cita);
    }

    @Test
    @DisplayName("actualizarEstadoCita_estadoInvalido_lanzaExcepcionSinConsultar")
    void actualizarEstadoCita_estadoInvalido_lanzaExcepcionSinConsultar() {
        assertThrows(IllegalArgumentException.class, () -> citaService.actualizarEstadoCita(9L, "Pendiente"));
        verifyNoInteractions(citaRepository);
    }

    @Test
    @DisplayName("actualizarEstadoCita_citaInexistente_lanzaExcepcion")
    void actualizarEstadoCita_citaInexistente_lanzaExcepcion() {
        when(citaRepository.findById(9L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> citaService.actualizarEstadoCita(9L, Cita.ESTADO_CANCELADA));
        assertEquals("Cita no encontrada", ex.getMessage());
    }

    @Test
    @DisplayName("cancelarCita_idValido_eliminaPorId")
    void cancelarCita_idValido_eliminaPorId() {
        citaService.cancelarCita(9L);
        verify(citaRepository).deleteById(9L);
    }

    @Test
    @DisplayName("listados_delegaEnRepositorio_retornaListasDelRepositorio")
    void listados_delegaEnRepositorio_retornaListasDelRepositorio() {
        List<Cita> citas = List.of(Cita.builder().id(1L).build());
        LocalDateTime fin = FECHA.plusDays(1);
        when(citaRepository.findByMascotaId(3L)).thenReturn(citas);
        when(citaRepository.findByVeterinarioId(2L)).thenReturn(citas);
        when(citaRepository.findByFechaHoraBetween(FECHA, fin)).thenReturn(citas);

        assertSame(citas, citaService.listarCitasPorMascota(3L));
        assertSame(citas, citaService.listarCitasPorVeterinario(2L));
        assertSame(citas, citaService.listarCitasEntreFechas(FECHA, fin));
    }
}
