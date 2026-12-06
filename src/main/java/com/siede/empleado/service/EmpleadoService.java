package com.siede.empleado.service;

import java.util.List;

import com.siede.empleado.dto.EmpleadoRequestDTO;
import com.siede.empleado.dto.EmpleadoResponseDTO;
import com.siede.empleado.entity.Empleado;
import com.siede.empleado.entity.EmpleadoRol;
import com.siede.empleado.mapper.EmpleadoMapper;
import com.siede.empleado.repository.EmpleadoRepository;
import com.siede.comanda.repository.ComandaRepository;
import com.siede.rol.entity.Rol;
import com.siede.rol.repository.RolRepository;
import com.siede.shared.exception.ConflictException;
import com.siede.shared.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmpleadoService {

    private final EmpleadoRepository repository;
    private final RolRepository rolRepository;
    private final ComandaRepository comandaRepository;
    private final EmpleadoMapper mapper;

    @Transactional
    public EmpleadoResponseDTO create(EmpleadoRequestDTO dto) {
        if (repository.existsByDni(dto.dni())) {
            throw new ConflictException("Ya existe un empleado con el DNI " + dto.dni());
        }
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    @Transactional(readOnly = true)
    public List<EmpleadoResponseDTO> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EmpleadoResponseDTO findById(Long id) {
        return mapper.toResponse(getById(id));
    }

    @Transactional
    public EmpleadoResponseDTO update(Long id, EmpleadoRequestDTO dto) {
        Empleado empleado = getById(id);
        if (!empleado.getDni().equals(dto.dni()) && repository.existsByDni(dto.dni())) {
            throw new ConflictException("Ya existe un empleado con el DNI " + dto.dni());
        }
        empleado.setDni(dto.dni());
        empleado.setNombreCompleto(dto.nombreCompleto());
        empleado.setFechaIngreso(dto.fechaIngreso());
        empleado.setEstado(dto.estado());
        empleado.setTelefono(dto.telefono());
        return mapper.toResponse(repository.save(empleado));
    }

    @Transactional
    public void delete(Long id) {
        Empleado empleado = getById(id);
        if (comandaRepository.existsByMozo_Id(id)) {
            throw new ConflictException("No se puede eliminar el empleado porque tiene comandas asociadas");
        }
        repository.delete(empleado);
    }

    @Transactional
    public EmpleadoResponseDTO asignarRol(Long empleadoId, Long rolId) {
        Empleado empleado = getById(empleadoId);
        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new ResourceNotFoundException("Rol con id " + rolId + " no encontrado"));
        boolean yaAsignado = empleado.getEmpleadoRoles()
                .stream()
                .anyMatch(empleadoRol -> empleadoRol.getRol().getId().equals(rolId));
        if (yaAsignado) {
            throw new ConflictException("El empleado ya tiene asignado el rol " + rol.getNombre());
        }
        EmpleadoRol empleadoRol = new EmpleadoRol();
        empleadoRol.setRol(rol);
        empleado.addEmpleadoRol(empleadoRol);
        return mapper.toResponse(repository.save(empleado));
    }

    @Transactional
    public void quitarRol(Long empleadoId, Long rolId) {
        Empleado empleado = getById(empleadoId);
        EmpleadoRol empleadoRol = empleado.getEmpleadoRoles()
                .stream()
                .filter(asignacion -> asignacion.getRol().getId().equals(rolId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "El empleado no tiene asignado el rol con id " + rolId));
        empleado.removeEmpleadoRol(empleadoRol);
        repository.save(empleado);
    }

    private Empleado getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado con id " + id + " no encontrado"));
    }
}
