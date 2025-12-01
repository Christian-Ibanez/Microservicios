package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DireccionRequest {
    @NotBlank(message = "La dirección es requerida")
    private String direccion;
}
