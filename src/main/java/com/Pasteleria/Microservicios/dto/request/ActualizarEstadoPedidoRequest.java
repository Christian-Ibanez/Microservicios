package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ActualizarEstadoPedidoRequest {
    @NotBlank(message = "El estado es requerido")
    private String estado;
}
