package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas de VentaServiceImpl. Los tres repositorios (usuarios, productos, ventas) se simulan con Mockito,
 * de modo que cada prueba aisla la logica del servicio de la base de datos y de los otros componentes.
 */
@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    // ---------- datos de prueba ----------

    private Usuario usuario(Rol rol) {
        return Usuario.builder().id(1L).email("cliente@petsalud.cl").password("pw").nombre("Camila")
                .apellido("Rojas").direccion("Los Aromos 456").telefono("987654321").rol(rol).build();
    }

    private Producto producto(long id, String nombre, String precio, Integer stock) {
        return Producto.builder().id(id).nombre(nombre).precio(new BigDecimal(precio)).stock(stock).build();
    }

    static Stream<Arguments> usuariosIncompletos() {
        return Stream.of(
                Arguments.of("sin nombre", Usuario.builder().id(1L).email("a@b.cl").apellido("Rojas").direccion("Calle 1").rol(Rol.CLIENTE).build()),
                Arguments.of("apellido vacio", Usuario.builder().id(1L).email("a@b.cl").nombre("Camila").apellido("").direccion("Calle 1").rol(Rol.CLIENTE).build()),
                Arguments.of("sin email", Usuario.builder().id(1L).nombre("Camila").apellido("Rojas").direccion("Calle 1").rol(Rol.CLIENTE).build()),
                Arguments.of("direccion en blanco", Usuario.builder().id(1L).email("a@b.cl").nombre("Camila").apellido("Rojas").direccion(" ").rol(Rol.CLIENTE).build())
        );
    }

    // ---------- venta exitosa ----------

    @Test
    @DisplayName("realizarVenta_conStockSuficiente_calculaTotalYDescuentaStock")
    void realizarVenta_conStockSuficiente_calculaTotalYDescuentaStock() {
        // Arrange
        Usuario cliente = usuario(Rol.CLIENTE);
        Producto alimento = producto(10L, "Alimento perro 10kg", "15990.50", 5);
        Producto juguete = producto(11L, "Pelota", "2500", 1);
        List<Long> ids = List.of(10L, 11L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findAllById(ids)).thenReturn(List.of(alimento, juguete));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        Venta venta = ventaService.realizarVenta(1L, ids);

        // Assert: total, stock y relaciones
        assertThat(venta.getTotal()).isEqualByComparingTo("18490.50");
        assertEquals(4, alimento.getStock());
        assertEquals(0, juguete.getStock());
        assertSame(cliente, venta.getUsuario());
        assertEquals(2, venta.getProductos().size());
        assertNotNull(venta.getFecha());
        verify(productoRepository, times(2)).save(any(Producto.class));

        ArgumentCaptor<Venta> captor = ArgumentCaptor.forClass(Venta.class);
        verify(ventaRepository).save(captor.capture());
        assertSame(cliente, captor.getValue().getUsuario());
    }

    @ParameterizedTest(name = "rol {0} autorizado puede registrar la venta")
    @EnumSource(value = Rol.class, names = {"ADMIN", "CLIENTE"})
    void realizarVenta_conRolAutorizado_registraLaVenta(Rol rol) {
        Producto producto = producto(10L, "Shampoo", "5000", 3);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(rol)));
        when(productoRepository.findAllById(List.of(10L))).thenReturn(List.of(producto));
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta venta = ventaService.realizarVenta(1L, List.of(10L));

        assertThat(venta.getTotal()).isEqualByComparingTo("5000");
        assertEquals(2, producto.getStock());
    }

    // ---------- reglas sobre el usuario ----------

    @Test
    @DisplayName("realizarVenta_conRolVeterinario_lanzaExcepcionYNoGuarda")
    void realizarVenta_conRolVeterinario_lanzaExcepcionYNoGuarda() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(Rol.VETERINARIO)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(10L)));

        assertTrue(ex.getMessage().contains("VETERINARIO"));
        verifyNoInteractions(productoRepository, ventaRepository);
    }

    @ParameterizedTest(name = "usuario {0} es rechazado")
    @MethodSource("usuariosIncompletos")
    void realizarVenta_conUsuarioIncompleto_lanzaExcepcionAntesDeTocarProductosOVentas(String caso, Usuario incompleto) {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(incompleto));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(10L)),
                "Debe rechazar al usuario " + caso);

        assertTrue(ex.getMessage().contains("datos completos"));
        verifyNoInteractions(productoRepository, ventaRepository);
    }

    @Test
    @DisplayName("realizarVenta_conUsuarioInexistente_lanzaExcepcion")
    void realizarVenta_conUsuarioInexistente_lanzaExcepcion() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(99L, List.of(10L)));

        assertEquals("Usuario no encontrado", ex.getMessage());
        verifyNoInteractions(productoRepository, ventaRepository);
    }

    // ---------- reglas sobre productos y stock ----------

    @Test
    @DisplayName("realizarVenta_productoSinStock_lanzaExcepcionYNoRegistraVenta")
    void realizarVenta_productoSinStock_lanzaExcepcionYNoRegistraVenta() {
        Producto agotado = producto(10L, "Collar antipulgas", "7000", 0);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(Rol.CLIENTE)));
        when(productoRepository.findAllById(List.of(10L))).thenReturn(List.of(agotado));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(10L)));

        assertTrue(ex.getMessage().contains("Collar antipulgas"));
        assertTrue(ex.getMessage().contains("no tiene stock disponible"));
        verify(ventaRepository, never()).save(any(Venta.class));
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("realizarVenta_segundoProductoSinStock_noDescuentaStockDelPrimero")
    void realizarVenta_segundoProductoSinStock_noDescuentaStockDelPrimero() {
        Producto disponible = producto(10L, "Alimento gato", "9000", 3);
        Producto agotado = producto(11L, "Arena sanitaria", "4000", 0);
        List<Long> ids = List.of(10L, 11L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(Rol.CLIENTE)));
        when(productoRepository.findAllById(ids)).thenReturn(List.of(disponible, agotado));

        assertThrows(IllegalArgumentException.class, () -> ventaService.realizarVenta(1L, ids));

        assertEquals(3, disponible.getStock(), "El stock del primer producto no debe quedar descontado");
        verify(productoRepository, never()).save(any(Producto.class));
    }

    @Test
    @DisplayName("realizarVenta_productoConStockNulo_seTrataComoSinStock")
    void realizarVenta_productoConStockNulo_seTrataComoSinStock() {
        Producto sinDato = producto(10L, "Cepillo", "3000", null);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(Rol.ADMIN)));
        when(productoRepository.findAllById(List.of(10L))).thenReturn(List.of(sinDato));

        assertThrows(IllegalArgumentException.class, () -> ventaService.realizarVenta(1L, List.of(10L)));
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    @DisplayName("realizarVenta_productoSinPrecioValido_lanzaExcepcion")
    void realizarVenta_productoSinPrecioValido_lanzaExcepcion() {
        Producto sinPrecio = Producto.builder().id(10L).nombre("Premio").stock(4).build();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(Rol.CLIENTE)));
        when(productoRepository.findAllById(List.of(10L))).thenReturn(List.of(sinPrecio));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(10L)));

        assertTrue(ex.getMessage().contains("precio"));
        assertEquals(4, sinPrecio.getStock());
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    @DisplayName("realizarVenta_algunProductoNoExiste_lanzaExcepcion")
    void realizarVenta_algunProductoNoExiste_lanzaExcepcion() {
        List<Long> ids = List.of(10L, 11L);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario(Rol.CLIENTE)));
        when(productoRepository.findAllById(ids)).thenReturn(List.of(producto(10L, "Shampoo", "5000", 2)));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, ids));

        assertEquals("Algunos productos no fueron encontrados", ex.getMessage());
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    @DisplayName("realizarVenta_listaVaciaONula_lanzaExcepcionSinConsultarRepositorios")
    void realizarVenta_listaVaciaONula_lanzaExcepcionSinConsultarRepositorios() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> ventaService.realizarVenta(1L, List.of())),
                () -> assertThrows(IllegalArgumentException.class, () -> ventaService.realizarVenta(1L, null))
        );
        verifyNoInteractions(usuarioRepository, productoRepository, ventaRepository);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("consultasDeVentas_delegaEnElRepositorio")
    void consultasDeVentas_delegaEnElRepositorio() {
        Venta venta = new Venta();
        when(ventaRepository.findById(3L)).thenReturn(Optional.of(venta));
        when(ventaRepository.findByUsuarioId(1L)).thenReturn(List.of(venta));
        when(ventaRepository.findAll()).thenReturn(List.of(venta, new Venta()));

        assertAll(
                () -> assertSame(venta, ventaService.obtenerVentaPorId(3L).orElseThrow()),
                () -> assertEquals(1, ventaService.listarVentasPorUsuario(1L).size()),
                () -> assertEquals(2, ventaService.listarTodasLasVentas().size())
        );
    }
}
