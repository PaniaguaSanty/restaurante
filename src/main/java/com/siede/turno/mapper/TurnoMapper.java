package com.siede.turno.mapper;

import com.siede.turno.dto.TurnoRequestDTO;
import com.siede.turno.dto.TurnoResponseDTO;
import com.siede.turno.entity.Turno;

import org.springframework.stereotype.Component;

@Component
public class TurnoMapper {

    public Turno toEntity(TurnoRequestDTO dto) {
        Turno turno = new Turno();
        turno.setNombre(dto.nombre());
        turno.setOrden(dto.orden());
        return turno;
    }

    public void updateEntity(TurnoRequestDTO dto, Turno turno) {
        turno.setNombre(dto.nombre());
        turno.setOrden(dto.orden());
    }

    public TurnoResponseDTO toResponse(Turno turno) {
        return new TurnoResponseDTO(
                turno.getId(),
                turno.getNombre(),
                turno.getOrden());
    }
}
