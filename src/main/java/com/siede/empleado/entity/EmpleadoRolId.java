package com.siede.empleado.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class EmpleadoRolId implements Serializable {

    @Column(name = "empleado_id")
    private Long empleadoId;

    @Column(name = "rol_id")
    private Long rolId;
}
