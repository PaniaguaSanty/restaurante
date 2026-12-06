package com.siede.reserva.service;

import java.time.LocalDate;
import java.util.List;

import com.siede.cliente.entity.Cliente;
import com.siede.cliente.repository.ClienteRepository;
import com.siede.mesa.entity.Mesa;
import com.siede.mesa.repository.MesaRepository;
import com.siede.reserva.dto.ReservaCreateRequestDTO;
import com.siede.reserva.dto.ReservaEstadoRequestDTO;
import com.siede.reserva.dto.ReservaResponseDTO;
import com.siede.reserva.dto.ReservaUpdateRequestDTO;
import com.siede.reserva.entity.Reserva;
import com.siede.reserva.enums.EstadoReserva;
import com.siede.reserva.mapper.ReservaMapper;
import com.siede.reserva.repository.ReservaRepository;
import com.siede.shared.exception.BusinessException;
import com.siede.shared.exception.ConflictException;
import com.siede.shared.exception.ResourceNotFoundException;
import com.siede.turno.entity.Turno;
import com.siede.turno.repository.TurnoRepository;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository repository;
    private final ClienteRepository clienteRepository;
    private final MesaRepository mesaRepository;
    private final TurnoRepository turnoRepository;
    private final ReservaMapper mapper;

    @Transactional
    public ReservaResponseDTO create(ReservaCreateRequestDTO dto) {
        Cliente cliente = getCliente(dto.clienteId());
        Mesa mesa = getMesa(dto.mesaId());
        Turno turno = getTurno(dto.turnoId());
        validarCapacidad(mesa, dto.cantidadPersonas());
        validarCupo(mesa.getId(), dto.fechaReserva(), turno.getId(), null);
        Reserva reserva = mapper.toEntity(dto, cliente, mesa, turno, LocalDate.now());
        return mapper.toResponse(saveWithCupoCheck(reserva));
    }

    @Transactional(readOnly = true)
    public List<ReservaResponseDTO> findAll(Long clienteId, Long mesaId, EstadoReserva estado) {
        return repository.findWithFilters(clienteId, mesaId, estado).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponseDTO findById(Long id) {
        return mapper.toResponse(getById(id));
    }

    @Transactional
    public ReservaResponseDTO update(Long id, ReservaUpdateRequestDTO dto) {
        Reserva reserva = getById(id);
        if (reserva.getEstado() != EstadoReserva.PENDIENTE && reserva.getEstado() != EstadoReserva.CONFIRMADA) {
            throw new BusinessException("Solo se pueden modificar reservas en estado PENDIENTE o CONFIRMADA");
        }
        Mesa mesa = getMesa(dto.mesaId());
        Turno turno = getTurno(dto.turnoId());
        validarCapacidad(mesa, dto.cantidadPersonas());
        validarCupo(mesa.getId(), dto.fechaReserva(), turno.getId(), reserva.getId());
        mapper.updateEntity(dto, reserva, mesa, turno);
        return mapper.toResponse(saveWithCupoCheck(reserva));
    }

    @Transactional
    public ReservaResponseDTO cambiarEstado(Long id, ReservaEstadoRequestDTO dto) {
        Reserva reserva = getById(id);
        validarTransicion(reserva.getEstado(), dto.estado());
        reserva.setEstado(dto.estado());
        return mapper.toResponse(repository.save(reserva));
    }

    private Reserva saveWithCupoCheck(Reserva reserva) {
        try {
            return repository.saveAndFlush(reserva);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Ya existe una reserva activa para esa mesa, fecha y turno");
        }
    }

    private void validarCupo(Long mesaId, LocalDate fechaReserva, Long turnoId, Long excludeId) {
        long ocupado = repository.countCupoOcupado(mesaId, fechaReserva, turnoId, EstadoReserva.CANCELADA, excludeId);
        if (ocupado > 0) {
            throw new ConflictException("La mesa ya tiene una reserva activa para esa fecha y turno");
        }
    }

    private void validarTransicion(EstadoReserva actual, EstadoReserva nuevo) {
        boolean valida = switch (actual) {
            case PENDIENTE -> nuevo == EstadoReserva.CONFIRMADA || nuevo == EstadoReserva.CANCELADA;
            case CONFIRMADA -> nuevo == EstadoReserva.COMPLETADA || nuevo == EstadoReserva.CANCELADA;
            case CANCELADA, COMPLETADA -> false;
        };
        if (!valida) {
            throw new BusinessException("Transicion de estado invalida de " + actual + " a " + nuevo);
        }
    }

    private void validarCapacidad(Mesa mesa, Integer cantidadPersonas) {
        if (cantidadPersonas > mesa.getCapacidad()) {
            throw new BusinessException("La cantidad de personas (" + cantidadPersonas
                    + ") supera la capacidad de la mesa (" + mesa.getCapacidad() + ")");
        }
    }

    private Cliente getCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente con id " + id + " no encontrado"));
    }

    private Mesa getMesa(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mesa con id " + id + " no encontrada"));
    }

    private Turno getTurno(Long id) {
        return turnoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Turno con id " + id + " no encontrado"));
    }

    private Reserva getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva con id " + id + " no encontrada"));
    }
}
