package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CambiarRolRequest {
    @NotBlank(message = "El rol es requerido")
    private String rol;
}
