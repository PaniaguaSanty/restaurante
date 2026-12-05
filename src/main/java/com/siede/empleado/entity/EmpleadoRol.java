package com.siede.empleado.entity;

import com.siede.rol.entity.Rol;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "empleado_rol")
@Getter
@Setter
public class EmpleadoRol {

    @EmbeddedId
    private EmpleadoRolId id = new EmpleadoRolId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("empleadoId")
    @JoinColumn(name = "empleado_id", nullable = false)
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("rolId")
    @JoinColumn(name = "rol_id", nullable = false)
    private Rol rol;

    public void setEmpleado(Empleado empleado) {
        this.empleado = empleado;
        if (empleado != null) {
            this.id.setEmpleadoId(empleado.getId());
        }
    }

    public void setRol(Rol rol) {
        this.rol = rol;
        if (rol != null) {
            this.id.setRolId(rol.getId());
        }
    }
}
