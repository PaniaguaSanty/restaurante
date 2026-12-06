package com.siede.pedido.controller;

import java.util.List;

import com.siede.comanda.dto.ComandaCreateRequestDTO;
import com.siede.comanda.dto.ComandaResponseDTO;
import com.siede.comanda.service.ComandaService;
import com.siede.pedido.dto.PedidoCreateRequestDTO;
import com.siede.pedido.dto.PedidoDetailResponseDTO;
import com.siede.pedido.dto.PedidoEstadoRequestDTO;
import com.siede.pedido.dto.PedidoResponseDTO;
import com.siede.pedido.dto.PedidoUpdateRequestDTO;
import com.siede.pedido.enums.EstadoPedido;
import com.siede.pedido.service.PedidoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;
    private final ComandaService comandaService;

    @GetMapping
    public ResponseEntity<List<PedidoResponseDTO>> findAll(
            @RequestParam(required = false) Long mesaId,
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) EstadoPedido estado) {
        return ResponseEntity.ok(pedidoService.findAll(mesaId, clienteId, estado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoDetailResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(pedidoService.findById(id));
    }

    @PostMapping
    public ResponseEntity<PedidoResponseDTO> create(@Valid @RequestBody PedidoCreateRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody PedidoUpdateRequestDTO dto) {
        return ResponseEntity.ok(pedidoService.update(id, dto));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PedidoResponseDTO> cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody PedidoEstadoRequestDTO dto) {
        return ResponseEntity.ok(pedidoService.cambiarEstado(id, dto));
    }

    @PostMapping("/{pedidoId}/comandas")
    public ResponseEntity<ComandaResponseDTO> createComanda(@PathVariable Long pedidoId,
            @Valid @RequestBody ComandaCreateRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(comandaService.create(pedidoId, dto));
    }

    @GetMapping("/{pedidoId}/comandas")
    public ResponseEntity<List<ComandaResponseDTO>> findComandas(@PathVariable Long pedidoId) {
        return ResponseEntity.ok(comandaService.findByPedido(pedidoId));
    }
}
