package com.Pasteleria.Microservicios.service;

import com.Pasteleria.Microservicios.entity.Producto;
import com.Pasteleria.Microservicios.dto.response.ProductoResponse;
import com.Pasteleria.Microservicios.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductoService {
    
    @Autowired
    private ProductoRepository productoRepository;
    
    public Producto crearProducto(String nombre, String descripcion, Double precio, String categoria, Integer stock, Boolean esPersonalizable, String imagen) {
        String codigo = "PROD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        Producto producto = Producto.builder()
                .codigo(codigo)
                .nombre(nombre)
                .descripcion(descripcion)
                .precio(precio)
                .categoria(categoria)
                .stock(stock)
                .esPersonalizable(esPersonalizable != null ? esPersonalizable : false)
                .imagen(imagen)
                .build();
        
        return productoRepository.save(producto);
    }
    
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }
    
    public Optional<Producto> buscarPorId(String id) {
        return productoRepository.findById(id);
    }
    
    public Optional<Producto> buscarPorCodigo(String codigo) {
        return productoRepository.findByCodigo(codigo);
    }
    
    public List<Producto> buscarPorCategoria(String categoria) {
        return productoRepository.findByCategoria(categoria);
    }
    
    public List<String> listarCategorias() {
        return productoRepository.findAllCategorias();
    }
    
    public List<Producto> buscar(String busqueda) {
        return productoRepository.buscarPorNombreODescripcion(busqueda);
    }
    
    public Producto actualizarProducto(String id, String nombre, String descripcion, Double precio, Integer stock, Boolean esPersonalizable) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        
        if (nombre != null && !nombre.isEmpty()) {
            producto.setNombre(nombre);
        }
        if (descripcion != null && !descripcion.isEmpty()) {
            producto.setDescripcion(descripcion);
        }
        if (precio != null) {
            producto.setPrecio(precio);
        }
        if (stock != null) {
            producto.setStock(stock);
        }
        if (esPersonalizable != null) {
            producto.setEsPersonalizable(esPersonalizable);
        }
        
        return productoRepository.save(producto);
    }
    
    public void actualizarStock(String id, Integer nuevoStock) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        
        producto.setStock(nuevoStock);
        productoRepository.save(producto);
    }
    
    public void eliminarProducto(String id) {
        productoRepository.deleteById(id);
    }
    
    public ProductoResponse mapearAResponse(Producto producto) {
        return ProductoResponse.builder()
                .id(producto.getId())
                .codigo(producto.getCodigo())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .precio(producto.getPrecio())
                .categoria(producto.getCategoria())
                .stock(producto.getStock())
                .esPersonalizable(producto.getEsPersonalizable())
                .imagen(producto.getImagen())
                .build();
    }
}
