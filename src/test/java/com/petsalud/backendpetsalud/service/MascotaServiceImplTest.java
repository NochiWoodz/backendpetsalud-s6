package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas de MascotaServiceImpl con repositorios simulados (Mockito). */
@ExtendWith(MockitoExtension.class)
class MascotaServiceImplTest {

    @Mock
    private MascotaRepository mascotaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MascotaServiceImpl mascotaService;

    private Usuario cliente() {
        return Usuario.builder().id(1L).email("ana@petsalud.cl").nombre("Ana").rol(Rol.CLIENTE).build();
    }

    private Mascota mascota() {
        return Mascota.builder().nombre("Rex").especie("Perro").raza("Mestizo").sexo("M").build();
    }

    @Test
    @DisplayName("registrarMascota_propietarioCliente_asignaPropietarioYGuarda")
    void registrarMascota_propietarioCliente_asignaPropietarioYGuarda() {
        Usuario dueno = cliente();
        Mascota nueva = mascota();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(dueno));
        when(mascotaRepository.save(nueva)).thenReturn(nueva);

        Mascota resultado = mascotaService.registrarMascota(nueva, 1L);

        assertSame(dueno, resultado.getPropietario());
        verify(mascotaRepository).save(nueva);
    }

    @Test
    @DisplayName("registrarMascota_propietarioInexistente_lanzaExcepcion")
    void registrarMascota_propietarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> mascotaService.registrarMascota(mascota(), 1L));
        assertEquals("Propietario no encontrado", ex.getMessage());
        verify(mascotaRepository, never()).save(any());
    }

    @Test
    @DisplayName("registrarMascota_propietarioSinRolCliente_lanzaExcepcion")
    void registrarMascota_propietarioSinRolCliente_lanzaExcepcion() {
        Usuario vet = cliente();
        vet.setRol(Rol.VETERINARIO);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(vet));

        assertThrows(IllegalArgumentException.class, () -> mascotaService.registrarMascota(mascota(), 1L));
        verify(mascotaRepository, never()).save(any());
    }

    @Test
    @DisplayName("registrarMascota_mascotaInvalidaONula_lanzaExcepcionSinConsultar")
    void registrarMascota_mascotaInvalidaONula_lanzaExcepcionSinConsultar() {
        Mascota sinNombre = Mascota.builder().especie("Perro").build();

        assertThrows(IllegalArgumentException.class, () -> mascotaService.registrarMascota(sinNombre, 1L));
        assertThrows(IllegalArgumentException.class, () -> mascotaService.registrarMascota(null, 1L));
        verifyNoInteractions(usuarioRepository, mascotaRepository);
    }

    @Test
    @DisplayName("obtenerMascotaPorId_idExistente_retornaMascota")
    void obtenerMascotaPorId_idExistente_retornaMascota() {
        Mascota m = mascota();
        when(mascotaRepository.findById(5L)).thenReturn(Optional.of(m));

        assertSame(m, mascotaService.obtenerMascotaPorId(5L).orElseThrow());
    }

    @Test
    @DisplayName("actualizarMascota_idExistente_copiaCamposYGuarda")
    void actualizarMascota_idExistente_copiaCamposYGuarda() {
        Mascota existente = mascota();
        Mascota cambios = Mascota.builder().nombre("Max").especie("Gato").raza("Siames")
                .fechaNacimiento(LocalDate.of(2020, 1, 15)).sexo("H").build();
        when(mascotaRepository.findById(5L)).thenReturn(Optional.of(existente));
        when(mascotaRepository.save(existente)).thenReturn(existente);

        Mascota resultado = mascotaService.actualizarMascota(5L, cambios);

        assertEquals("Max", resultado.getNombre());
        assertEquals("Gato", resultado.getEspecie());
        assertEquals("Siames", resultado.getRaza());
        assertEquals(LocalDate.of(2020, 1, 15), resultado.getFechaNacimiento());
        assertEquals("H", resultado.getSexo());
    }

    @Test
    @DisplayName("actualizarMascota_idInexistente_lanzaExcepcion")
    void actualizarMascota_idInexistente_lanzaExcepcion() {
        when(mascotaRepository.findById(5L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> mascotaService.actualizarMascota(5L, mascota()));
        assertEquals("Mascota no encontrada", ex.getMessage());
    }

    @Test
    @DisplayName("eliminarYListar_delegaEnRepositorio")
    void eliminarYListar_delegaEnRepositorio() {
        List<Mascota> lista = List.of(mascota());
        when(mascotaRepository.findByPropietarioId(1L)).thenReturn(lista);

        mascotaService.eliminarMascota(5L);

        verify(mascotaRepository).deleteById(5L);
        assertSame(lista, mascotaService.listarMascotasPorPropietario(1L));
    }
}
