package com.Pasteleria.Microservicios.controller;

import com.Pasteleria.Microservicios.entity.DescuentoCodigo;
import com.Pasteleria.Microservicios.entity.Pedido;
import com.Pasteleria.Microservicios.entity.Usuario;
import com.Pasteleria.Microservicios.dto.request.CrearDescuentoRequest;
import com.Pasteleria.Microservicios.dto.request.ActualizarUsuarioAdminRequest;
import com.Pasteleria.Microservicios.dto.request.CambiarRolRequest;
import com.Pasteleria.Microservicios.dto.response.ApiResponse;
import com.Pasteleria.Microservicios.service.DescuentoService;
import com.Pasteleria.Microservicios.service.PedidoService;
import com.Pasteleria.Microservicios.service.UsuarioService;
import com.Pasteleria.Microservicios.repository.UsuarioRepository;
import com.Pasteleria.Microservicios.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AdminController {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private DescuentoService descuentoService;
    
    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    private boolean verificarAdmin(HttpSession session) {
        Object rolObj = session.getAttribute("usuarioRol");
        return rolObj != null && rolObj.toString().equals("ADMIN");
    }
    
    // ======================== USUARIOS ========================
    
    @GetMapping("/usuarios")
    public ResponseEntity<ApiResponse<?>> listarUsuarios(
            @RequestParam(required = false) String rol,
            @RequestParam(required = false) String busqueda,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpSession session) {
        try {
            if (!verificarAdmin(session)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            List<Usuario> usuarios = usuarioRepository.findAll();
            
            if (busqueda != null && !busqueda.isEmpty()) {
                usuarios = usuarios.stream()
                        .filter(u -> u.getEmail().contains(busqueda) || u.getNombre().contains(busqueda))
                        .collect(Collectors.toList());
            }
            
            int start = (page - 1) * limit;
            int end = Math.min(start + limit, usuarios.size());
            List<Usuario> paginados = usuarios.subList(start, end);
            
            Map<String, Object> data = new HashMap<>();
            data.put("total", usuarios.size());
            data.put("page", page);
            data.put("limit", limit);
            data.put("usuarios", paginados.stream()
                    .map(u -> usuarioService.mapearAResponse(u))
                    .collect(Collectors.toList()));
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(data)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al listar usuarios")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @GetMapping("/usuarios/{email}")
    public ResponseEntity<ApiResponse<?>> obtenerUsuario(@PathVariable String email, HttpSession session) {
        try {
            if (!verificarAdmin(session)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            Optional<Usuario> usuario = usuarioService.buscarPorEmail(email);
            
            if (usuario.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Usuario no encontrado")
                                .error("NOT_FOUND")
                                .build());
            }
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(usuarioService.mapearAResponse(usuario.get()))
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al obtener usuario")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @PutMapping("/usuarios/{email}")
    public ResponseEntity<ApiResponse<?>> actualizarUsuario(@PathVariable String email, @Valid @RequestBody ActualizarUsuarioAdminRequest request, HttpSession session) {
        try {
            if (!verificarAdmin(session)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);
            if (usuarioOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Usuario no encontrado")
                                .error("NOT_FOUND")
                                .build());
            }
            
            Usuario usuario = usuarioOpt.get();
            if (request.getNombre() != null) usuario.setNombre(request.getNombre());
            if (request.getDescuentoEspecial() != null) usuario.setDescuentoEspecial(request.getDescuentoEspecial());
            if (request.getEsDuoc() != null) usuario.setEsDuoc(request.getEsDuoc());
            if (request.getRol() != null) {
                try {
                    usuario.setRol(Usuario.Rol.valueOf(request.getRol().toUpperCase()));
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest()
                            .body(ApiResponse.builder()
                                    .success(false)
                                    .message("Rol inválido")
                                    .error("INVALID_ROLE")
                                    .build());
                }
            }
            
            usuarioRepository.save(usuario);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Usuario actualizado exitosamente")
                    .data(usuarioService.mapearAResponse(usuario))
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al actualizar usuario")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @PatchMapping("/usuarios/{email}/rol")
    public ResponseEntity<ApiResponse<?>> cambiarRol(@PathVariable String email, @Valid @RequestBody CambiarRolRequest request, HttpSession session) {
        try {
            if (!verificarAdmin(session)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);
            if (usuarioOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Usuario no encontrado")
                                .error("NOT_FOUND")
                                .build());
            }
            
            Usuario usuario = usuarioOpt.get();
            try {
                usuario.setRol(Usuario.Rol.valueOf(request.getRol().toUpperCase()));
                usuarioRepository.save(usuario);
                
                return ResponseEntity.ok(ApiResponse.builder()
                        .success(true)
                        .message("Rol actualizado exitosamente")
                        .data(usuarioService.mapearAResponse(usuario))
                        .build());
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Rol inválido")
                                .error("INVALID_ROLE")
                                .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al cambiar rol")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    // ======================== PEDIDOS ========================
    
    @GetMapping("/pedidos")
    public ResponseEntity<ApiResponse<?>> listarPedidos(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String email,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpSession session) {
        try {
            if (!verificarAdmin(session)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            Pageable pageable = PageRequest.of(page - 1, limit);
            Page<Pedido> pedidos;
            
            if (email != null && !email.isEmpty()) {
                pedidos = pedidoRepository.findByUsuarioEmailContainingIgnoreCase(email, pageable);
            } else if (estado != null && !estado.isEmpty()) {
                pedidos = pedidoService.listarPorEstado(estado, pageable);
            } else {
                pedidos = pedidoService.listarTodos(pageable);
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
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al listar pedidos")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    // ======================== DESCUENTOS ========================
    
    @GetMapping("/descuentos")
    public ResponseEntity<ApiResponse<?>> listarDescuentos(HttpSession session) {
        try {
            if (!verificarAdmin(session)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            List<DescuentoCodigo> descuentos = descuentoService.listarTodos();
            Map<String, Object> data = new HashMap<>();
            data.put("descuentos", descuentos);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(data)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al listar descuentos")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @PostMapping("/descuentos")
    public ResponseEntity<ApiResponse<?>> crearDescuento(@Valid @RequestBody CrearDescuentoRequest request, HttpSession session) {
        try {
            if (!verificarAdmin(session)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            DescuentoCodigo descuento = descuentoService.crearDescuento(
                    request.getCodigo(),
                    request.getPorcentaje(),
                    request.getDescripcion(),
                    request.getActivo()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.builder()
                            .success(true)
                            .message("Código de descuento creado exitosamente")
                            .data(descuento)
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
    
    // ======================== ESTADÍSTICAS ========================
    
    @GetMapping("/estadisticas/ventas")
    public ResponseEntity<ApiResponse<?>> obtenerEstadisticasVentas(HttpSession session) {
        try {
            if (!verificarAdmin(session)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            List<Pedido> pedidos = pedidoRepository.findAll();
            Double totalVentas = pedidos.stream()
                    .filter(p -> p.getEstado() == Pedido.EstadoPedido.ENTREGADO)
                    .mapToDouble(Pedido::getTotal)
                    .sum();
            
            Long totalPedidos = (long) pedidos.size();
            Double ventaPromedio = totalPedidos > 0 ? totalVentas / totalPedidos : 0.0;
            
            Map<String, Object> data = new HashMap<>();
            data.put("totalVentas", totalVentas);
            data.put("totalPedidos", totalPedidos);
            data.put("ventaPromedio", ventaPromedio);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(data)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al obtener estadísticas")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @GetMapping("/estadisticas/pedidos-por-estado")
    public ResponseEntity<ApiResponse<?>> obtenerPedidosPorEstado(HttpSession session) {
        try {
            if (!verificarAdmin(session)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso")
                                .error("FORBIDDEN")
                                .build());
            }
            
            List<Pedido> pedidos = pedidoRepository.findAll();
            
            Map<String, Long> estadisticas = new HashMap<>();
            estadisticas.put("pendiente", pedidos.stream().filter(p -> p.getEstado() == Pedido.EstadoPedido.PENDIENTE).count());
            estadisticas.put("preparacion", pedidos.stream().filter(p -> p.getEstado() == Pedido.EstadoPedido.PREPARACION).count());
            estadisticas.put("enviado", pedidos.stream().filter(p -> p.getEstado() == Pedido.EstadoPedido.ENVIADO).count());
            estadisticas.put("entregado", pedidos.stream().filter(p -> p.getEstado() == Pedido.EstadoPedido.ENTREGADO).count());
            estadisticas.put("cancelado", pedidos.stream().filter(p -> p.getEstado() == Pedido.EstadoPedido.CANCELADO).count());
            
            Map<String, Object> data = new HashMap<>();
            data.put("estadisticas", estadisticas);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(data)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al obtener estadísticas")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
}
