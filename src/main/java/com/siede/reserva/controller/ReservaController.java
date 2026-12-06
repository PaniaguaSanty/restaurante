package com.siede.reserva.controller;

import java.util.List;

import com.siede.reserva.dto.ReservaCreateRequestDTO;
import com.siede.reserva.dto.ReservaEstadoRequestDTO;
import com.siede.reserva.dto.ReservaResponseDTO;
import com.siede.reserva.dto.ReservaUpdateRequestDTO;
import com.siede.reserva.enums.EstadoReserva;
import com.siede.reserva.service.ReservaService;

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
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService service;

    @GetMapping
    public ResponseEntity<List<ReservaResponseDTO>> findAll(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long mesaId,
            @RequestParam(required = false) EstadoReserva estado) {
        return ResponseEntity.ok(service.findAll(clienteId, mesaId, estado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<ReservaResponseDTO> create(@Valid @RequestBody ReservaCreateRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservaResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody ReservaUpdateRequestDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ReservaResponseDTO> cambiarEstado(@PathVariable Long id,
            @Valid @RequestBody ReservaEstadoRequestDTO dto) {
        return ResponseEntity.ok(service.cambiarEstado(id, dto));
    }
}
