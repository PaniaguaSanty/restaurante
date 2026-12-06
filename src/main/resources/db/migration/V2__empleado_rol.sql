CREATE TABLE rol (
    rol_id      BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(50) NOT NULL,
    descripcion VARCHAR(100),
    CONSTRAINT uk_rol_nombre UNIQUE (nombre)
);

CREATE TABLE empleado (
    empleado_id     BIGSERIAL PRIMARY KEY,
    dni             VARCHAR(20) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    fecha_ingreso   DATE NOT NULL,
    estado          VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    telefono        VARCHAR(50),
    CONSTRAINT uk_empleado_dni UNIQUE (dni),
    CONSTRAINT chk_empleado_estado CHECK (estado IN ('ACTIVO', 'INACTIVO'))
);

CREATE TABLE empleado_rol (
    empleado_id BIGINT NOT NULL,
    rol_id      BIGINT NOT NULL,
    CONSTRAINT pk_empleado_rol PRIMARY KEY (empleado_id, rol_id),
    CONSTRAINT fk_empleado_rol_empleado FOREIGN KEY (empleado_id) REFERENCES empleado (empleado_id),
    CONSTRAINT fk_empleado_rol_rol FOREIGN KEY (rol_id) REFERENCES rol (rol_id)
);

CREATE INDEX idx_empleado_rol_rol ON empleado_rol (rol_id);
