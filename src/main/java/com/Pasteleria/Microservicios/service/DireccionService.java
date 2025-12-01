package com.Pasteleria.Microservicios.service;

import com.Pasteleria.Microservicios.entity.DireccionEntrega;
import com.Pasteleria.Microservicios.entity.Usuario;
import com.Pasteleria.Microservicios.repository.DireccionEntregaRepository;
import com.Pasteleria.Microservicios.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DireccionService {
    
    @Autowired
    private DireccionEntregaRepository direccionRepository;
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    public DireccionEntrega agregarDireccion(String usuarioId, String direccion) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        
        DireccionEntrega nuevaDireccion = DireccionEntrega.builder()
                .usuario(usuario)
                .direccion(direccion)
                .build();
        
        return direccionRepository.save(nuevaDireccion);
    }
    
    public List<DireccionEntrega> listarDirecciones(String usuarioId) {
        return direccionRepository.findByUsuarioId(usuarioId);
    }
    
    public void eliminarDireccion(String direccionId) {
        direccionRepository.deleteById(direccionId);
    }
}
