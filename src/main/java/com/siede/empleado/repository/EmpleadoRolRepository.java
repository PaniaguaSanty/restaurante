package com.siede.empleado.repository;

import com.siede.empleado.entity.EmpleadoRol;
import com.siede.empleado.entity.EmpleadoRolId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmpleadoRolRepository extends JpaRepository<EmpleadoRol, EmpleadoRolId> {

    @Query("select count(er) from EmpleadoRol er where er.rol.id = :rolId")
    long countByRolId(@Param("rolId") Long rolId);
}
