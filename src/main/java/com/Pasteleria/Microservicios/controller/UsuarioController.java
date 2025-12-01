package com.Pasteleria.Microservicios.controller;

import com.Pasteleria.Microservicios.entity.Usuario;
import com.Pasteleria.Microservicios.dto.request.*;
import com.Pasteleria.Microservicios.dto.response.ApiResponse;
import com.Pasteleria.Microservicios.dto.response.UsuarioPerfilResponse;
import com.Pasteleria.Microservicios.service.UsuarioService;
import com.Pasteleria.Microservicios.service.DireccionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/usuarios")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class UsuarioController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private DireccionService direccionService;
    
    private String obtenerUsuarioIdDeSesion(HttpSession session) {
        String usuarioId = (String) session.getAttribute("usuarioId");
        if (usuarioId == null) {
            throw new RuntimeException("No autorizado");
        }
        return usuarioId;
    }
    
    @GetMapping("/perfil")
    public ResponseEntity<ApiResponse<?>> obtenerPerfil(HttpSession session) {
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
            
            Usuario u = usuario.get();
            List<String> direcciones = direccionService.listarDirecciones(usuarioId)
                    .stream()
                    .map(d -> d.getDireccion())
                    .collect(Collectors.toList());
            
            UsuarioPerfilResponse perfil = UsuarioPerfilResponse.builder()
                    .id(u.getId())
                    .email(u.getEmail())
                    .nombre(u.getNombre())
                    .direccion(u.getDireccion())
                    .telefono(u.getTelefono())
                    .rol(u.getRol().toString())
                    .fechaNacimiento(u.getFechaNacimiento())
                    .descuentoEspecial(u.getDescuentoEspecial())
                    .codigoDescuento(u.getCodigoDescuento())
                    .esDuoc(u.getEsDuoc())
                    .direccionesEntrega(direcciones)
                    .build();
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(perfil)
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
    
    @PutMapping("/perfil")
    public ResponseEntity<ApiResponse<?>> actualizarPerfil(@Valid @RequestBody ActualizarPerfilRequest request, HttpSession session) {
        try {
            String usuarioId = obtenerUsuarioIdDeSesion(session);
            Usuario usuario = usuarioService.actualizarPerfil(usuarioId, request.getNombre(), request.getTelefono(), request.getDireccion(), request.getFechaNacimiento());
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Perfil actualizado exitosamente")
                    .data(usuarioService.mapearAResponse(usuario))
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
    
    @PostMapping("/cambiar-password")
    public ResponseEntity<ApiResponse<?>> cambiarPassword(@Valid @RequestBody CambiarPasswordRequest request, HttpSession session) {
        try {
            String usuarioId = obtenerUsuarioIdDeSesion(session);
            usuarioService.cambiarPassword(usuarioId, request.getPasswordActual(), request.getPasswordNueva());
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Contraseña actualizada exitosamente")
                    .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("INVALID_PASSWORD")
                            .build());
        }
    }
    
    @PostMapping("/direcciones")
    public ResponseEntity<ApiResponse<?>> agregarDireccion(@Valid @RequestBody DireccionRequest request, HttpSession session) {
        try {
            String usuarioId = obtenerUsuarioIdDeSesion(session);
            direccionService.agregarDireccion(usuarioId, request.getDireccion());
            
            List<String> direcciones = direccionService.listarDirecciones(usuarioId)
                    .stream()
                    .map(d -> d.getDireccion())
                    .collect(Collectors.toList());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.builder()
                            .success(true)
                            .message("Dirección agregada exitosamente")
                            .data(direcciones)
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
    
    @GetMapping("/direcciones")
    public ResponseEntity<ApiResponse<?>> listarDirecciones(HttpSession session) {
        try {
            String usuarioId = obtenerUsuarioIdDeSesion(session);
            List<String> direcciones = direccionService.listarDirecciones(usuarioId)
                    .stream()
                    .map(d -> d.getDireccion())
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(direcciones)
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
}
