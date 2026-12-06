package com.siede.pedido.dto;

import jakarta.validation.constraints.NotNull;

public record PedidoCreateRequestDTO(

        @NotNull(message = "La mesa es obligatoria")
        Long mesaId,

        Long clienteId) {
}
