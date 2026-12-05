package com.siede.rol.mapper;

import com.siede.rol.dto.RolRequestDTO;
import com.siede.rol.dto.RolResponseDTO;
import com.siede.rol.dto.RolResumenDTO;
import com.siede.rol.entity.Rol;

import org.springframework.stereotype.Component;

@Component
public class RolMapper {

    public Rol toEntity(RolRequestDTO dto) {
        Rol rol = new Rol();
        rol.setNombre(dto.nombre());
        rol.setDescripcion(dto.descripcion());
        return rol;
    }

    public RolResponseDTO toResponse(Rol rol) {
        return new RolResponseDTO(
                rol.getId(),
                rol.getNombre(),
                rol.getDescripcion());
    }

    public RolResumenDTO toResumen(Rol rol) {
        return new RolResumenDTO(
                rol.getId(),
                rol.getNombre(),
                rol.getDescripcion());
    }
}
