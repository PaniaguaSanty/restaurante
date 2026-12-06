package com.siede.empleado.controller;

import java.util.List;

import com.siede.empleado.dto.EmpleadoRequestDTO;
import com.siede.empleado.dto.EmpleadoResponseDTO;
import com.siede.empleado.service.EmpleadoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/empleados")
@RequiredArgsConstructor
public class EmpleadoController {

    private final EmpleadoService service;

    @GetMapping
    public ResponseEntity<List<EmpleadoResponseDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmpleadoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<EmpleadoResponseDTO> create(@Valid @RequestBody EmpleadoRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmpleadoResponseDTO> update(@PathVariable Long id,
            @Valid @RequestBody EmpleadoRequestDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{empleadoId}/roles/{rolId}")
    public ResponseEntity<EmpleadoResponseDTO> asignarRol(@PathVariable Long empleadoId,
            @PathVariable Long rolId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.asignarRol(empleadoId, rolId));
    }

    @DeleteMapping("/{empleadoId}/roles/{rolId}")
    public ResponseEntity<Void> quitarRol(@PathVariable Long empleadoId, @PathVariable Long rolId) {
        service.quitarRol(empleadoId, rolId);
        return ResponseEntity.noContent().build();
    }
}
