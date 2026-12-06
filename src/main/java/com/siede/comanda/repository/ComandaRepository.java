package com.siede.comanda.repository;

import java.util.List;
import java.util.Optional;

import com.siede.comanda.entity.Comanda;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ComandaRepository extends JpaRepository<Comanda, Long> {

    boolean existsByMozo_Id(Long empleadoId);

    @Override
    @EntityGraph(attributePaths = { "pedido", "mozo" })
    List<Comanda> findAll();

    @Override
    @EntityGraph(attributePaths = { "pedido", "mozo", "items", "items.producto" })
    Optional<Comanda> findById(Long id);

    @EntityGraph(attributePaths = { "pedido", "mozo" })
    @Query("""
            SELECT c FROM Comanda c
            WHERE (:empleadoId IS NULL OR c.mozo.id = :empleadoId)
              AND (:pedidoId IS NULL OR c.pedido.id = :pedidoId)
            """)
    List<Comanda> findWithFilters(@Param("empleadoId") Long empleadoId,
            @Param("pedidoId") Long pedidoId);

    @EntityGraph(attributePaths = { "pedido", "mozo" })
    List<Comanda> findByPedido_IdOrderByIdAsc(Long pedidoId);
}
