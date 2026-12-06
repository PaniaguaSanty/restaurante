package com.siede.comanda.entity;

import java.util.ArrayList;
import java.util.List;

import com.siede.empleado.entity.Empleado;
import com.siede.pedido.entity.Pedido;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "comanda")
@Getter
@Setter
public class Comanda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "comanda_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empleado_id", nullable = false)
    private Empleado mozo;

    @Column(name = "nota", length = 255)
    private String nota;

    @Column(name = "prioridad", nullable = false)
    private Integer prioridad = 0;

    @BatchSize(size = 20)
    @OneToMany(mappedBy = "comanda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComandaProducto> items = new ArrayList<>();

    public void addItem(ComandaProducto item) {
        items.add(item);
        item.setComanda(this);
    }

    public void removeItem(ComandaProducto item) {
        items.remove(item);
    }
}
