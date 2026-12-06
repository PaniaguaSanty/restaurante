package com.siede.comanda.dto;

import java.math.BigDecimal;

public record ComandaItemResponseDTO(
        Long productoId,
        String productoNombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal) {
}
