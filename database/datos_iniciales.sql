-- =============================================================
-- DATOS DE PRUEBA MYSQL 8 - SISTEMA DE RESERVAS ICPNA
-- Ejecutar después de database/schema.sql dentro de icpna_reservas.
-- Todos los usuarios de prueba utilizan la contraseña: Icpna2026*
-- La contraseña se almacena cifrada con BCrypt y nunca como texto plano.
-- El script puede ejecutarse nuevamente sin duplicar registros.
-- =============================================================

SET @hoy = CURRENT_DATE();
SET @dia_mas_1 = DATE_ADD(@hoy, INTERVAL 1 DAY);
SET @dia_mas_2 = DATE_ADD(@hoy, INTERVAL 2 DAY);
SET @dia_mas_3 = DATE_ADD(@hoy, INTERVAL 3 DAY);
SET @dia_mas_4 = DATE_ADD(@hoy, INTERVAL 4 DAY);
SET @dia_mas_5 = DATE_ADD(@hoy, INTERVAL 5 DAY);
SET @dia_menos_1 = DATE_SUB(@hoy, INTERVAL 1 DAY);
SET @dia_menos_2 = DATE_SUB(@hoy, INTERVAL 2 DAY);

-- 1. Usuarios por actor del negocio
SET @contrasena_prueba = '$2b$10$if/xTFkhxpZs6jTRdIza.OyqZVwX4WePmEfue7zSNzVg/FV1H//ie';

