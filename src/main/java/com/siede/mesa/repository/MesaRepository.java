package com.siede.mesa.repository;

import java.util.List;

import com.siede.mesa.entity.Mesa;
import com.siede.mesa.enums.EstadoMesa;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MesaRepository extends JpaRepository<Mesa, Long> {

    List<Mesa> findByEstado(EstadoMesa estado);
}
