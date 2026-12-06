package com.siede.mesa.mapper;

import com.siede.mesa.dto.MesaRequestDTO;
import com.siede.mesa.dto.MesaResponseDTO;
import com.siede.mesa.entity.Mesa;

import org.springframework.stereotype.Component;

@Component
public class MesaMapper {

    public Mesa toEntity(MesaRequestDTO dto) {
        Mesa mesa = new Mesa();
        mesa.setCapacidad(dto.capacidad());
        mesa.setNumero(dto.numero());
        mesa.setUbicacion(dto.ubicacion());
        if (dto.estado() != null) {
            mesa.setEstado(dto.estado());
        }
        return mesa;
    }

    public void updateEntity(MesaRequestDTO dto, Mesa mesa) {
        mesa.setCapacidad(dto.capacidad());
        mesa.setNumero(dto.numero());
        mesa.setUbicacion(dto.ubicacion());
        if (dto.estado() != null) {
            mesa.setEstado(dto.estado());
        }
    }

    public MesaResponseDTO toResponse(Mesa mesa) {
        return new MesaResponseDTO(
                mesa.getId(),
                mesa.getCapacidad(),
                mesa.getEstado(),
                mesa.getNumero(),
                mesa.getUbicacion());
    }
}
