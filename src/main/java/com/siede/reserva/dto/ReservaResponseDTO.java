package com.siede.reserva.dto;

import java.time.LocalDate;

import com.siede.reserva.enums.EstadoReserva;

public record ReservaResponseDTO(
        Long reservaId,
        EstadoReserva estado,
        Integer cantidadPersonas,
        Long clienteId,
        Long mesaId,
        Long turnoId,
        String turnoNombre,
        LocalDate fechaCreacion,
        LocalDate fechaReserva,
        String observacion) {
}
