package com.Pasteleria.Microservicios.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioResponse {
    private String id;
    private String email;
    private String nombre;
    private String direccion;
    private String telefono;
    private String rol;
    private String fechaNacimiento;
    private Integer descuentoEspecial;
    private String codigoDescuento;
    private Boolean esDuoc;
}
