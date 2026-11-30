-- =====================================================================
-- ACADEMIA PREUNIVERSITARIA SAN FERNANDO
-- Script 02: datos de ejemplo (ejecutar DESPUES de 01_crear_base_datos.sql)
-- 4 docentes, 10 estudiantes con 7 apoderados, 5 ciclos, 2 campanas,
-- 20 matriculas con sus cuotas y 66 registros de asistencia. Se puede volver a ejecutar: primero
-- borra los datos y luego los inserta otra vez.
-- =====================================================================

USE academia_san_fernando;
SET NAMES utf8mb4;

DELETE FROM asistencia;
DELETE FROM cuota;
DELETE FROM matricula;
DELETE FROM campana;
DELETE FROM ciclo_intensivo;
DELETE FROM ciclo_regular;
DELETE FROM ciclo;
DELETE FROM docente;
DELETE FROM estudiante;
DELETE FROM apoderado;
DELETE FROM persona;

-- persona (21 filas)
INSERT INTO persona (id, tipo_doc, nro_doc, nombres, ape_paterno, ape_materno, telefono, tipo_persona) VALUES
  (1, 'DNI', '41256378', 'Rosa Elena', 'Vásquez', 'Mendoza', '976543210', 'DOCENTE'),
  (2, 'DNI', '40123987', 'Luis Alberto', 'Cerna', 'Ruiz', '965874123', 'DOCENTE'),
  (3, 'DNI', '43789012', 'Carmen Julia', 'Quispe', 'Alva', '954123678', 'DOCENTE'),
  (4, 'CE', '002345678', 'Jorge Iván', 'Salazar', 'Vigo', '943218765', 'DOCENTE'),
  (5, 'DNI', '41876543', 'Marta', 'Torres', 'Gil', '976112233', 'APODERADO'),
  (6, 'DNI', '72345678', 'Diego Armando', 'Huamán', 'Torres', '987654321', 'ESTUDIANTE'),
  (7, 'DNI', '42345671', 'Jorge', 'Chávez', 'Díaz', '965223344', 'APODERADO'),
  (8, 'DNI', '74561234', 'Lucía Fernanda', 'Chávez', 'Rojas', '912345678', 'ESTUDIANTE'),
  (9, 'DNI', '73219876', 'Kevin Joel', 'Muñoz', 'Sánchez', '923000111', 'ESTUDIANTE'),
  (10, 'DNI', '43567812', 'Rosa', 'Llanos', 'Vera', '954334455', 'APODERADO'),
  (11, 'DNI', '75896321', 'María José', 'Cabrera', 'Llanos', '934567812', 'ESTUDIANTE'),
  (12, 'CE', '001234567', 'Anthony Paul', 'Briones', 'Castro', '945678123', 'ESTUDIANTE'),
  (13, 'DNI', '40987123', 'Ana', 'Pérez', 'Silva', '943445566', 'APODERADO'),
  (14, 'DNI', '76012345', 'Valeria Sofía', 'Terrones', 'Pérez', '956781234', 'ESTUDIANTE'),
  (15, 'DNI', '41234567', 'Elvis', 'Mendoza', 'Ruiz', '932556677', 'APODERADO'),
  (16, 'DNI', '71456789', 'Jhon Elvis', 'Mendoza', 'Alcántara', '967812345', 'ESTUDIANTE'),
  (17, 'DNI', '44123789', 'Patricia', 'Infante', 'Gálvez', '921667788', 'APODERADO'),
  (18, 'DNI', '77123456', 'Camila Andrea', 'Rojas', 'Infante', '978123456', 'ESTUDIANTE'),
  (19, 'DNI', '70987654', 'Brayan Alexis', 'Gálvez', 'Chilón', '989123456', 'ESTUDIANTE'),
  (20, 'DNI', '45678123', 'Milagros', 'Saldaña', 'Ruiz', '910778899', 'APODERADO'),
  (21, 'DNI', '76543210', 'Fiorella Milagros', 'Cueva', 'Saldaña', '991234567', 'ESTUDIANTE');

-- apoderado (7 filas)
INSERT INTO apoderado (persona_id, parentesco, correo) VALUES
  (5, 'MADRE', 'marta.torresgil@gmail.com'),
  (7, 'PADRE', ''),
  (10, 'MADRE', 'rosa.llanos@hotmail.com'),
  (13, 'MADRE', ''),
  (15, 'PADRE', 'elvis.mendoza@gmail.com'),
  (17, 'MADRE', ''),
  (20, 'TIO(A)', '');

