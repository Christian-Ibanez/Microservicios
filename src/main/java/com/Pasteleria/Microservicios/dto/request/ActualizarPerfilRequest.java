package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ActualizarPerfilRequest {
    private String nombre;
    private String telefono;
    private String direccion;
    private String fechaNacimiento;
}
