package com.siede.comanda.controller;

import java.util.List;

import com.siede.comanda.dto.ComandaItemRequestDTO;
import com.siede.comanda.dto.ComandaItemUpdateRequestDTO;
import com.siede.comanda.dto.ComandaResponseDTO;
import com.siede.comanda.dto.ComandaUpdateRequestDTO;
import com.siede.comanda.service.ComandaService;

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
@RequestMapping("/api/comandas")
@RequiredArgsConstructor
public class ComandaController {

    private final ComandaService service;

    @GetMapping
    public ResponseEntity<List<ComandaResponseDTO>> findAll(
            @RequestParam(required = false) Long empleadoId,
            @RequestParam(required = false) Long pedidoId) {
        return ResponseEntity.ok(service.findAll(empleadoId, pedidoId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComandaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComandaResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody ComandaUpdateRequestDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{comandaId}/items")
    public ResponseEntity<ComandaResponseDTO> addItem(@PathVariable Long comandaId,
            @Valid @RequestBody ComandaItemRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addItem(comandaId, dto));
    }

    @PutMapping("/{comandaId}/items/{productoId}")
    public ResponseEntity<ComandaResponseDTO> updateItem(@PathVariable Long comandaId,
            @PathVariable Long productoId,
            @Valid @RequestBody ComandaItemUpdateRequestDTO dto) {
        return ResponseEntity.ok(service.updateItem(comandaId, productoId, dto));
    }

    @DeleteMapping("/{comandaId}/items/{productoId}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long comandaId, @PathVariable Long productoId) {
        service.deleteItem(comandaId, productoId);
        return ResponseEntity.noContent().build();
    }
}
