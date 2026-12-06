CREATE TABLE turno (
    turno_id BIGSERIAL PRIMARY KEY,
    nombre   VARCHAR(20) NOT NULL,
    orden    INT NOT NULL,
    CONSTRAINT uk_turno_nombre UNIQUE (nombre),
    CONSTRAINT chk_turno_orden CHECK (orden >= 0)
);

CREATE TABLE cliente (
    cliente_id BIGSERIAL PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    telefono   VARCHAR(100),
    email      VARCHAR(100)
);

CREATE TABLE mesa (
    mesa_id   BIGSERIAL PRIMARY KEY,
    capacidad INT NOT NULL,
    estado    VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE',
    numero    INT NOT NULL,
    ubicacion VARCHAR(20),
    CONSTRAINT chk_mesa_capacidad CHECK (capacidad > 0),
    CONSTRAINT chk_mesa_numero CHECK (numero > 0),
    CONSTRAINT chk_mesa_estado CHECK (estado IN ('DISPONIBLE', 'OCUPADA', 'RESERVADA'))
);

CREATE TABLE reserva (
    reserva_id        BIGSERIAL PRIMARY KEY,
    estado            VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    cantidad_personas INT NOT NULL,
    cliente_id        BIGINT NOT NULL,
    mesa_id           BIGINT NOT NULL,
    turno_id          BIGINT NOT NULL,
    fecha_creacion    DATE NOT NULL,
    fecha_reserva     DATE NOT NULL,
    observacion       VARCHAR(100),
    CONSTRAINT fk_reserva_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (cliente_id) ON DELETE RESTRICT,
    CONSTRAINT fk_reserva_mesa FOREIGN KEY (mesa_id) REFERENCES mesa (mesa_id) ON DELETE RESTRICT,
    CONSTRAINT fk_reserva_turno FOREIGN KEY (turno_id) REFERENCES turno (turno_id) ON DELETE RESTRICT,
    CONSTRAINT chk_reserva_estado CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'CANCELADA', 'COMPLETADA')),
    CONSTRAINT chk_reserva_cantidad CHECK (cantidad_personas > 0)
);

CREATE INDEX idx_reserva_cliente ON reserva (cliente_id);
CREATE INDEX idx_reserva_mesa ON reserva (mesa_id);
CREATE INDEX idx_reserva_estado ON reserva (estado);

CREATE UNIQUE INDEX uk_reserva_mesa_fecha_turno
    ON reserva (mesa_id, fecha_reserva, turno_id)
    WHERE estado <> 'CANCELADA';
