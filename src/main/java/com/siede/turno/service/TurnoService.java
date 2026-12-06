package com.siede.turno.service;

import java.util.List;

import com.siede.reserva.repository.ReservaRepository;
import com.siede.shared.exception.ConflictException;
import com.siede.shared.exception.ResourceNotFoundException;
import com.siede.turno.dto.TurnoRequestDTO;
import com.siede.turno.dto.TurnoResponseDTO;
import com.siede.turno.entity.Turno;
import com.siede.turno.mapper.TurnoMapper;
import com.siede.turno.repository.TurnoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TurnoService {

    private final TurnoRepository repository;
    private final ReservaRepository reservaRepository;
    private final TurnoMapper mapper;

    @Transactional
    public TurnoResponseDTO create(TurnoRequestDTO dto) {
        if (repository.existsByNombreIgnoreCase(dto.nombre())) {
            throw new ConflictException("Ya existe un turno con el nombre " + dto.nombre());
        }
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    @Transactional(readOnly = true)
    public List<TurnoResponseDTO> findAll() {
        return repository.findAllByOrderByOrdenAscIdAsc().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TurnoResponseDTO findById(Long id) {
        return mapper.toResponse(getById(id));
    }

    @Transactional
    public TurnoResponseDTO update(Long id, TurnoRequestDTO dto) {
        Turno turno = getById(id);
        if (!turno.getNombre().equalsIgnoreCase(dto.nombre())
                && repository.existsByNombreIgnoreCase(dto.nombre())) {
            throw new ConflictException("Ya existe un turno con el nombre " + dto.nombre());
        }
        mapper.updateEntity(dto, turno);
        return mapper.toResponse(repository.save(turno));
    }

    @Transactional
    public void delete(Long id) {
        Turno turno = getById(id);
        if (reservaRepository.existsByTurno_Id(id)) {
            throw new ConflictException("No se puede eliminar el turno porque tiene reservas asociadas");
        }
        repository.delete(turno);
    }

    private Turno getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno con id " + id + " no encontrado"));
    }
}
