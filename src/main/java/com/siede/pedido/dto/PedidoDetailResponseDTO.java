package com.siede.pedido.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.siede.comanda.dto.ComandaResponseDTO;
import com.siede.pedido.enums.EstadoPedido;

public record PedidoDetailResponseDTO(
        Long pedidoId,
        Long mesaId,
        Long clienteId,
        LocalTime horaInicio,
        LocalTime horaFin,
        LocalDate fechaCreacion,
        EstadoPedido estado,
        List<ComandaResponseDTO> comandas,
        BigDecimal total) {
}
