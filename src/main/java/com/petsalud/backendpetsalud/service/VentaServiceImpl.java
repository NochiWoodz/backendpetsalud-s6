package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import com.petsalud.backendpetsalud.repository.VentaRepository;
import com.petsalud.backendpetsalud.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    public Venta realizarVenta(Long usuarioId, List<Long> productosIds) {
        if (productosIds == null || productosIds.isEmpty()) {
            throw new IllegalArgumentException("Debe indicar al menos un producto");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        validarUsuarioParaVenta(usuario);

        List<Producto> productos = productoRepository.findAllById(productosIds);

        if (productos.size() != productosIds.size()) {
            throw new IllegalArgumentException("Algunos productos no fueron encontrados");
        }

        // Primero se valida todo y despues se modifica: si un producto falla, ningun stock queda descontado
        for (Producto producto : productos) {
            if (!producto.tieneStock()) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no tiene stock disponible");
            }
            if (!producto.tienePrecioValido()) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no tiene un precio valido");
            }
        }

        for (Producto producto : productos) {
            producto.descontarStock();
            productoRepository.save(producto);
        }

        Venta venta = Venta.builder()
                .usuario(usuario)
                .productos(productos)
                .fecha(LocalDateTime.now())
                .build();
        venta.setTotal(venta.calcularTotal());

        return ventaRepository.save(venta);
    }

    private void validarUsuarioParaVenta(Usuario usuario) {
        if (!usuario.tieneDatosCompletos()) {
            throw new IllegalArgumentException("El usuario no tiene los datos completos (nombre, apellido, email y direccion)");
        }
        if (!usuario.puedeRealizarVentas()) {
            throw new IllegalArgumentException("El rol " + usuario.getRol() + " no esta autorizado para realizar ventas");
        }
    }

    @Override
    public Optional<Venta> obtenerVentaPorId(Long id) {
        return ventaRepository.findById(id);
    }

    @Override
    public List<Venta> listarVentasPorUsuario(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Venta> listarTodasLasVentas() {
        return ventaRepository.findAll();
    }
}

