package com.siede.mesa.controller;

import java.util.List;

import com.siede.mesa.dto.MesaRequestDTO;
import com.siede.mesa.dto.MesaResponseDTO;
import com.siede.mesa.enums.EstadoMesa;
import com.siede.mesa.service.MesaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/mesas")
@RequiredArgsConstructor
public class MesaController {

    private final MesaService service;

    @GetMapping
    public ResponseEntity<List<MesaResponseDTO>> findAll(
            @RequestParam(required = false) EstadoMesa estado) {
        return ResponseEntity.ok(service.findAll(estado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MesaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<MesaResponseDTO> create(@Valid @RequestBody MesaRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MesaResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody MesaRequestDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
