package com.siede.mesa.service;

import java.util.List;

import com.siede.mesa.dto.MesaRequestDTO;
import com.siede.mesa.dto.MesaResponseDTO;
import com.siede.mesa.entity.Mesa;
import com.siede.mesa.enums.EstadoMesa;
import com.siede.mesa.mapper.MesaMapper;
import com.siede.mesa.repository.MesaRepository;
import com.siede.pedido.repository.PedidoRepository;
import com.siede.reserva.repository.ReservaRepository;
import com.siede.shared.exception.ConflictException;
import com.siede.shared.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MesaService {

    private final MesaRepository repository;
    private final ReservaRepository reservaRepository;
    private final PedidoRepository pedidoRepository;
    private final MesaMapper mapper;

    @Transactional
    public MesaResponseDTO create(MesaRequestDTO dto) {
        return mapper.toResponse(repository.save(mapper.toEntity(dto)));
    }

    @Transactional(readOnly = true)
    public List<MesaResponseDTO> findAll(EstadoMesa estado) {
        List<Mesa> mesas = estado != null ? repository.findByEstado(estado) : repository.findAll();
        return mesas.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MesaResponseDTO findById(Long id) {
        return mapper.toResponse(getById(id));
    }

    @Transactional
    public MesaResponseDTO update(Long id, MesaRequestDTO dto) {
        Mesa mesa = getById(id);
        mapper.updateEntity(dto, mesa);
        return mapper.toResponse(repository.save(mesa));
    }

    @Transactional
    public void delete(Long id) {
        Mesa mesa = getById(id);
        if (reservaRepository.existsByMesa_Id(id)) {
            throw new ConflictException("No se puede eliminar la mesa porque tiene reservas asociadas");
        }
        if (pedidoRepository.existsByMesa_Id(id)) {
            throw new ConflictException("No se puede eliminar la mesa porque tiene pedidos asociados");
        }
        repository.delete(mesa);
    }

    private Mesa getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mesa con id " + id + " no encontrada"));
    }
}
