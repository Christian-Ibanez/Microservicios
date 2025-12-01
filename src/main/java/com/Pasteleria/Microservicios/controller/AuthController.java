package com.Pasteleria.Microservicios.controller;

import com.Pasteleria.Microservicios.entity.Usuario;
import com.Pasteleria.Microservicios.dto.request.LoginRequest;
import com.Pasteleria.Microservicios.dto.request.RegistroRequest;
import com.Pasteleria.Microservicios.dto.response.ApiResponse;
import com.Pasteleria.Microservicios.dto.response.LoginResponse;
import com.Pasteleria.Microservicios.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AuthController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> registro(@Valid @RequestBody RegistroRequest request, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Datos inválidos")
                            .error("INVALID_DATA")
                            .build());
        }
        
        try {
            Usuario usuario = usuarioService.registrarUsuario(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.builder()
                            .success(true)
                            .message("Usuario registrado exitosamente")
                            .data(usuarioService.mapearAResponse(usuario))
                            .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("EMAIL_EXISTS")
                            .build());
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        try {
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(request.getEmail());
            
            if (usuarioOpt.isEmpty() || !usuarioService.verificarPassword(request.getPassword(), usuarioOpt.get().getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Email o contraseña incorrectos")
                                .error("INVALID_CREDENTIALS")
                                .build());
            }
            
            Usuario usuario = usuarioOpt.get();
            session.setAttribute("usuarioId", usuario.getId());
            session.setAttribute("usuarioEmail", usuario.getEmail());
            session.setAttribute("usuarioRol", usuario.getRol());
            
            LoginResponse loginResponse = LoginResponse.builder()
                    .success(true)
                    .token(session.getId())
                    .usuario(usuarioService.mapearAResponse(usuario))
                    .build();
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Login exitoso")
                    .data(loginResponse)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error en el servidor")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
    
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message("Sesión cerrada exitosamente")
                .build());
    }
    
    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<?>> verificarToken(HttpSession session) {
        String usuarioId = (String) session.getAttribute("usuarioId");
        
        if (usuarioId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Token inválido o expirado")
                            .error("INVALID_TOKEN")
                            .build());
        }
        
        Optional<Usuario> usuario = usuarioService.buscarPorId(usuarioId);
        
        if (usuario.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Usuario no encontrado")
                            .error("USER_NOT_FOUND")
                            .build());
        }
        
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .data(usuarioService.mapearAResponse(usuario.get()))
                .build());
    }
}
