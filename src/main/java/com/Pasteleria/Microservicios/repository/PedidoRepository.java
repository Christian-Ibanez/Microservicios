package com.Pasteleria.Microservicios.repository;

import com.Pasteleria.Microservicios.entity.Pedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, String> {
    Page<Pedido> findByUsuarioId(String usuarioId, Pageable pageable);
    Page<Pedido> findByEstado(Pedido.EstadoPedido estado, Pageable pageable);
    List<Pedido> findByFechaPedidoBetween(LocalDateTime inicio, LocalDateTime fin);
    Page<Pedido> findByUsuarioEmailContainingIgnoreCase(String email, Pageable pageable);
}
