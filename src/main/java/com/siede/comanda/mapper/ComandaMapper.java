package com.siede.comanda.mapper;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import com.siede.comanda.dto.ComandaItemResponseDTO;
import com.siede.comanda.dto.ComandaResponseDTO;
import com.siede.comanda.entity.Comanda;
import com.siede.comanda.entity.ComandaProducto;

import org.springframework.stereotype.Component;

@Component
public class ComandaMapper {

    public ComandaResponseDTO toResponse(Comanda comanda) {
        List<ComandaItemResponseDTO> items = comanda.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getProducto().getId()))
                .map(this::toItemResponse)
                .toList();
        BigDecimal total = items.stream()
                .map(ComandaItemResponseDTO::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ComandaResponseDTO(
                comanda.getId(),
                comanda.getPedido().getId(),
                comanda.getMozo().getId(),
                comanda.getMozo().getNombreCompleto(),
                comanda.getNota(),
                comanda.getPrioridad(),
                items,
                total);
    }

    private ComandaItemResponseDTO toItemResponse(ComandaProducto item) {
        BigDecimal subtotal = item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad()));
        return new ComandaItemResponseDTO(
                item.getProducto().getId(),
                item.getProducto().getNombre(),
                item.getCantidad(),
                item.getPrecioUnitario(),
                subtotal);
    }
}
