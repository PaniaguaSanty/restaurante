package com.siede.turno.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TurnoRequestDTO(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 20, message = "El nombre no puede superar 20 caracteres")
        String nombre,

        @NotNull(message = "El orden es obligatorio")
        @Min(value = 0, message = "El orden no puede ser negativo")
        Integer orden) {
}
