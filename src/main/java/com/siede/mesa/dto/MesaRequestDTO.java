package com.siede.mesa.dto;

import com.siede.mesa.enums.EstadoMesa;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MesaRequestDTO(

        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad debe ser mayor a 0")
        Integer capacidad,

        @NotNull(message = "El numero es obligatorio")
        @Min(value = 1, message = "El numero debe ser mayor a 0")
        Integer numero,

        @Size(max = 20, message = "La ubicacion no puede superar 20 caracteres")
        String ubicacion,

        EstadoMesa estado) {
}
