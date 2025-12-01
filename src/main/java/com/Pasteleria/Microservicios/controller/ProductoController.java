package com.Pasteleria.Microservicios.controller;

import com.Pasteleria.Microservicios.entity.Producto;
import com.Pasteleria.Microservicios.dto.request.CrearProductoRequest;
import com.Pasteleria.Microservicios.dto.request.ActualizarProductoRequest;
import com.Pasteleria.Microservicios.dto.request.ActualizarStockRequest;
import com.Pasteleria.Microservicios.dto.response.ApiResponse;
import com.Pasteleria.Microservicios.service.ProductoService;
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
import java.util.stream.Collectors;

@RestController
@RequestMapping("/productos")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ProductoController {
    
    @Autowired
    private ProductoService productoService;
    
    @GetMapping
    public ResponseEntity<ApiResponse<?>> listarProductos(
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String busqueda,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Producto> productos;
            
            if (busqueda != null && !busqueda.isEmpty()) {
                productos = productoService.buscar(busqueda);
            } else if (categoria != null && !categoria.isEmpty()) {
                productos = productoService.buscarPorCategoria(categoria);
            } else {
                productos = productoService.listarTodos();
            }
            
            int start = (page - 1) * limit;
            int end = Math.min(start + limit, productos.size());
            List<Producto> paginados = productos.subList(start, end);
            
            List<?> respuesta = paginados.stream()
                    .map(p -> productoService.mapearAResponse(p))
                    .collect(Collectors.toList());
            
            Map<String, Object> data = new HashMap<>();
            data.put("total", productos.size());
            data.put("page", page);
            data.put("limit", limit);
            data.put("productos", respuesta);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(data)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al listar productos")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @GetMapping("/{productoId}")
    public ResponseEntity<ApiResponse<?>> obtenerProducto(@PathVariable String productoId) {
        try {
            var producto = productoService.buscarPorId(productoId);
            
            if (producto.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Producto no encontrado")
                                .error("NOT_FOUND")
                                .build());
            }
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(productoService.mapearAResponse(producto.get()))
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al obtener producto")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @GetMapping("/categorias")
    public ResponseEntity<ApiResponse<?>> listarCategorias() {
        try {
            List<String> categorias = productoService.listarCategorias();
            Map<String, Object> data = new HashMap<>();
            data.put("categorias", categorias);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(data)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al listar categorías")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @PostMapping
    public ResponseEntity<ApiResponse<?>> crearProducto(@Valid @RequestBody CrearProductoRequest request, HttpSession session) {
        try {
            // Verificar que sea admin
            Object rolObj = session.getAttribute("usuarioRol");
            if (rolObj == null || !rolObj.toString().equals("ADMIN")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No tiene permiso para crear productos")
                                .error("FORBIDDEN")
                                .build());
            }
            
            Producto producto = productoService.crearProducto(
                    request.getNombre(),
                    request.getDescripcion(),
                    request.getPrecio(),
                    request.getCategoria(),
                    request.getStock(),
                    request.getEsPersonalizable(),
                    request.getImagen()
            );
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.builder()
                            .success(true)
                            .message("Producto creado exitosamente")
                            .data(productoService.mapearAResponse(producto))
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
    
    @PutMapping("/{productoId}")
    public ResponseEntity<ApiResponse<?>> actualizarProducto(@PathVariable String productoId, @Valid @RequestBody ActualizarProductoRequest request, HttpSession session) {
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
            
            Producto producto = productoService.actualizarProducto(
                    productoId,
                    request.getNombre(),
                    request.getDescripcion(),
                    request.getPrecio(),
                    request.getStock(),
                    request.getEsPersonalizable()
            );
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Producto actualizado exitosamente")
                    .data(productoService.mapearAResponse(producto))
                    .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("NOT_FOUND")
                            .build());
        }
    }
    
    @DeleteMapping("/{productoId}")
    public ResponseEntity<ApiResponse<?>> eliminarProducto(@PathVariable String productoId, HttpSession session) {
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
            
            productoService.eliminarProducto(productoId);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Producto eliminado exitosamente")
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al eliminar producto")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @PatchMapping("/{productoId}/stock")
    public ResponseEntity<ApiResponse<?>> actualizarStock(@PathVariable String productoId, @Valid @RequestBody ActualizarStockRequest request, HttpSession session) {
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
            
            productoService.actualizarStock(productoId, request.getNuevoStock());
            var producto = productoService.buscarPorId(productoId);
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Stock actualizado exitosamente")
                    .data(productoService.mapearAResponse(producto.get()))
                    .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("NOT_FOUND")
                            .build());
        }
    }
}
