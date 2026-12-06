package com.siede.comanda.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComandaCreateRequestDTO(

        @NotNull(message = "El empleado es obligatorio")
        Long empleadoId,

        @Size(max = 255, message = "La nota no puede superar 255 caracteres")
        String nota,

        @Min(value = 0, message = "La prioridad no puede ser negativa")
        Integer prioridad,

        @NotEmpty(message = "La comanda debe tener al menos un producto")
        List<@Valid ComandaItemRequestDTO> items) {
}
