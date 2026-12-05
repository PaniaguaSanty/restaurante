package com.siede.empleado.repository;

import java.util.List;
import java.util.Optional;

import com.siede.empleado.entity.Empleado;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpleadoRepository extends JpaRepository<Empleado, Long> {

    boolean existsByDni(String dni);

    @Override
    @EntityGraph(attributePaths = { "empleadoRoles", "empleadoRoles.rol" })
    List<Empleado> findAll();

    @Override
    @EntityGraph(attributePaths = { "empleadoRoles", "empleadoRoles.rol" })
    Optional<Empleado> findById(Long id);
}
