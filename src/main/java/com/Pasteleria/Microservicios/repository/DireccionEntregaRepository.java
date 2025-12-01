package com.Pasteleria.Microservicios.repository;

import com.Pasteleria.Microservicios.entity.DireccionEntrega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DireccionEntregaRepository extends JpaRepository<DireccionEntrega, String> {
    List<DireccionEntrega> findByUsuarioId(String usuarioId);
}
