package com.siede.comanda.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record ComandaUpdateRequestDTO(

        @Size(max = 255, message = "La nota no puede superar 255 caracteres")
        String nota,

        @Min(value = 0, message = "La prioridad no puede ser negativa")
        Integer prioridad) {
}
