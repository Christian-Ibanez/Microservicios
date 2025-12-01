package com.Pasteleria.Microservicios.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PedidoResponse {
    private String id;
    private String usuarioId;
    private List<DetallePedidoResponse> productos;
    private Double subtotal;
    private Double descuento;
    private Double total;
    private String metodoPago;
    private String tarjetaUltimos4;
    private String estado;
    private String fechaPedido;
    private String direccionEnvio;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DetallePedidoResponse {
        private String productoId;
        private Integer cantidad;
        private Double precio;
        private String nombre;
        private String imagen;
        private String personalizacion;
    }
}
