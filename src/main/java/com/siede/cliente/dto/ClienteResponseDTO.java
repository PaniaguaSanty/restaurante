package com.siede.cliente.dto;

public record ClienteResponseDTO(
        Long clienteId,
        String nombre,
        String telefono,
        String email) {
}
