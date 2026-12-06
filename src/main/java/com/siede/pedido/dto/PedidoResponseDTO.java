package com.siede.pedido.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import com.siede.pedido.enums.EstadoPedido;

public record PedidoResponseDTO(
        Long pedidoId,
        Long mesaId,
        Long clienteId,
        LocalTime horaInicio,
        LocalTime horaFin,
        LocalDate fechaCreacion,
        EstadoPedido estado,
        BigDecimal total) {
}
