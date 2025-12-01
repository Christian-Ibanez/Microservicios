package com.Pasteleria.Microservicios.repository;

import com.Pasteleria.Microservicios.entity.DescuentoCodigo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DescuentoCodigoRepository extends JpaRepository<DescuentoCodigo, String> {
    Optional<DescuentoCodigo> findByCodigo(String codigo);
    Optional<DescuentoCodigo> findByCodigoAndActivoTrue(String codigo);
}
