package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CrearProductoRequest {
    @NotBlank(message = "El nombre es requerido")
    private String nombre;
    
    private String descripcion;
    
    @NotNull(message = "El precio es requerido")
    private Double precio;
    
    @NotBlank(message = "La categoría es requerida")
    private String categoria;
    
    @NotNull(message = "El stock es requerido")
    private Integer stock;
    
    private Boolean esPersonalizable = false;
    
    private String imagen;
}
