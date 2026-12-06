package com.siede.reserva.dto;

import com.siede.reserva.enums.EstadoReserva;

import jakarta.validation.constraints.NotNull;

public record ReservaEstadoRequestDTO(

        @NotNull(message = "El estado es obligatorio")
        EstadoReserva estado) {
}
