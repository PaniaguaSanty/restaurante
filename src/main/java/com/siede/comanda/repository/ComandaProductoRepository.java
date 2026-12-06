package com.siede.comanda.repository;

import com.siede.comanda.entity.ComandaProducto;
import com.siede.comanda.entity.ComandaProductoId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ComandaProductoRepository extends JpaRepository<ComandaProducto, ComandaProductoId> {

    @Query("""
            SELECT COUNT(cp) > 0 FROM ComandaProducto cp
            WHERE cp.producto.id = :productoId
            """)
    boolean existsByProducto_Id(@Param("productoId") Long productoId);
}
