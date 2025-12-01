package com.Pasteleria.Microservicios.service;

import com.Pasteleria.Microservicios.entity.*;
import com.Pasteleria.Microservicios.dto.response.PedidoResponse;
import com.Pasteleria.Microservicios.repository.PedidoRepository;
import com.Pasteleria.Microservicios.repository.DetallePedidoRepository;
import com.Pasteleria.Microservicios.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PedidoService {
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private DetallePedidoRepository detallePedidoRepository;
    
    @Autowired
    private ProductoRepository productoRepository;
    
    @Autowired
    private DescuentoService descuentoService;
    
    public Pedido crearPedido(Usuario usuario, List<Map<String, Object>> items, String direccionEnvio, String metodoPago, String tarjetaUltimos4, String codigoDescuento) {
        Double subtotal = 0.0;
        Set<DetallePedido> detalles = new HashSet<>();
        
        for (Map<String, Object> item : items) {
            String productoId = (String) item.get("productoId");
            Integer cantidad = ((Number) item.get("cantidad")).intValue();
            String personalizacion = (String) item.get("personalizacion");
            
            Producto producto = productoRepository.findById(productoId)
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + productoId));
            
            if (producto.getStock() < cantidad) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getNombre());
            }
            
            // Reducir stock
            producto.setStock(producto.getStock() - cantidad);
            productoRepository.save(producto);
            
            Double precioItem = producto.getPrecio() * cantidad;
            subtotal += precioItem;
            
            DetallePedido detalle = DetallePedido.builder()
                    .producto(producto)
                    .cantidad(cantidad)
                    .precio(producto.getPrecio())
                    .personalizacion(personalizacion)
                    .build();
            
            detalles.add(detalle);
        }
        
        Double descuento = 0.0;
        if (codigoDescuento != null && !codigoDescuento.isEmpty()) {
            try {
                descuento = descuentoService.calcularDescuento(codigoDescuento, subtotal);
            } catch (RuntimeException e) {
                throw new RuntimeException("Código de descuento inválido");
            }
        }
        
        Double total = subtotal - descuento;
        
        Pedido pedido = Pedido.builder()
                .usuario(usuario)
                .subtotal(subtotal)
                .descuento(descuento)
                .total(total)
                .metodoPago(metodoPago)
                .tarjetaUltimos4(tarjetaUltimos4)
                .estado(Pedido.EstadoPedido.PENDIENTE)
                .direccionEnvio(direccionEnvio)
                .codigoDescuentoAplicado(codigoDescuento)
                .build();
        
        pedido = pedidoRepository.save(pedido);
        
        // Asociar detalles al pedido
        for (DetallePedido detalle : detalles) {
            detalle.setPedido(pedido);
            detallePedidoRepository.save(detalle);
        }
        
        return pedido;
    }
    
    public Optional<Pedido> buscarPorId(String id) {
        return pedidoRepository.findById(id);
    }
    
    public Page<Pedido> listarPedidosUsuario(String usuarioId, Pageable pageable) {
        return pedidoRepository.findByUsuarioId(usuarioId, pageable);
    }
    
    public Page<Pedido> listarTodos(Pageable pageable) {
        return pedidoRepository.findAll(pageable);
    }
    
    public Page<Pedido> listarPorEstado(String estado, Pageable pageable) {
        Pedido.EstadoPedido estadoEnum = Pedido.EstadoPedido.valueOf(estado.toUpperCase());
        return pedidoRepository.findByEstado(estadoEnum, pageable);
    }
    
    public void actualizarEstado(String pedidoId, String nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        
        try {
            Pedido.EstadoPedido estado = Pedido.EstadoPedido.valueOf(nuevoEstado.toUpperCase());
            pedido.setEstado(estado);
            
            if (estado == Pedido.EstadoPedido.ENTREGADO) {
                pedido.setFechaEntrega(LocalDateTime.now());
            }
            
            pedidoRepository.save(pedido);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Estado de pedido inválido: " + nuevoEstado);
        }
    }
    
    public void cancelarPedido(String pedidoId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        
        if (pedido.getEstado() == Pedido.EstadoPedido.ENTREGADO) {
            throw new RuntimeException("No se puede cancelar un pedido entregado");
        }
        
        // Restaurar stock
        for (DetallePedido detalle : pedido.getDetalles()) {
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() + detalle.getCantidad());
            productoRepository.save(producto);
        }
        
        pedido.setEstado(Pedido.EstadoPedido.CANCELADO);
        pedido.setFechaCancelacion(LocalDateTime.now());
        pedidoRepository.save(pedido);
    }
    
    public PedidoResponse mapearAResponse(Pedido pedido) {
        List<PedidoResponse.DetallePedidoResponse> detallesResponse = pedido.getDetalles().stream()
                .map(detalle -> PedidoResponse.DetallePedidoResponse.builder()
                        .productoId(detalle.getProducto().getId())
                        .cantidad(detalle.getCantidad())
                        .precio(detalle.getPrecio())
                        .nombre(detalle.getProducto().getNombre())
                        .imagen(detalle.getProducto().getImagen())
                        .personalizacion(detalle.getPersonalizacion())
                        .build())
                .collect(Collectors.toList());
        
        return PedidoResponse.builder()
                .id(pedido.getId())
                .usuarioId(pedido.getUsuario().getId())
                .productos(detallesResponse)
                .subtotal(pedido.getSubtotal())
                .descuento(pedido.getDescuento())
                .total(pedido.getTotal())
                .metodoPago(pedido.getMetodoPago())
                .tarjetaUltimos4(pedido.getTarjetaUltimos4())
                .estado(pedido.getEstado().toString())
                .fechaPedido(pedido.getFechaPedido().toString())
                .direccionEnvio(pedido.getDireccionEnvio())
                .build();
    }
}
