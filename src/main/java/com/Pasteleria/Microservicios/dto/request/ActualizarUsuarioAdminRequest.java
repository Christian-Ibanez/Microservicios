package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ActualizarUsuarioAdminRequest {
    private String nombre;
    private Integer descuentoEspecial;
    private Boolean esDuoc;
    private String rol;
}
