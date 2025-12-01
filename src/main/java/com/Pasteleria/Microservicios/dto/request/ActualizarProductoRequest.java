package com.Pasteleria.Microservicios.dto.request;

import lombok.Data;

@Data
public class ActualizarProductoRequest {
    private String nombre;
    private String descripcion;
    private Double precio;
    private Integer stock;
    private Boolean esPersonalizable;
}
