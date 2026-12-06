package com.siede.turno.repository;

import java.util.List;

import com.siede.turno.entity.Turno;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TurnoRepository extends JpaRepository<Turno, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

    List<Turno> findAllByOrderByOrdenAscIdAsc();
}
