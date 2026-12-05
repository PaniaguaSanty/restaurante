package com.siede.empleado.dto;

import java.time.LocalDate;

import com.siede.shared.enums.Estado;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EmpleadoRequestDTO(

        @NotBlank(message = "El DNI es obligatorio")
        @Size(max = 20, message = "El DNI no puede superar 20 caracteres")
        String dni,

        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 100, message = "El nombre completo no puede superar 100 caracteres")
        String nombreCompleto,

        @NotNull(message = "La fecha de ingreso es obligatoria")
        LocalDate fechaIngreso,

        @NotNull(message = "El estado es obligatorio")
        Estado estado,

        @Size(max = 50, message = "El telefono no puede superar 50 caracteres")
        String telefono) {
}
