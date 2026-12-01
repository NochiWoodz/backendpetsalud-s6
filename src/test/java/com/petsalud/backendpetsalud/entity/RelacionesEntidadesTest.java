package com.petsalud.backendpetsalud.entity;

import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Valida el mapeo JPA de las relaciones del modelo leyendo sus anotaciones por reflexion
 * (sin levantar Spring ni base de datos).
 */
class RelacionesEntidadesTest {

    private Field campo(Class<?> clase, String nombre) throws NoSuchFieldException {
        return clase.getDeclaredField(nombre);
    }

    @ParameterizedTest(name = "{0}.{1} es @ManyToOne con @JoinColumn({2})")
    @CsvSource({
            "Cita, mascota, mascota_id",
            "Cita, veterinario, veterinario_id",
            "ExpedienteMedico, mascota, mascota_id",
            "ExpedienteMedico, veterinario, veterinario_id",
            "Mascota, propietario, usuario_id",
            "Notificacion, usuario, usuario_id",
            "Recompensa, usuario, usuario_id",
            "Venta, usuario, usuario_id"
    })
    @DisplayName("relacionesManyToOne_mapeoCorrecto")
    void relacionesManyToOne_mapeoCorrecto(String entidad, String atributo, String columna) throws Exception {
        Class<?> clase = Class.forName("com.petsalud.backendpetsalud.entity." + entidad);
        Field f = campo(clase, atributo);

        assertNotNull(f.getAnnotation(ManyToOne.class), "Falta @ManyToOne en " + entidad + "." + atributo);
        JoinColumn jc = f.getAnnotation(JoinColumn.class);
        assertNotNull(jc);
        assertEquals(columna, jc.name());
    }

    @ParameterizedTest(name = "{0}.{1} es @OneToMany(mappedBy={2})")
    @CsvSource({
            "Usuario, mascotas, propietario",
            "Usuario, ventas, usuario",
            "Usuario, recompensas, usuario",
            "Usuario, notificaciones, usuario",
            "Mascota, citas, mascota",
            "Mascota, expedientesMedicos, mascota"
    })
    @DisplayName("relacionesOneToMany_mapeoCorrecto")
    void relacionesOneToMany_mapeoCorrecto(String entidad, String atributo, String mappedBy) throws Exception {
        Class<?> clase = Class.forName("com.petsalud.backendpetsalud.entity." + entidad);
        OneToMany rel = campo(clase, atributo).getAnnotation(OneToMany.class);

        assertNotNull(rel, "Falta @OneToMany en " + entidad + "." + atributo);
        assertEquals(mappedBy, rel.mappedBy());
    }

    @Test
    @DisplayName("mappedBy_apuntaAUnAtributoExistenteEnLaEntidadHija")
    void mappedBy_apuntaAUnAtributoExistenteEnLaEntidadHija() {
        assertDoesNotThrow(() -> Mascota.class.getDeclaredField("propietario"));
        assertDoesNotThrow(() -> Cita.class.getDeclaredField("mascota"));
        assertDoesNotThrow(() -> ExpedienteMedico.class.getDeclaredField("mascota"));
    }

    @Test
    @DisplayName("citaConMascotaYVeterinario_referenciasCoherentes")
    void citaConMascotaYVeterinario_referenciasCoherentes() {
        Usuario dueno = Usuario.builder().id(1L).email("d@p.cl").nombre("D").rol(Rol.CLIENTE).build();
        Usuario vet = Usuario.builder().id(2L).email("v@p.cl").nombre("V").rol(Rol.VETERINARIO).build();
        Mascota mascota = Mascota.builder().id(3L).nombre("Rex").especie("Perro").propietario(dueno).build();

        Cita cita = Cita.builder().mascota(mascota).veterinario(vet).estado(Cita.ESTADO_AGENDADA).build();

        assertSame(dueno, cita.getMascota().getPropietario());
        assertTrue(cita.getVeterinario().esVeterinario());
    }
}
