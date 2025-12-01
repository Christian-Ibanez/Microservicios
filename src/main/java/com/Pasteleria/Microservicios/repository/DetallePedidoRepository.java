package com.Pasteleria.Microservicios.repository;

import com.Pasteleria.Microservicios.entity.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetallePedidoRepository extends JpaRepository<DetallePedido, String> {
}