INSERT IGNORE INTO usuario (username, contrasena, rol, estado, fecha_creacion)
VALUES
    ('admin.reservas',       @contrasena_prueba, 'ADMINISTRADOR',          'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 120 DAY),
    ('coord.lima',           @contrasena_prueba, 'COORDINADOR',             'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 110 DAY),
    ('coord.sanmiguel',      @contrasena_prueba, 'COORDINADOR',             'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 95 DAY),
    ('counter.centro',       @contrasena_prueba, 'PERSONAL_ADMINISTRATIVO', 'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 90 DAY),
    ('counter.miraflores',   @contrasena_prueba, 'PERSONAL_ADMINISTRATIVO', 'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 85 DAY),
    ('valeria.mendoza',      @contrasena_prueba, 'ESTUDIANTE',              'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 60 DAY),
    ('diego.ramos',          @contrasena_prueba, 'ESTUDIANTE',              'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 52 DAY),
    ('camila.torres',        @contrasena_prueba, 'ESTUDIANTE',              'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 40 DAY),
    ('jose.quintana',        @contrasena_prueba, 'ESTUDIANTE',              'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 33 DAY),
    ('luciana.paredes',      @contrasena_prueba, 'ESTUDIANTE',              'ACTIVO', CURRENT_TIMESTAMP - INTERVAL 25 DAY);

UPDATE usuario
SET contrasena = @contrasena_prueba
WHERE (contrasena IS NULL OR contrasena = '')
  AND username IN ('admin.reservas', 'coord.lima', 'coord.sanmiguel',
                   'counter.centro', 'counter.miraflores', 'valeria.mendoza',
                   'diego.ramos', 'camila.torres', 'jose.quintana', 'luciana.paredes');

-- 2. Estudiantes vinculados con sus usuarios
INSERT INTO estudiante (codigo_alumno, nombres, apellidos, correo, telefono, id_usuario)
SELECT d.codigo, d.nombres, d.apellidos, d.correo, d.telefono, u.id_usuario
FROM (
    SELECT 'U20260001' AS codigo, 'Valeria' AS nombres, 'Mendoza Rojas' AS apellidos,
           'valeria.mendoza@alumno.icpna.edu.pe' AS correo, '999111101' AS telefono,
           'valeria.mendoza' AS username
    UNION ALL
    SELECT 'U20260002', 'Diego', 'Ramos Salinas',
           'diego.ramos@alumno.icpna.edu.pe', '999111102', 'diego.ramos'
    UNION ALL
    SELECT 'U20260003', 'Camila', 'Torres Vega',
           'camila.torres@alumno.icpna.edu.pe', '999111103', 'camila.torres'
    UNION ALL
    SELECT 'U20260004', 'José', 'Quintana Flores',
           'jose.quintana@alumno.icpna.edu.pe', '999111104', 'jose.quintana'
    UNION ALL
    SELECT 'U20260005', 'Luciana', 'Paredes Soto',
           'luciana.paredes@alumno.icpna.edu.pe', '999111105', 'luciana.paredes'
) AS d
JOIN usuario u ON u.username = d.username
WHERE NOT EXISTS (
    SELECT 1 FROM estudiante e WHERE e.codigo_alumno = d.codigo
);

-- 3. Asesores académicos de Speaking y Writing
INSERT IGNORE INTO asesor_academico
    (nombres, apellidos, especialidad, correo, telefono, estado)
VALUES
    ('Michael', 'Torres Campos',  'Speaking',          'michael.torres@icpna.edu.pe',  '988100101', 'ACTIVO'),
    ('Andrea',  'Salazar Medina', 'Writing',           'andrea.salazar@icpna.edu.pe',  '988100102', 'ACTIVO'),
    ('Patricia','León Rodríguez', 'Speaking',          'patricia.leon@icpna.edu.pe',   '988100103', 'ACTIVO'),
    ('Robert',  'Castillo Núñez', 'Writing académico', 'robert.castillo@icpna.edu.pe', '988100104', 'ACTIVO');

-- 4. Horarios próximos publicados para pruebas de consulta y reserva
INSERT INTO horario (fecha, hora_inicio, hora_fin, sede, tipo_asesoria, modalidad,
                     cupos_totales, cupos_disponibles, estado, id_asesor, version)
SELECT @dia_mas_1, '09:00:00', '10:00:00', 'Lima Centro', 'SPEAKING', 'PRESENCIAL',
       8, 7, 'DISPONIBLE', a.id_asesor, 0
FROM asesor_academico a
WHERE a.correo = 'michael.torres@icpna.edu.pe'
  AND NOT EXISTS (
      SELECT 1 FROM horario h
      WHERE h.fecha = @dia_mas_1 AND h.hora_inicio = '09:00:00' AND h.id_asesor = a.id_asesor
  );

INSERT INTO horario (fecha, hora_inicio, hora_fin, sede, tipo_asesoria, modalidad,
                     cupos_totales, cupos_disponibles, estado, id_asesor, version)
SELECT @dia_mas_1, '11:00:00', '12:00:00', 'Miraflores', 'WRITING', 'VIRTUAL',
       6, 5, 'DISPONIBLE', a.id_asesor, 0
FROM asesor_academico a
WHERE a.correo = 'andrea.salazar@icpna.edu.pe'
  AND NOT EXISTS (
      SELECT 1 FROM horario h
      WHERE h.fecha = @dia_mas_1 AND h.hora_inicio = '11:00:00' AND h.id_asesor = a.id_asesor
  );

INSERT INTO horario (fecha, hora_inicio, hora_fin, sede, tipo_asesoria, modalidad,
                     cupos_totales, cupos_disponibles, estado, id_asesor, version)
SELECT @dia_mas_2, '15:00:00', '16:00:00', 'San Miguel', 'SPEAKING', 'PRESENCIAL',
       10, 9, 'DISPONIBLE', a.id_asesor, 0
FROM asesor_academico a
WHERE a.correo = 'patricia.leon@icpna.edu.pe'
  AND NOT EXISTS (
      SELECT 1 FROM horario h
      WHERE h.fecha = @dia_mas_2 AND h.hora_inicio = '15:00:00' AND h.id_asesor = a.id_asesor
  );

INSERT INTO horario (fecha, hora_inicio, hora_fin, sede, tipo_asesoria, modalidad,
                     cupos_totales, cupos_disponibles, estado, id_asesor, version)
SELECT @dia_mas_3, '18:00:00', '19:00:00', 'Campus Virtual', 'WRITING', 'VIRTUAL',
       12, 12, 'DISPONIBLE', a.id_asesor, 0
FROM asesor_academico a
WHERE a.correo = 'robert.castillo@icpna.edu.pe'
  AND NOT EXISTS (
      SELECT 1 FROM horario h
      WHERE h.fecha = @dia_mas_3 AND h.hora_inicio = '18:00:00' AND h.id_asesor = a.id_asesor
  );

INSERT INTO horario (fecha, hora_inicio, hora_fin, sede, tipo_asesoria, modalidad,
                     cupos_totales, cupos_disponibles, estado, id_asesor, version)
SELECT @dia_mas_4, '10:00:00', '10:45:00', 'Lima Centro', 'ADMINISTRATIVA', 'PRESENCIAL',
       5, 5, 'DISPONIBLE', a.id_asesor, 0
FROM asesor_academico a
WHERE a.correo = 'michael.torres@icpna.edu.pe'
  AND NOT EXISTS (
      SELECT 1 FROM horario h
      WHERE h.fecha = @dia_mas_4 AND h.hora_inicio = '10:00:00' AND h.id_asesor = a.id_asesor
  );

INSERT INTO horario (fecha, hora_inicio, hora_fin, sede, tipo_asesoria, modalidad,
                     cupos_totales, cupos_disponibles, estado, id_asesor, version)
SELECT @dia_mas_5, '17:00:00', '18:00:00', 'Miraflores', 'SPEAKING', 'VIRTUAL',
       8, 8, 'DISPONIBLE', a.id_asesor, 0
FROM asesor_academico a
WHERE a.correo = 'patricia.leon@icpna.edu.pe'
  AND NOT EXISTS (
      SELECT 1 FROM horario h
      WHERE h.fecha = @dia_mas_5 AND h.hora_inicio = '17:00:00' AND h.id_asesor = a.id_asesor
  );

-- Horarios históricos y del día para probar asistencia y reportes
INSERT INTO horario (fecha, hora_inicio, hora_fin, sede, tipo_asesoria, modalidad,
                     cupos_totales, cupos_disponibles, estado, id_asesor, version)
SELECT @dia_menos_2, '10:00:00', '11:00:00', 'Lima Centro', 'SPEAKING', 'PRESENCIAL',
       6, 5, 'DISPONIBLE', a.id_asesor, 0
FROM asesor_academico a
WHERE a.correo = 'michael.torres@icpna.edu.pe'
  AND NOT EXISTS (
      SELECT 1 FROM horario h
      WHERE h.fecha = @dia_menos_2 AND h.hora_inicio = '10:00:00' AND h.id_asesor = a.id_asesor
  );

INSERT INTO horario (fecha, hora_inicio, hora_fin, sede, tipo_asesoria, modalidad,
                     cupos_totales, cupos_disponibles, estado, id_asesor, version)
SELECT @dia_menos_1, '14:00:00', '15:00:00', 'Miraflores', 'WRITING', 'PRESENCIAL',
       6, 5, 'DISPONIBLE', a.id_asesor, 0
FROM asesor_academico a
WHERE a.correo = 'andrea.salazar@icpna.edu.pe'
  AND NOT EXISTS (
      SELECT 1 FROM horario h
      WHERE h.fecha = @dia_menos_1 AND h.hora_inicio = '14:00:00' AND h.id_asesor = a.id_asesor
  );

INSERT INTO horario (fecha, hora_inicio, hora_fin, sede, tipo_asesoria, modalidad,
                     cupos_totales, cupos_disponibles, estado, id_asesor, version)
SELECT @hoy, '16:00:00', '17:00:00', 'San Miguel', 'SPEAKING', 'PRESENCIAL',
       5, 4, 'DISPONIBLE', a.id_asesor, 0
FROM asesor_academico a
WHERE a.correo = 'patricia.leon@icpna.edu.pe'
  AND NOT EXISTS (
      SELECT 1 FROM horario h
      WHERE h.fecha = @hoy AND h.hora_inicio = '16:00:00' AND h.id_asesor = a.id_asesor
  );

-- 5. Reservas en diferentes estados
INSERT INTO reserva (fecha_reserva, estado, observacion, id_estudiante, id_horario, version)
SELECT CURRENT_TIMESTAMP - INTERVAL 2 DAY, 'CONFIRMADA',
       'Práctica de conversación para examen oral', e.id_estudiante, h.id_horario, 0
FROM estudiante e
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN horario h ON h.fecha = @dia_mas_1 AND h.hora_inicio = '09:00:00' AND h.sede = 'Lima Centro'
WHERE u.username = 'valeria.mendoza'
  AND NOT EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_estudiante = e.id_estudiante AND r.id_horario = h.id_horario
  );

INSERT INTO reserva (fecha_reserva, estado, observacion, id_estudiante, id_horario, version)
SELECT CURRENT_TIMESTAMP - INTERVAL 2 DAY, 'CONFIRMADA',
       'Revisión de essay nivel avanzado', e.id_estudiante, h.id_horario, 0
FROM estudiante e
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN horario h ON h.fecha = @dia_mas_1 AND h.hora_inicio = '11:00:00' AND h.sede = 'Miraflores'
WHERE u.username = 'diego.ramos'
  AND NOT EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_estudiante = e.id_estudiante AND r.id_horario = h.id_horario
  );

INSERT INTO reserva (fecha_reserva, estado, observacion, id_estudiante, id_horario, version)
SELECT CURRENT_TIMESTAMP - INTERVAL 1 DAY, 'CONFIRMADA',
       'Fluidez y pronunciación', e.id_estudiante, h.id_horario, 0
FROM estudiante e
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN horario h ON h.fecha = @dia_mas_2 AND h.hora_inicio = '15:00:00' AND h.sede = 'San Miguel'
WHERE u.username = 'camila.torres'
  AND NOT EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_estudiante = e.id_estudiante AND r.id_horario = h.id_horario
  );

INSERT INTO reserva (fecha_reserva, estado, observacion, id_estudiante, id_horario, version)
SELECT CURRENT_TIMESTAMP - INTERVAL 3 DAY, 'CANCELADA',
       'Cambio de disponibilidad del estudiante', e.id_estudiante, h.id_horario, 0
FROM estudiante e
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN horario h ON h.fecha = @dia_mas_3 AND h.hora_inicio = '18:00:00' AND h.sede = 'Campus Virtual'
WHERE u.username = 'jose.quintana'
  AND NOT EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_estudiante = e.id_estudiante AND r.id_horario = h.id_horario
  );

INSERT INTO reserva (fecha_reserva, estado, observacion, id_estudiante, id_horario, version)
SELECT CURRENT_TIMESTAMP - INTERVAL 4 DAY, 'ATENDIDA',
       'Práctica de speaking completada', e.id_estudiante, h.id_horario, 0
FROM estudiante e
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN horario h ON h.fecha = @dia_menos_2 AND h.hora_inicio = '10:00:00' AND h.sede = 'Lima Centro'
WHERE u.username = 'luciana.paredes'
  AND NOT EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_estudiante = e.id_estudiante AND r.id_horario = h.id_horario
  );

INSERT INTO reserva (fecha_reserva, estado, observacion, id_estudiante, id_horario, version)
SELECT CURRENT_TIMESTAMP - INTERVAL 3 DAY, 'ATENDIDA',
       'Revisión de writing completada', e.id_estudiante, h.id_horario, 0
FROM estudiante e
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN horario h ON h.fecha = @dia_menos_1 AND h.hora_inicio = '14:00:00' AND h.sede = 'Miraflores'
WHERE u.username = 'diego.ramos'
  AND NOT EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_estudiante = e.id_estudiante AND r.id_horario = h.id_horario
  );

INSERT INTO reserva (fecha_reserva, estado, observacion, id_estudiante, id_horario, version)
SELECT CURRENT_TIMESTAMP - INTERVAL 1 DAY, 'CONFIRMADA',
       'Simulación de entrevista en inglés', e.id_estudiante, h.id_horario, 0
FROM estudiante e
JOIN usuario u ON u.id_usuario = e.id_usuario
JOIN horario h ON h.fecha = @hoy AND h.hora_inicio = '16:00:00' AND h.sede = 'San Miguel'
WHERE u.username = 'jose.quintana'
  AND NOT EXISTS (
      SELECT 1 FROM reserva r
      WHERE r.id_estudiante = e.id_estudiante AND r.id_horario = h.id_horario
  );

-- 6. Controles de asistencia asociados a reservas atendidas
INSERT INTO asistencia (estado_asistencia, fecha_registro, id_reserva, id_personal)
SELECT 'ASISTIO', CURRENT_TIMESTAMP - INTERVAL 2 DAY, r.id_reserva, p.id_usuario
FROM reserva r
JOIN estudiante e ON e.id_estudiante = r.id_estudiante
JOIN usuario alumno ON alumno.id_usuario = e.id_usuario AND alumno.username = 'luciana.paredes'
JOIN usuario p ON p.username = 'counter.centro'
WHERE r.estado = 'ATENDIDA'
  AND NOT EXISTS (
      SELECT 1 FROM asistencia ast WHERE ast.id_reserva = r.id_reserva
  );

INSERT INTO asistencia (estado_asistencia, fecha_registro, id_reserva, id_personal)
SELECT 'TARDANZA', CURRENT_TIMESTAMP - INTERVAL 1 DAY, r.id_reserva, p.id_usuario
FROM reserva r
JOIN estudiante e ON e.id_estudiante = r.id_estudiante
JOIN usuario alumno ON alumno.id_usuario = e.id_usuario AND alumno.username = 'diego.ramos'
JOIN usuario p ON p.username = 'counter.miraflores'
JOIN horario h ON h.id_horario = r.id_horario AND h.fecha = @dia_menos_1
WHERE r.estado = 'ATENDIDA'
  AND NOT EXISTS (
      SELECT 1 FROM asistencia ast WHERE ast.id_reserva = r.id_reserva
  );

-- 7. Historial inicial de reportes administrativos
INSERT INTO reporte (tipo_reporte, fecha_generacion, descripcion, id_usuario)
SELECT 'USO', CURRENT_TIMESTAMP - INTERVAL 7 DAY,
       'Resumen semanal de uso del servicio', u.id_usuario
FROM usuario u
WHERE u.username = 'admin.reservas'
  AND NOT EXISTS (
      SELECT 1 FROM reporte r
      WHERE r.tipo_reporte = 'USO' AND r.descripcion = 'Resumen semanal de uso del servicio'
  );

INSERT INTO reporte (tipo_reporte, fecha_generacion, descripcion, id_usuario)
SELECT 'DEMANDA', CURRENT_TIMESTAMP - INTERVAL 5 DAY,
       'Demanda de asesorías por especialidad', u.id_usuario
FROM usuario u
WHERE u.username = 'admin.reservas'
  AND NOT EXISTS (
      SELECT 1 FROM reporte r
      WHERE r.tipo_reporte = 'DEMANDA' AND r.descripcion = 'Demanda de asesorías por especialidad'
  );

INSERT INTO reporte (tipo_reporte, fecha_generacion, descripcion, id_usuario)
SELECT 'ASISTENCIA', CURRENT_TIMESTAMP - INTERVAL 2 DAY,
       'Seguimiento de asistencia de estudiantes', u.id_usuario
FROM usuario u
WHERE u.username = 'admin.reservas'
  AND NOT EXISTS (
      SELECT 1 FROM reporte r
      WHERE r.tipo_reporte = 'ASISTENCIA'
        AND r.descripcion = 'Seguimiento de asistencia de estudiantes'
  );
