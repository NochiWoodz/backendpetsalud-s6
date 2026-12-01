package com.petsalud.backendpetsalud;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Prueba de integracion de arranque del contexto completo. Requiere MySQL en ejecucion con las
 * credenciales de application.properties, por lo que se deshabilita en la suite de pruebas unitarias
 * (que debe ser independiente de la infraestructura). Habilitar manualmente para pruebas de integracion.
 */
@Disabled("Requiere una base de datos MySQL disponible; las pruebas unitarias no dependen de infraestructura")
@SpringBootTest
class BackendpetsaludApplicationTests {

	@Test
	void contextLoads() {
	}

}
