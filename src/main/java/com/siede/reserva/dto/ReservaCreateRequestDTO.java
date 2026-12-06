package com.siede.reserva.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReservaCreateRequestDTO(

        @NotNull(message = "El cliente es obligatorio")
        Long clienteId,

        @NotNull(message = "La mesa es obligatoria")
        Long mesaId,

        @NotNull(message = "El turno es obligatorio")
        Long turnoId,

        @NotNull(message = "La cantidad de personas es obligatoria")
        @Min(value = 1, message = "La cantidad de personas debe ser mayor a 0")
        Integer cantidadPersonas,

        @NotNull(message = "La fecha de reserva es obligatoria")
        @FutureOrPresent(message = "La fecha de reserva no puede ser pasada")
        LocalDate fechaReserva,

        @Size(max = 100, message = "La observacion no puede superar 100 caracteres")
        String observacion) {
}
