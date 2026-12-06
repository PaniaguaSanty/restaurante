package com.siede.cliente.mapper;

import com.siede.cliente.dto.ClienteRequestDTO;
import com.siede.cliente.dto.ClienteResponseDTO;
import com.siede.cliente.entity.Cliente;

import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteRequestDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setNombre(dto.nombre());
        cliente.setTelefono(dto.telefono());
        cliente.setEmail(dto.email());
        return cliente;
    }

    public void updateEntity(ClienteRequestDTO dto, Cliente cliente) {
        cliente.setNombre(dto.nombre());
        cliente.setTelefono(dto.telefono());
        cliente.setEmail(dto.email());
    }

    public ClienteResponseDTO toResponse(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getTelefono(),
                cliente.getEmail());
    }
}
