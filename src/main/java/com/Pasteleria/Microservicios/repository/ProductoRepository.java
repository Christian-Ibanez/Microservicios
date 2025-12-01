package com.Pasteleria.Microservicios.repository;

import com.Pasteleria.Microservicios.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, String> {
    Optional<Producto> findByCodigo(String codigo);
    List<Producto> findByCategoria(String categoria);
    
    @Query("SELECT DISTINCT p.categoria FROM Producto p")
    List<String> findAllCategorias();
    
    @Query("SELECT p FROM Producto p WHERE p.nombre LIKE %:busqueda% OR p.descripcion LIKE %:busqueda%")
    List<Producto> buscarPorNombreODescripcion(@Param("busqueda") String busqueda);
}