-- estudiante (10 filas)
INSERT INTO estudiante (persona_id, codigo, fec_nacimiento, colegio, carrera_objetivo, apoderado_id, fec_ultima_visita) VALUES
  (6, 'EST-001', '2008-03-15', 'I.E. San Ramón', 'Ingeniería de Sistemas', 5, '2026-11-02'),
  (8, 'EST-002', '2009-07-22', 'Colegio Santa Teresita', 'Medicina Humana', 7, '2026-10-03'),
  (9, 'EST-003', '2007-11-02', 'I.E. Juan XXIII', 'Ingeniería Civil', NULL, '2026-10-01'),
  (11, 'EST-004', '2010-01-30', 'Colegio Marista', 'Derecho', 10, '2026-11-20'),
  (12, 'EST-005', '2006-05-18', 'Colegio Cristo Rey', 'Arquitectura', NULL, '2026-10-01'),
  (14, 'EST-006', '2009-09-09', 'I.E. Santa Teresita', 'Enfermería', 13, '2026-10-04'),
  (16, 'EST-007', '2008-12-01', 'I.E. San Marcos', 'Ingeniería de Minas', 15, '2026-11-03'),
  (18, 'EST-008', '2009-04-14', 'Colegio Nuestra Señora de la Merced', 'Psicología', 17, '2026-10-05'),
  (19, 'EST-009', '2007-02-27', 'I.E. Rafael Olascoaga', 'Ingeniería Ambiental', NULL, '2026-10-02'),
  (21, 'EST-010', '2008-08-19', 'Colegio Bruning', 'Contabilidad', 20, '2026-10-02');

-- docente (4 filas)
INSERT INTO docente (persona_id, codigo, especialidad, tarifa_hora, bonificacion, horas_dictadas) VALUES
  (1, 'DOC-001', 'MATEMATICA', 45.00, 3.00, 64),
  (2, 'DOC-002', 'FISICA', 42.00, 2.50, 48),
  (3, 'DOC-003', 'COMUNICACION', 35.00, 2.00, 36),
  (4, 'DOC-004', 'QUIMICA', 38.00, 2.00, 40);

-- ciclo (5 filas)
INSERT INTO ciclo (id, codigo, tipo_ciclo, nombre, fec_inicio, fec_fin, costo_base, modalidad, vacantes) VALUES
  (1, 'CIC-001', 'REGULAR', 'Ciclo Anual Ingenierías', '2026-04-06', '2026-12-18', 1450.00, 'PRESENCIAL', 40),
  (2, 'CIC-002', 'REGULAR', 'Ciclo Repaso Ciencias de la Salud', '2026-09-07', '2027-01-29', 980.00, 'VIRTUAL', 120),
  (3, 'INT-001', 'INTENSIVO', 'Intensivo Matemática UNC', '2026-11-02', '2026-11-27', 450.00, 'PRESENCIAL', 25),
  (4, 'INT-002', 'INTENSIVO', 'Intensivo Letras Verano 2027', '2027-01-04', '2027-02-26', 620.00, 'VIRTUAL', 60),
  (5, 'INT-003', 'INTENSIVO', 'Intensivo Ingeniería Élite', '2026-10-05', '2026-12-11', 1100.00, 'PRESENCIAL', 10);

-- ciclo_regular (2 filas)
INSERT INTO ciclo_regular (ciclo_id, turno, meses_duracion, nro_simulacros) VALUES
  (1, 'MANANA', 8, 16),
  (2, 'TARDE', 5, 10);

-- ciclo_intensivo (3 filas)
INSERT INTO ciclo_intensivo (ciclo_id, area, semanas_duracion, horas_diarias) VALUES
  (3, 'CIENCIAS', 4, 5),
  (4, 'LETRAS', 8, 4),
  (5, 'INGENIERIA', 10, 6);

-- campana (2 filas)
INSERT INTO campana (id, nombre, descuento, fec_registro) VALUES
  (1, 'SIN CAMPANA', 0.00, '2026-04-01'),
  (2, 'CAMPAÑA ESCOLAR', 10.00, '2026-09-01');

