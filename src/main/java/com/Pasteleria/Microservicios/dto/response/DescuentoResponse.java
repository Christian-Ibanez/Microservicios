package com.Pasteleria.Microservicios.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DescuentoResponse {
    private boolean valido;
    private Integer porcentaje;
    private String descripcion;
    private Double descuento;
    private Double montoFinal;
}
