package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ActualizarStockRequest {
    @NotNull(message = "El nuevo stock es requerido")
    private Integer nuevoStock;
}
