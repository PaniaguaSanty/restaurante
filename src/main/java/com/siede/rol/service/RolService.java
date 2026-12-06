package com.siede.rol.service;

import java.util.List;

import com.siede.empleado.repository.EmpleadoRolRepository;
import com.siede.rol.dto.RolRequestDTO;
import com.siede.rol.dto.RolResponseDTO;
import com.siede.rol.entity.Rol;
import com.siede.rol.mapper.RolMapper;
import com.siede.rol.repository.RolRepository;
import com.siede.shared.exception.ConflictException;
import com.siede.shared.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RolService {

    private final RolRepository repository;
    private final EmpleadoRolRepository empleadoRolRepository;
    private final RolMapper mapper;

    @Transactional
    public RolResponseDTO create(RolRequestDTO dto) {
        if (repository.existsByNombreIgnoreCase(dto.nombre())) {
            throw new ConflictException("Ya existe un rol con el nombre " + dto.nombre());
        }
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    @Transactional(readOnly = true)
    public List<RolResponseDTO> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public RolResponseDTO findById(Long id) {
        return mapper.toResponse(getById(id));
    }

    @Transactional
    public RolResponseDTO update(Long id, RolRequestDTO dto) {
        Rol rol = getById(id);
        if (!rol.getNombre().equalsIgnoreCase(dto.nombre())
                && repository.existsByNombreIgnoreCase(dto.nombre())) {
            throw new ConflictException("Ya existe un rol con el nombre " + dto.nombre());
        }
        rol.setNombre(dto.nombre());
        rol.setDescripcion(dto.descripcion());
        return mapper.toResponse(repository.save(rol));
    }

    @Transactional
    public void delete(Long id) {
        Rol rol = getById(id);
        if (empleadoRolRepository.countByRolId(id) > 0) {
            throw new ConflictException("No se puede eliminar el rol porque tiene empleados asignados");
        }
        repository.delete(rol);
    }

    private Rol getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol con id " + id + " no encontrado"));
    }
}
