package com.siede.pedido.dto;

import com.siede.pedido.enums.EstadoPedido;

import jakarta.validation.constraints.NotNull;

public record PedidoEstadoRequestDTO(

        @NotNull(message = "El estado es obligatorio")
        EstadoPedido estado) {
}
