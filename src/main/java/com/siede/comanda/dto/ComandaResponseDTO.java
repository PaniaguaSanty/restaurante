package com.siede.comanda.dto;

import java.math.BigDecimal;
import java.util.List;

public record ComandaResponseDTO(
        Long comandaId,
        Long pedidoId,
        Long empleadoId,
        String mozoNombre,
        String nota,
        Integer prioridad,
        List<ComandaItemResponseDTO> items,
        BigDecimal total) {
}
