package com.siede.pedido.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.siede.cliente.entity.Cliente;
import com.siede.cliente.repository.ClienteRepository;
import com.siede.mesa.entity.Mesa;
import com.siede.mesa.repository.MesaRepository;
import com.siede.pedido.dto.PedidoCreateRequestDTO;
import com.siede.pedido.dto.PedidoDetailResponseDTO;
import com.siede.pedido.dto.PedidoEstadoRequestDTO;
import com.siede.pedido.dto.PedidoResponseDTO;
import com.siede.pedido.dto.PedidoUpdateRequestDTO;
import com.siede.pedido.entity.Pedido;
import com.siede.pedido.enums.EstadoPedido;
import com.siede.pedido.mapper.PedidoMapper;
import com.siede.pedido.repository.PedidoRepository;
import com.siede.shared.exception.ConflictException;
import com.siede.shared.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository repository;
    private final MesaRepository mesaRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoMapper mapper;

    @Transactional
    public PedidoResponseDTO create(PedidoCreateRequestDTO dto) {
        Pedido pedido = new Pedido();
        pedido.setMesa(getMesa(dto.mesaId()));
        pedido.setCliente(dto.clienteId() != null ? getCliente(dto.clienteId()) : null);
        pedido.setHoraInicio(LocalTime.now());
        pedido.setFechaCreacion(LocalDate.now());
        pedido.setEstado(EstadoPedido.ABIERTO);
        return mapper.toResponse(repository.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> findAll(Long mesaId, Long clienteId, EstadoPedido estado) {
        return repository.findWithFilters(mesaId, clienteId, estado)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoDetailResponseDTO findById(Long id) {
        return mapper.toDetailResponse(getById(id));
    }

    @Transactional
    public PedidoResponseDTO update(Long id, PedidoUpdateRequestDTO dto) {
        Pedido pedido = getById(id);
        validarAbierto(pedido);
        pedido.setMesa(getMesa(dto.mesaId()));
        pedido.setCliente(dto.clienteId() != null ? getCliente(dto.clienteId()) : null);
        return mapper.toResponse(repository.save(pedido));
    }

    @Transactional
    public PedidoResponseDTO cambiarEstado(Long id, PedidoEstadoRequestDTO dto) {
        Pedido pedido = getById(id);
        validarTransicion(pedido.getEstado(), dto.estado());
        pedido.setEstado(dto.estado());
        if (dto.estado() != EstadoPedido.ABIERTO) {
            pedido.setHoraFin(LocalTime.now());
        }
        return mapper.toResponse(repository.save(pedido));
    }

    private void validarAbierto(Pedido pedido) {
        if (pedido.getEstado() != EstadoPedido.ABIERTO) {
            throw new ConflictException("Solo se pueden modificar pedidos en estado ABIERTO");
        }
    }

    private void validarTransicion(EstadoPedido actual, EstadoPedido nuevo) {
        boolean valida = switch (actual) {
            case ABIERTO -> nuevo == EstadoPedido.CERRADO || nuevo == EstadoPedido.CANCELADO;
            case CERRADO, CANCELADO -> false;
        };
        if (!valida) {
            throw new ConflictException("Transicion de estado invalida de " + actual + " a " + nuevo);
        }
    }

    private Mesa getMesa(Long id) {
        return mesaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mesa con id " + id + " no encontrada"));
    }

    private Cliente getCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente con id " + id + " no encontrado"));
    }

    private Pedido getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido con id " + id + " no encontrado"));
    }
}
