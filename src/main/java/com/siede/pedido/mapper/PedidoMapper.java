package com.siede.pedido.mapper;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import com.siede.comanda.dto.ComandaResponseDTO;
import com.siede.comanda.mapper.ComandaMapper;
import com.siede.pedido.dto.PedidoDetailResponseDTO;
import com.siede.pedido.dto.PedidoResponseDTO;
import com.siede.pedido.entity.Pedido;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PedidoMapper {

    private final ComandaMapper comandaMapper;

    public PedidoResponseDTO toResponse(Pedido pedido) {
        BigDecimal total = pedido.getComandas().stream()
                .flatMap(comanda -> comanda.getItems().stream())
                .map(item -> item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getMesa().getId(),
                pedido.getCliente() != null ? pedido.getCliente().getId() : null,
                pedido.getHoraInicio(),
                pedido.getHoraFin(),
                pedido.getFechaCreacion(),
                pedido.getEstado(),
                total);
    }

    public PedidoDetailResponseDTO toDetailResponse(Pedido pedido) {
        List<ComandaResponseDTO> comandas = pedido.getComandas().stream()
                .sorted(Comparator.comparing(comanda -> comanda.getId()))
                .map(comandaMapper::toResponse)
                .toList();
        BigDecimal total = comandas.stream()
                .map(ComandaResponseDTO::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PedidoDetailResponseDTO(
                pedido.getId(),
                pedido.getMesa().getId(),
                pedido.getCliente() != null ? pedido.getCliente().getId() : null,
                pedido.getHoraInicio(),
                pedido.getHoraFin(),
                pedido.getFechaCreacion(),
                pedido.getEstado(),
                comandas,
                total);
    }
}
