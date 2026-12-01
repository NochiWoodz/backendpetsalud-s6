# PetSalud Backend - Semana 6 (Desarrollo Backend II, PBY2202) - Evaluacion sumativa

Backend Spring Boot 3.3.6 (Java 17+) de la Clinica Veterinaria PETSALUD con **autenticacion HTTP Basic (BCrypt)**,
**autorizacion por rol** (CLIENTE, VETERINARIO, ADMIN) y pruebas unitarias JUnit 5 + Mockito + JaCoCo.

## Ejecutar pruebas y cobertura
```
mvnw.cmd clean verify        (Windows)
./mvnw clean verify          (Linux/macOS)
```
- Resultados: consola y `target/surefire-reports/` (XML y TXT)
- Reporte HTML de cobertura: `target/site/jacoco/index.html`
- `verify` falla si LINE/METHOD < 80 % en las clases evaluadas.
- Las pruebas no necesitan MySQL (repositorios simulados). `BackendpetsaludApplicationTests` (arranque completo) esta deshabilitada porque si requiere base de datos.

## Matriz de autorizacion (SecurityConfig)
| Recurso | Sin autenticar | CLIENTE | VETERINARIO | ADMIN |
|---|---|---|---|---|
| POST /api/usuarios/registro | permitido | permitido | permitido | permitido |
| /api/expedientes/** | 401 | 403 | permitido | permitido |
| GET /api/usuarios, DELETE /api/usuarios/** | 401 | 403 | 403 | permitido |
| POST/PUT/DELETE /api/productos/** | 401 | 403 | 403 | permitido |
| Resto de /api/** (citas, mascotas, ventas, GET productos...) | 401 | permitido | permitido | permitido |

## Pruebas
- `entity/`: Cita, Mascota, ExpedienteMedico, Venta, Producto, Usuario, Rol y mapeo JPA de relaciones
- `service/`: Cita, Mascota, ExpedienteMedico, Usuario, Venta (Mockito)
- `security/`: UserDetails/UserDetailsService, BCrypt, y `SeguridadEndpointsTest` (@WebMvcTest + SecurityConfig real) que valida 401/403/permitido por rol
