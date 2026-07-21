-- =============================================================
-- ESQUEMA MYSQL 8 - SISTEMA DE RESERVAS ICPNA
-- Ejecutar dentro de la base de datos icpna_reservas.
-- =============================================================

CREATE TABLE IF NOT EXISTS usuario (
    id_usuario BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    rol VARCHAR(40) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
    CONSTRAINT uk_usuario_username UNIQUE (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS estudiante (
    id_estudiante BIGINT NOT NULL AUTO_INCREMENT,
    codigo_alumno VARCHAR(20) NOT NULL,
    nombres VARCHAR(80) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    telefono VARCHAR(15),
    id_usuario BIGINT NOT NULL,
    CONSTRAINT pk_estudiante PRIMARY KEY (id_estudiante),
    CONSTRAINT uk_estudiante_codigo UNIQUE (codigo_alumno),
    CONSTRAINT uk_estudiante_correo UNIQUE (correo),
    CONSTRAINT uk_estudiante_usuario UNIQUE (id_usuario),
    CONSTRAINT fk_estudiante_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS asesor_academico (
    id_asesor BIGINT NOT NULL AUTO_INCREMENT,
    nombres VARCHAR(80) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    especialidad VARCHAR(50) NOT NULL,
    correo VARCHAR(100) NOT NULL,
    telefono VARCHAR(15),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_asesor_academico PRIMARY KEY (id_asesor),
    CONSTRAINT uk_asesor_correo UNIQUE (correo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS horario (
    id_horario BIGINT NOT NULL AUTO_INCREMENT,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    sede VARCHAR(50) NOT NULL,
    tipo_asesoria VARCHAR(30) NOT NULL,
    modalidad VARCHAR(20) NOT NULL,
    cupos_totales INT NOT NULL,
    cupos_disponibles INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    id_asesor BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_horario PRIMARY KEY (id_horario),
    INDEX idx_horario_busqueda (fecha, sede, tipo_asesoria, estado),
    CONSTRAINT fk_horario_asesor FOREIGN KEY (id_asesor)
        REFERENCES asesor_academico (id_asesor),
    CONSTRAINT ck_horario_horas CHECK (hora_fin > hora_inicio),
    CONSTRAINT ck_horario_cupos_totales CHECK (cupos_totales > 0),
    CONSTRAINT ck_horario_cupos_disponibles CHECK (
        cupos_disponibles >= 0 AND cupos_disponibles <= cupos_totales
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS reserva (
    id_reserva BIGINT NOT NULL AUTO_INCREMENT,
    fecha_reserva DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL,
    observacion TEXT,
    id_estudiante BIGINT NOT NULL,
    id_horario BIGINT NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT pk_reserva PRIMARY KEY (id_reserva),
    INDEX idx_reserva_estudiante_estado (id_estudiante, estado),
    INDEX idx_reserva_horario (id_horario),
    CONSTRAINT fk_reserva_estudiante FOREIGN KEY (id_estudiante)
        REFERENCES estudiante (id_estudiante),
    CONSTRAINT fk_reserva_horario FOREIGN KEY (id_horario)
        REFERENCES horario (id_horario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS asistencia (
    id_asistencia BIGINT NOT NULL AUTO_INCREMENT,
    estado_asistencia VARCHAR(20) NOT NULL,
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_reserva BIGINT NOT NULL,
    id_personal BIGINT NOT NULL,
    CONSTRAINT pk_asistencia PRIMARY KEY (id_asistencia),
    CONSTRAINT uk_asistencia_reserva UNIQUE (id_reserva),
    CONSTRAINT fk_asistencia_reserva FOREIGN KEY (id_reserva)
        REFERENCES reserva (id_reserva),
    CONSTRAINT fk_asistencia_personal FOREIGN KEY (id_personal)
        REFERENCES usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS reporte (
    id_reporte BIGINT NOT NULL AUTO_INCREMENT,
    tipo_reporte VARCHAR(50) NOT NULL,
    fecha_generacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    descripcion TEXT NOT NULL,
    id_usuario BIGINT NOT NULL,
    CONSTRAINT pk_reporte PRIMARY KEY (id_reporte),
    CONSTRAINT fk_reporte_usuario FOREIGN KEY (id_usuario)
        REFERENCES usuario (id_usuario)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
