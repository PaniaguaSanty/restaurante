package com.siede.cliente.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequestDTO(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
        String nombre,

        @Size(max = 100, message = "El telefono no puede superar 100 caracteres")
        String telefono,

        @Email(message = "El email no tiene un formato valido")
        @Size(max = 100, message = "El email no puede superar 100 caracteres")
        String email) {
}
