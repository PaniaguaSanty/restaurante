package com.siede.turno.dto;

public record TurnoResponseDTO(
        Long turnoId,
        String nombre,
        Integer orden) {
}
