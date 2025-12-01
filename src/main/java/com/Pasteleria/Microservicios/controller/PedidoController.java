package com.Pasteleria.Microservicios.controller;

import com.Pasteleria.Microservicios.entity.Pedido;
import com.Pasteleria.Microservicios.entity.Usuario;
import com.Pasteleria.Microservicios.dto.request.CrearPedidoRequest;
import com.Pasteleria.Microservicios.dto.request.ActualizarEstadoPedidoRequest;
import com.Pasteleria.Microservicios.dto.response.ApiResponse;
import com.Pasteleria.Microservicios.service.PedidoService;
import com.Pasteleria.Microservicios.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/pedidos")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class PedidoController {
    
    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    private String obtenerUsuarioIdDeSesion(HttpSession session) {
        String usuarioId = (String) session.getAttribute("usuarioId");
        if (usuarioId == null) {
            throw new RuntimeException("No autorizado");
        }
        return usuarioId;
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<?>> crearPedido(@Valid @RequestBody CrearPedidoRequest request, HttpSession session) {
        try {
            String usuarioId = obtenerUsuarioIdDeSesion(session);
            Optional<Usuario> usuario = usuarioService.buscarPorId(usuarioId);
            
            if (usuario.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Usuario no encontrado")
                                .error("USER_NOT_FOUND")
                                .build());
            }
            
            // Convertir items a List<Map>
            List<Map<String, Object>> items = request.getProductos().stream()
                    .map(item -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("productoId", item.getProductoId());
                        map.put("cantidad", item.getCantidad());
                        map.put("personalizacion", item.getPersonalizacion());
                        return map;
                    })
                    .collect(Collectors.toList());
            
            Pedido pedido = pedidoService.crearPedido(
                    usuario.get(),
                    items,
                    request.getDireccionEnvio(),
                    request.getMetodoPago(),
                    request.getTarjetaUltimos4(),
                    request.getCodigoDescuento()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.builder()
                            .success(true)
                            .message("Pedido creado exitosamente")
                            .data(pedidoService.mapearAResponse(pedido))
                            .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("BAD_REQUEST")
                            .build());
        }
    }
    
    @GetMapping("/{pedidoId}")
    public ResponseEntity<ApiResponse<?>> obtenerPedido(@PathVariable String pedidoId, HttpSession session) {
        try {
            String usuarioId = obtenerUsuarioIdDeSesion(session);
            Optional<Pedido> pedido = pedidoService.buscarPorId(pedidoId);
            
            if (pedido.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Pedido no encontrado")
                                .error("NOT_FOUND")
                                .build());
            }
            
            // Verificar que el pedido pertenece al usuario
            if (!pedido.get().getUsuario().getId().equals(usuarioId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso para ver este pedido")
                                .error("FORBIDDEN")
                                .build());
            }
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(pedidoService.mapearAResponse(pedido.get()))
                    .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("UNAUTHORIZED")
                            .build());
        }
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<?>> listarPedidosUsuario(
            @RequestParam(required = false) String estado,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpSession session) {
        try {
            String usuarioId = obtenerUsuarioIdDeSesion(session);
            Pageable pageable = PageRequest.of(page - 1, limit);
            
            Page<Pedido> pedidos;
            if (estado != null && !estado.isEmpty()) {
                pedidos = pedidoService.listarPorEstado(estado, pageable);
            } else {
                pedidos = pedidoService.listarPedidosUsuario(usuarioId, pageable);
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("total", pedidos.getTotalElements());
            data.put("page", page);
            data.put("limit", limit);
            data.put("pedidos", pedidos.getContent().stream()
                    .map(p -> pedidoService.mapearAResponse(p))
                    .collect(Collectors.toList()));
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(data)
                    .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("UNAUTHORIZED")
                            .build());
        }
    }
    
    @PatchMapping("/{pedidoId}/estado")
    public ResponseEntity<ApiResponse<?>> actualizarEstado(
            @PathVariable String pedidoId,
            @Valid @RequestBody ActualizarEstadoPedidoRequest request,
            HttpSession session) {
        try {
            Object rolObj = session.getAttribute("usuarioRol");
            if (rolObj == null || !rolObj.toString().equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            pedidoService.actualizarEstado(pedidoId, request.getEstado());
            Optional<Pedido> pedido = pedidoService.buscarPorId(pedidoId);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Estado del pedido actualizado exitosamente")
                    .data(pedidoService.mapearAResponse(pedido.get()))
                    .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("BAD_REQUEST")
                            .build());
        }
    }
    
    @PostMapping("/{pedidoId}/cancelar")
    public ResponseEntity<ApiResponse<?>> cancelarPedido(@PathVariable String pedidoId, HttpSession session) {
        try {
            String usuarioId = obtenerUsuarioIdDeSesion(session);
            Optional<Pedido> pedido = pedidoService.buscarPorId(pedidoId);
            
            if (pedido.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Pedido no encontrado")
                                .error("NOT_FOUND")
                                .build());
            }
            
            if (!pedido.get().getUsuario().getId().equals(usuarioId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            pedidoService.cancelarPedido(pedidoId);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Pedido cancelado exitosamente")
                    .data(pedidoService.mapearAResponse(pedido.get()))
                    .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("BAD_REQUEST")
                            .build());
        }
    }
}