-- matricula (20 filas)
INSERT INTO matricula (id, codigo, fecha, estudiante_id, docente_id, ciclo_id, forma_pago, nro_cuotas, nombre_campana, desc_campana, monto_campana, monto_descuento, subtotal, recargo, precio_final, cuota_mensual) VALUES
  (1, 'MAT-001', '2026-04-06', 6, 1, 1, 'FRACCIONADO', 4, 'SIN CAMPANA', 0.00, 0.00, 0.00, 1450.00, 145.00, 1595.00, 398.75),
  (2, 'MAT-002', '2026-04-08', 9, 2, 1, 'CONTADO', 0, 'SIN CAMPANA', 0.00, 0.00, 0.00, 1450.00, 0.00, 1450.00, 0.00),
  (3, 'MAT-003', '2026-04-10', 12, 2, 1, 'FRACCIONADO', 3, 'SIN CAMPANA', 0.00, 0.00, 0.00, 1450.00, 101.50, 1551.50, 517.17),
  (4, 'MAT-004', '2026-09-07', 8, 4, 2, 'FRACCIONADO', 2, 'CAMPAÑA ESCOLAR', 10.00, 98.00, 78.40, 803.60, 32.14, 835.74, 417.87),
  (5, 'MAT-005', '2026-09-08', 14, 4, 2, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 98.00, 78.40, 803.60, 0.00, 803.60, 0.00),
  (6, 'MAT-006', '2026-09-10', 18, 3, 2, 'FRACCIONADO', 4, 'CAMPAÑA ESCOLAR', 10.00, 98.00, 78.40, 803.60, 80.36, 883.96, 220.99),
  (7, 'MAT-007', '2026-10-01', 6, 2, 5, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 0.00, 990.00, 0.00),
  (8, 'MAT-008', '2026-10-01', 9, 2, 5, 'FRACCIONADO', 2, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 39.60, 1029.60, 514.80),
  (9, 'MAT-009', '2026-10-01', 12, 2, 5, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 0.00, 990.00, 0.00),
  (10, 'MAT-010', '2026-10-02', 16, 1, 5, 'FRACCIONADO', 2, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 39.60, 1029.60, 514.80),
  (11, 'MAT-011', '2026-10-02', 19, 1, 5, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 0.00, 990.00, 0.00),
  (12, 'MAT-012', '2026-10-02', 21, 1, 5, 'FRACCIONADO', 2, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 39.60, 1029.60, 514.80),
  (13, 'MAT-013', '2026-10-03', 8, 4, 5, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 0.00, 990.00, 0.00),
  (14, 'MAT-014', '2026-10-03', 11, 4, 5, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 0.00, 990.00, 0.00),
  (15, 'MAT-015', '2026-10-04', 14, 4, 5, 'FRACCIONADO', 2, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 39.60, 1029.60, 514.80),
  (16, 'MAT-016', '2026-10-05', 18, 3, 5, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 110.00, 0.00, 990.00, 0.00, 990.00, 0.00),
  (17, 'MAT-017', '2026-11-02', 6, 1, 3, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 45.00, 27.00, 378.00, 0.00, 378.00, 0.00),
  (18, 'MAT-018', '2026-11-02', 11, 1, 3, 'FRACCIONADO', 2, 'CAMPAÑA ESCOLAR', 10.00, 45.00, 27.00, 378.00, 15.12, 393.12, 196.56),
  (19, 'MAT-019', '2026-11-03', 16, 1, 3, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 45.00, 27.00, 378.00, 0.00, 378.00, 0.00),
  (20, 'MAT-020', '2026-11-20', 11, 3, 4, 'CONTADO', 0, 'CAMPAÑA ESCOLAR', 10.00, 62.00, 0.00, 558.00, 0.00, 558.00, 0.00);

