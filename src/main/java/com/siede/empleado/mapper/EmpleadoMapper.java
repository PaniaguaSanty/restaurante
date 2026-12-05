package com.siede.empleado.mapper;

import java.util.List;

import com.siede.empleado.dto.EmpleadoRequestDTO;
import com.siede.empleado.dto.EmpleadoResponseDTO;
import com.siede.empleado.entity.Empleado;
import com.siede.rol.dto.RolResumenDTO;

import org.springframework.stereotype.Component;

@Component
public class EmpleadoMapper {

    public Empleado toEntity(EmpleadoRequestDTO dto) {
        Empleado empleado = new Empleado();
        empleado.setDni(dto.dni());
        empleado.setNombreCompleto(dto.nombreCompleto());
        empleado.setFechaIngreso(dto.fechaIngreso());
        empleado.setEstado(dto.estado());
        empleado.setTelefono(dto.telefono());
        return empleado;
    }

    public EmpleadoResponseDTO toResponse(Empleado empleado) {
        List<RolResumenDTO> roles = empleado.getEmpleadoRoles()
                .stream()
                .map(empleadoRol -> new RolResumenDTO(
                        empleadoRol.getRol().getId(),
                        empleadoRol.getRol().getNombre(),
                        empleadoRol.getRol().getDescripcion()))
                .toList();
        return new EmpleadoResponseDTO(
                empleado.getId(),
                empleado.getDni(),
                empleado.getNombreCompleto(),
                empleado.getFechaIngreso(),
                empleado.getEstado(),
                empleado.getTelefono(),
                roles);
    }
}
