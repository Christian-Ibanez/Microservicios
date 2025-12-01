package com.Pasteleria.Microservicios.service;

import com.Pasteleria.Microservicios.entity.DescuentoCodigo;
import com.Pasteleria.Microservicios.repository.DescuentoCodigoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class DescuentoService {
    
    @Autowired
    private DescuentoCodigoRepository descuentoRepository;
    
    public DescuentoCodigo crearDescuento(String codigo, Integer porcentaje, String descripcion, Boolean activo) {
        if (descuentoRepository.findByCodigo(codigo).isPresent()) {
            throw new RuntimeException("El código de descuento ya existe");
        }
        
        DescuentoCodigo descuento = DescuentoCodigo.builder()
                .codigo(codigo.toUpperCase())
                .porcentaje(porcentaje)
                .descripcion(descripcion)
                .activo(activo != null ? activo : true)
                .build();
        
        return descuentoRepository.save(descuento);
    }
    
    public Optional<DescuentoCodigo> buscarPorCodigo(String codigo) {
        return descuentoRepository.findByCodigoAndActivoTrue(codigo.toUpperCase());
    }
    
    public List<DescuentoCodigo> listarTodos() {
        return descuentoRepository.findAll();
    }
    
    public Double calcularDescuento(String codigo, Double monto) {
        Optional<DescuentoCodigo> descuento = buscarPorCodigo(codigo);
        
        if (descuento.isEmpty()) {
            throw new RuntimeException("Código de descuento inválido o expirado");
        }
        
        Double porcentajeDescuento = descuento.get().getPorcentaje().doubleValue();
        return monto * (porcentajeDescuento / 100.0);
    }
    
    public Boolean validarCodigo(String codigo) {
        return descuentoRepository.findByCodigoAndActivoTrue(codigo.toUpperCase()).isPresent();
    }
}