-- cuota (34 filas)
INSERT INTO cuota (id, matricula_id, numero, monto, fec_vencimiento, pagada, fec_pago) VALUES
  (1, 1, 1, 398.75, '2026-04-06', 1, '2026-04-06'),
  (2, 1, 2, 398.75, '2026-05-06', 1, '2026-05-06'),
  (3, 1, 3, 398.75, '2026-06-06', 1, '2026-06-06'),
  (4, 1, 4, 398.75, '2026-07-06', 1, '2026-07-06'),
  (5, 2, 1, 1450.00, '2026-04-08', 1, '2026-04-08'),
  (6, 3, 1, 517.17, '2026-04-10', 1, '2026-04-10'),
  (7, 3, 2, 517.17, '2026-05-10', 1, '2026-05-10'),
  (8, 3, 3, 517.16, '2026-06-10', 0, NULL),
  (9, 4, 1, 417.87, '2026-09-07', 1, '2026-09-07'),
  (10, 4, 2, 417.87, '2026-10-07', 1, '2026-10-07'),
  (11, 5, 1, 803.60, '2026-09-08', 1, '2026-09-08'),
  (12, 6, 1, 220.99, '2026-09-10', 1, '2026-09-10'),
  (13, 6, 2, 220.99, '2026-10-10', 1, '2026-10-10'),
  (14, 6, 3, 220.99, '2026-11-10', 0, NULL),
  (15, 6, 4, 220.99, '2026-12-10', 0, NULL),
  (16, 7, 1, 990.00, '2026-10-01', 1, '2026-10-01'),
  (17, 8, 1, 514.80, '2026-10-01', 1, '2026-10-01'),
  (18, 8, 2, 514.80, '2026-11-01', 1, '2026-11-01'),
  (19, 9, 1, 990.00, '2026-10-01', 1, '2026-10-01'),
  (20, 10, 1, 514.80, '2026-10-02', 1, '2026-10-02'),
  (21, 10, 2, 514.80, '2026-11-02', 0, NULL),
  (22, 11, 1, 990.00, '2026-10-02', 1, '2026-10-02'),
  (23, 12, 1, 514.80, '2026-10-02', 1, '2026-10-02'),
  (24, 12, 2, 514.80, '2026-11-02', 1, '2026-11-02'),
  (25, 13, 1, 990.00, '2026-10-03', 1, '2026-10-03'),
  (26, 14, 1, 990.00, '2026-10-03', 1, '2026-10-03'),
  (27, 15, 1, 514.80, '2026-10-04', 1, '2026-10-04'),
  (28, 15, 2, 514.80, '2026-11-04', 0, NULL),
  (29, 16, 1, 990.00, '2026-10-05', 1, '2026-10-05'),
  (30, 17, 1, 378.00, '2026-11-02', 1, '2026-11-02'),
  (31, 18, 1, 196.56, '2026-11-02', 1, '2026-11-02'),
  (32, 18, 2, 196.56, '2026-12-02', 0, NULL),
  (33, 19, 1, 378.00, '2026-11-03', 0, NULL),
  (34, 20, 1, 558.00, '2026-11-20', 0, NULL);

