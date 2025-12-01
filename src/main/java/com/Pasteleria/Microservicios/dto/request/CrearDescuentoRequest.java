package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CrearDescuentoRequest {
    @NotBlank(message = "El código es requerido")
    private String codigo;
    
    @NotNull(message = "El porcentaje es requerido")
    private Integer porcentaje;
    
    private String descripcion;
    
    private Boolean activo = true;
}
