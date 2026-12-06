package com.siede.pedido.dto;

import jakarta.validation.constraints.NotNull;

public record PedidoUpdateRequestDTO(

        @NotNull(message = "La mesa es obligatoria")
        Long mesaId,

        Long clienteId) {
}
