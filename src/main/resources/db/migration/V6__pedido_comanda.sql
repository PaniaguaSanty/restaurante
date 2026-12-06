CREATE TABLE pedido (
    pedido_id   BIGSERIAL PRIMARY KEY,
    mesa_id     BIGINT NOT NULL,
    cliente_id  BIGINT,
    hora_inicio TIME NOT NULL,
    hora_fin    TIME,
    fecha_creac DATE NOT NULL,
    estado      VARCHAR(20) NOT NULL,
    CONSTRAINT fk_pedido_mesa FOREIGN KEY (mesa_id) REFERENCES mesa (mesa_id) ON DELETE RESTRICT,
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (cliente_id) ON DELETE RESTRICT,
    CONSTRAINT chk_pedido_estado CHECK (estado IN ('ABIERTO', 'CERRADO', 'CANCELADO'))
);

CREATE TABLE comanda (
    comanda_id  BIGSERIAL PRIMARY KEY,
    pedido_id   BIGINT NOT NULL,
    empleado_id BIGINT NOT NULL,
    nota        VARCHAR(255),
    prioridad   INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_comanda_pedido FOREIGN KEY (pedido_id) REFERENCES pedido (pedido_id) ON DELETE RESTRICT,
    CONSTRAINT fk_comanda_empleado FOREIGN KEY (empleado_id) REFERENCES empleado (empleado_id) ON DELETE RESTRICT,
    CONSTRAINT chk_comanda_prioridad CHECK (prioridad >= 0)
);

CREATE TABLE comanda_producto (
    comanda_id      BIGINT NOT NULL,
    producto_id     BIGINT NOT NULL,
    cantidad        INT NOT NULL,
    precio_unitario NUMERIC(10,2) NOT NULL,
    CONSTRAINT pk_comanda_producto PRIMARY KEY (comanda_id, producto_id),
    CONSTRAINT fk_comanda_producto_comanda FOREIGN KEY (comanda_id) REFERENCES comanda (comanda_id) ON DELETE RESTRICT,
    CONSTRAINT fk_comanda_producto_producto FOREIGN KEY (producto_id) REFERENCES producto (producto_id) ON DELETE RESTRICT,
    CONSTRAINT chk_comanda_producto_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_comanda_producto_precio CHECK (precio_unitario >= 0)
);

CREATE INDEX idx_pedido_mesa ON pedido (mesa_id);
CREATE INDEX idx_pedido_cliente ON pedido (cliente_id);
CREATE INDEX idx_pedido_estado ON pedido (estado);
CREATE INDEX idx_comanda_pedido ON comanda (pedido_id);
CREATE INDEX idx_comanda_empleado ON comanda (empleado_id);
CREATE INDEX idx_comanda_producto_producto ON comanda_producto (producto_id);
