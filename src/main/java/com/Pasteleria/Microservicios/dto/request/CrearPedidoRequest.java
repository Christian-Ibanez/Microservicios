package com.Pasteleria.Microservicios.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class CrearPedidoRequest {
    @NotNull(message = "Los productos son requeridos")
    private List<ItemPedidoRequest> productos;
    
    @NotBlank(message = "La dirección de envío es requerida")
    private String direccionEnvio;
    
    @NotBlank(message = "El método de pago es requerido")
    private String metodoPago;
    
    private String tarjetaUltimos4;
    
    private String codigoDescuento;
    
    @Data
    public static class ItemPedidoRequest {
        @NotBlank(message = "El ID del producto es requerido")
        private String productoId;
        
        @NotNull(message = "La cantidad es requerida")
        private Integer cantidad;
        
        private String personalizacion;
    }
}
