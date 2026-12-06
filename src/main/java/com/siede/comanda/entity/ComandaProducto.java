package com.siede.comanda.entity;

import java.math.BigDecimal;

import com.siede.producto.entity.Producto;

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
@Table(name = "comanda_producto")
@Getter
@Setter
public class ComandaProducto {

    @EmbeddedId
    private ComandaProductoId id = new ComandaProductoId();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("comandaId")
    @JoinColumn(name = "comanda_id", nullable = false)
    private Comanda comanda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("productoId")
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    public void setComanda(Comanda comanda) {
        this.comanda = comanda;
        if (comanda != null) {
            this.id.setComandaId(comanda.getId());
        }
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
        if (producto != null) {
            this.id.setProductoId(producto.getId());
        }
    }
}
