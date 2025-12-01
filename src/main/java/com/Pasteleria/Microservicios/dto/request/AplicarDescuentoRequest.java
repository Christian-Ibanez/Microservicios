package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AplicarDescuentoRequest {
    @NotBlank(message = "El código de descuento es requerido")
    private String codigoDescuento;
    
    private Double montoOriginal;
}
