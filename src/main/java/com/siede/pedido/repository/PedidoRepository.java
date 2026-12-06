package com.siede.pedido.repository;

import java.util.List;
import java.util.Optional;

import com.siede.pedido.entity.Pedido;
import com.siede.pedido.enums.EstadoPedido;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    boolean existsByMesa_Id(Long mesaId);

    boolean existsByCliente_Id(Long clienteId);

    @Override
    @EntityGraph(attributePaths = { "mesa", "cliente" })
    List<Pedido> findAll();

    @Override
    @EntityGraph(attributePaths = { "mesa", "cliente" })
    Optional<Pedido> findById(Long id);

    @EntityGraph(attributePaths = { "mesa", "cliente" })
    @Query("""
            SELECT p FROM Pedido p
            WHERE (:mesaId IS NULL OR p.mesa.id = :mesaId)
              AND (:clienteId IS NULL OR p.cliente.id = :clienteId)
              AND (:estado IS NULL OR p.estado = :estado)
            """)
    List<Pedido> findWithFilters(@Param("mesaId") Long mesaId,
            @Param("clienteId") Long clienteId,
            @Param("estado") EstadoPedido estado);
}
