package com.siede.comanda.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class ComandaProductoId implements Serializable {

    @Column(name = "comanda_id")
    private Long comandaId;

    @Column(name = "producto_id")
    private Long productoId;

    public ComandaProductoId() {
    }

    public ComandaProductoId(Long comandaId, Long productoId) {
        this.comandaId = comandaId;
        this.productoId = productoId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ComandaProductoId that)) {
            return false;
        }
        return Objects.equals(comandaId, that.comandaId)
                && Objects.equals(productoId, that.productoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(comandaId, productoId);
    }
}
