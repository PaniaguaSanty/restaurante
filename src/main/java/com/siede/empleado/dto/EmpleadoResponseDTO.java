package com.siede.empleado.dto;

import java.time.LocalDate;
import java.util.List;

import com.siede.rol.dto.RolResumenDTO;
import com.siede.shared.enums.Estado;

public record EmpleadoResponseDTO(
        Long empleadoId,
        String dni,
        String nombreCompleto,
        LocalDate fechaIngreso,
        Estado estado,
        String telefono,
        List<RolResumenDTO> roles) {
}
