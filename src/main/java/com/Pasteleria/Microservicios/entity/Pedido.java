package com.Pasteleria.Microservicios.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "pedidos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pedido {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;
    
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<DetallePedido> detalles = new HashSet<>();
    
    @Column(nullable = false)
    private Double subtotal;
    
    @Column(nullable = false)
    private Double descuento = 0.0;
    
    @Column(nullable = false)
    private Double total;
    
    @Column(nullable = false)
    private String metodoPago;
    
    private String tarjetaUltimos4;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPedido estado;
    
    @Column(nullable = false)
    private String direccionEnvio;
    
    @Column(name = "fecha_pedido")
    private LocalDateTime fechaPedido;
    
    @Column(name = "fecha_entrega")
    private LocalDateTime fechaEntrega;
    
    @Column(name = "fecha_cancelacion")
    private LocalDateTime fechaCancelacion;
    
    private String codigoDescuentoAplicado;
    
    @PrePersist
    protected void onCreate() {
        fechaPedido = LocalDateTime.now();
        estado = EstadoPedido.PENDIENTE;
    }
    
    public enum EstadoPedido {
        PENDIENTE, PREPARACION, ENVIADO, ENTREGADO, CANCELADO
    }
}