-- asistencia (66 filas)
INSERT INTO asistencia (id, codigo, estudiante_id, ciclo_id, fecha, estado, observacion) VALUES
  (1, 'ASI-0001', 6, 3, '2026-11-02', 'PRESENTE', ''),
  (2, 'ASI-0002', 11, 3, '2026-11-02', 'PRESENTE', ''),
  (3, 'ASI-0003', 16, 3, '2026-11-02', 'PRESENTE', ''),
  (4, 'ASI-0004', 6, 3, '2026-11-03', 'PRESENTE', ''),
  (5, 'ASI-0005', 11, 3, '2026-11-03', 'PRESENTE', ''),
  (6, 'ASI-0006', 16, 3, '2026-11-03', 'AUSENTE', ''),
  (7, 'ASI-0007', 6, 3, '2026-11-04', 'PRESENTE', ''),
  (8, 'ASI-0008', 11, 3, '2026-11-04', 'TARDANZA', 'Llegó 15 minutos tarde'),
  (9, 'ASI-0009', 16, 3, '2026-11-04', 'PRESENTE', ''),
  (10, 'ASI-0010', 6, 3, '2026-11-05', 'PRESENTE', ''),
  (11, 'ASI-0011', 11, 3, '2026-11-05', 'PRESENTE', ''),
  (12, 'ASI-0012', 16, 3, '2026-11-05', 'AUSENTE', ''),
  (13, 'ASI-0013', 6, 3, '2026-11-06', 'TARDANZA', 'Llegó 15 minutos tarde'),
  (14, 'ASI-0014', 11, 3, '2026-11-06', 'PRESENTE', ''),
  (15, 'ASI-0015', 16, 3, '2026-11-06', 'AUSENTE', ''),
  (16, 'ASI-0016', 6, 3, '2026-11-09', 'PRESENTE', ''),
  (17, 'ASI-0017', 11, 3, '2026-11-09', 'PRESENTE', ''),
  (18, 'ASI-0018', 16, 3, '2026-11-09', 'PRESENTE', ''),
  (19, 'ASI-0019', 6, 3, '2026-11-10', 'PRESENTE', ''),
  (20, 'ASI-0020', 11, 3, '2026-11-10', 'JUSTIFICADO', 'Presentó certificado médico'),
  (21, 'ASI-0021', 16, 3, '2026-11-10', 'TARDANZA', 'Llegó 15 minutos tarde'),
  (22, 'ASI-0022', 6, 3, '2026-11-11', 'PRESENTE', ''),
  (23, 'ASI-0023', 11, 3, '2026-11-11', 'PRESENTE', ''),
  (24, 'ASI-0024', 16, 3, '2026-11-11', 'AUSENTE', ''),
  (25, 'ASI-0025', 6, 3, '2026-11-12', 'PRESENTE', ''),
  (26, 'ASI-0026', 11, 3, '2026-11-12', 'PRESENTE', ''),
  (27, 'ASI-0027', 16, 3, '2026-11-12', 'PRESENTE', ''),
  (28, 'ASI-0028', 6, 3, '2026-11-13', 'PRESENTE', ''),
  (29, 'ASI-0029', 11, 3, '2026-11-13', 'PRESENTE', ''),
  (30, 'ASI-0030', 16, 3, '2026-11-13', 'AUSENTE', ''),
  (31, 'ASI-0031', 6, 3, '2026-11-16', 'PRESENTE', ''),
  (32, 'ASI-0032', 11, 3, '2026-11-16', 'PRESENTE', ''),
  (33, 'ASI-0033', 16, 3, '2026-11-16', 'AUSENTE', ''),
  (34, 'ASI-0034', 6, 3, '2026-11-17', 'TARDANZA', 'Llegó 15 minutos tarde'),
  (35, 'ASI-0035', 11, 3, '2026-11-17', 'PRESENTE', ''),
  (36, 'ASI-0036', 16, 3, '2026-11-17', 'PRESENTE', ''),
  (37, 'ASI-0037', 6, 3, '2026-11-18', 'PRESENTE', ''),
  (38, 'ASI-0038', 11, 3, '2026-11-18', 'PRESENTE', ''),
  (39, 'ASI-0039', 16, 3, '2026-11-18', 'AUSENTE', ''),
  (40, 'ASI-0040', 6, 3, '2026-11-19', 'PRESENTE', ''),
  (41, 'ASI-0041', 11, 3, '2026-11-19', 'AUSENTE', ''),
  (42, 'ASI-0042', 16, 3, '2026-11-19', 'PRESENTE', ''),
  (43, 'ASI-0043', 6, 3, '2026-11-20', 'PRESENTE', ''),
  (44, 'ASI-0044', 11, 3, '2026-11-20', 'PRESENTE', ''),
  (45, 'ASI-0045', 16, 3, '2026-11-20', 'AUSENTE', ''),
  (46, 'ASI-0046', 6, 3, '2026-11-23', 'PRESENTE', ''),
  (47, 'ASI-0047', 11, 3, '2026-11-23', 'PRESENTE', ''),
  (48, 'ASI-0048', 16, 3, '2026-11-23', 'AUSENTE', ''),
  (49, 'ASI-0049', 8, 2, '2026-11-09', 'PRESENTE', ''),
  (50, 'ASI-0050', 14, 2, '2026-11-09', 'PRESENTE', ''),
  (51, 'ASI-0051', 18, 2, '2026-11-09', 'PRESENTE', ''),
  (52, 'ASI-0052', 8, 2, '2026-11-11', 'PRESENTE', ''),
  (53, 'ASI-0053', 14, 2, '2026-11-11', 'AUSENTE', ''),
  (54, 'ASI-0054', 18, 2, '2026-11-11', 'PRESENTE', ''),
  (55, 'ASI-0055', 8, 2, '2026-11-13', 'PRESENTE', ''),
  (56, 'ASI-0056', 14, 2, '2026-11-13', 'PRESENTE', ''),
  (57, 'ASI-0057', 18, 2, '2026-11-13', 'AUSENTE', ''),
  (58, 'ASI-0058', 8, 2, '2026-11-16', 'TARDANZA', 'Llegó 15 minutos tarde'),
  (59, 'ASI-0059', 14, 2, '2026-11-16', 'PRESENTE', ''),
  (60, 'ASI-0060', 18, 2, '2026-11-16', 'PRESENTE', ''),
  (61, 'ASI-0061', 8, 2, '2026-11-18', 'PRESENTE', ''),
  (62, 'ASI-0062', 14, 2, '2026-11-18', 'JUSTIFICADO', 'Presentó certificado médico'),
  (63, 'ASI-0063', 18, 2, '2026-11-18', 'PRESENTE', ''),
  (64, 'ASI-0064', 8, 2, '2026-11-20', 'PRESENTE', ''),
  (65, 'ASI-0065', 14, 2, '2026-11-20', 'PRESENTE', ''),
  (66, 'ASI-0066', 18, 2, '2026-11-20', 'PRESENTE', '');

