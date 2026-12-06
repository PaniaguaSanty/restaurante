package com.siede.cliente.service;

import java.util.List;

import com.siede.cliente.dto.ClienteRequestDTO;
import com.siede.cliente.dto.ClienteResponseDTO;
import com.siede.cliente.entity.Cliente;
import com.siede.cliente.mapper.ClienteMapper;
import com.siede.cliente.repository.ClienteRepository;
import com.siede.pedido.repository.PedidoRepository;
import com.siede.reserva.repository.ReservaRepository;
import com.siede.shared.exception.ConflictException;
import com.siede.shared.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repository;
    private final ReservaRepository reservaRepository;
    private final PedidoRepository pedidoRepository;
    private final ClienteMapper mapper;

    @Transactional
    public ClienteResponseDTO create(ClienteRequestDTO dto) {
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> findAll() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO findById(Long id) {
        return mapper.toResponse(getById(id));
    }

    @Transactional
    public ClienteResponseDTO update(Long id, ClienteRequestDTO dto) {
        Cliente cliente = getById(id);
        mapper.updateEntity(dto, cliente);
        return mapper.toResponse(repository.save(cliente));
    }

    @Transactional
    public void delete(Long id) {
        Cliente cliente = getById(id);
        if (reservaRepository.existsByCliente_Id(id)) {
            throw new ConflictException("No se puede eliminar el cliente porque tiene reservas asociadas");
        }
        if (pedidoRepository.existsByCliente_Id(id)) {
            throw new ConflictException("No se puede eliminar el cliente porque tiene pedidos asociados");
        }
        repository.delete(cliente);
    }

    private Cliente getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente con id " + id + " no encontrado"));
    }
}
