package com.siede.reserva.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.siede.reserva.entity.Reserva;
import com.siede.reserva.enums.EstadoReserva;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    boolean existsByCliente_Id(Long clienteId);

    boolean existsByMesa_Id(Long mesaId);

    boolean existsByTurno_Id(Long turnoId);

    @Override
    @EntityGraph(attributePaths = { "turno" })
    List<Reserva> findAll();

    @Override
    @EntityGraph(attributePaths = { "turno" })
    Optional<Reserva> findById(Long id);

    @EntityGraph(attributePaths = { "turno" })
    @Query("""
            SELECT r FROM Reserva r
            WHERE (:clienteId IS NULL OR r.cliente.id = :clienteId)
              AND (:mesaId IS NULL OR r.mesa.id = :mesaId)
              AND (:estado IS NULL OR r.estado = :estado)
            """)
    List<Reserva> findWithFilters(@Param("clienteId") Long clienteId,
            @Param("mesaId") Long mesaId,
            @Param("estado") EstadoReserva estado);

    @Query("""
            SELECT COUNT(r) FROM Reserva r
            WHERE r.mesa.id = :mesaId
              AND r.fechaReserva = :fechaReserva
              AND r.turno.id = :turnoId
              AND r.estado <> :estadoExcluido
              AND (:excludeId IS NULL OR r.id <> :excludeId)
            """)
    long countCupoOcupado(@Param("mesaId") Long mesaId,
            @Param("fechaReserva") LocalDate fechaReserva,
            @Param("turnoId") Long turnoId,
            @Param("estadoExcluido") EstadoReserva estadoExcluido,
            @Param("excludeId") Long excludeId);
}
