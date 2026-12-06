package com.siede.mesa.dto;

import com.siede.mesa.enums.EstadoMesa;

public record MesaResponseDTO(
        Long mesaId,
        Integer capacidad,
        EstadoMesa estado,
        Integer numero,
        String ubicacion) {
}
