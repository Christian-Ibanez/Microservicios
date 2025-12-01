package com.Pasteleria.Microservicios.service;

import com.Pasteleria.Microservicios.entity.Usuario;
import com.Pasteleria.Microservicios.dto.request.RegistroRequest;
import com.Pasteleria.Microservicios.dto.response.UsuarioResponse;
import com.Pasteleria.Microservicios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UsuarioService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public Usuario registrarUsuario(RegistroRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }
        
        Usuario usuario = Usuario.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .nombre(request.getNombre())
                .telefono(request.getTelefono())
                .direccion(request.getDireccion())
                .rol(Usuario.Rol.USER)
                .descuentoEspecial(0)
                .esDuoc(false)
                .build();
        
        return usuarioRepository.save(usuario);
    }
    
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }
    
    public Optional<Usuario> buscarPorId(String id) {
        return usuarioRepository.findById(id);
    }
    
    public Usuario actualizarPerfil(String id, String nombre, String telefono, String direccion, String fechaNacimiento) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        if (nombre != null && !nombre.isEmpty()) {
            usuario.setNombre(nombre);
        }
        if (telefono != null && !telefono.isEmpty()) {
            usuario.setTelefono(telefono);
        }
        if (direccion != null && !direccion.isEmpty()) {
            usuario.setDireccion(direccion);
        }
        if (fechaNacimiento != null && !fechaNacimiento.isEmpty()) {
            usuario.setFechaNacimiento(fechaNacimiento);
        }
        
        return usuarioRepository.save(usuario);
    }
    
    public void cambiarPassword(String id, String passwordActual, String passwordNueva) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        if (!passwordEncoder.matches(passwordActual, usuario.getPassword())) {
            throw new RuntimeException("La contraseña actual es incorrecta");
        }
        
        usuario.setPassword(passwordEncoder.encode(passwordNueva));
        usuarioRepository.save(usuario);
    }
    
    public boolean verificarPassword(String passwordIngresada, String passwordEncriptada) {
        return passwordEncoder.matches(passwordIngresada, passwordEncriptada);
    }
    
    public UsuarioResponse mapearAResponse(Usuario usuario) {
        return UsuarioResponse.builder()
                .id(usuario.getId())
                .email(usuario.getEmail())
                .nombre(usuario.getNombre())
                .direccion(usuario.getDireccion())
                .telefono(usuario.getTelefono())
                .rol(usuario.getRol().toString())
                .fechaNacimiento(usuario.getFechaNacimiento())
                .descuentoEspecial(usuario.getDescuentoEspecial())
                .codigoDescuento(usuario.getCodigoDescuento())
                .esDuoc(usuario.getEsDuoc())
                .build();
    }
}
