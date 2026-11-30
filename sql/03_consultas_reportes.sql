-- =====================================================================
-- ACADEMIA PREUNIVERSITARIA SAN FERNANDO
-- Script 03: consultas de reportes (las mismas que usa el programa).
-- Sirven para revisar los datos en phpMyAdmin o en la consola de MySQL.
-- =====================================================================

USE academia_san_fernando;
SET NAMES utf8mb4;

-- 1. Estudiantes con sus datos completos y su apoderado
--    (HERENCIA: persona + estudiante; ASOCIACION: LEFT JOIN al apoderado,
--    que tambien es una persona)
SELECT e.codigo, p.tipo_doc, p.nro_doc, CONCAT(p.ape_paterno, ' ', p.ape_materno, ', ', p.nombres) AS estudiante,
       e.fec_nacimiento, e.colegio, e.carrera_objetivo,
       a.parentesco, CONCAT(pa.nombres, ' ', pa.ape_paterno, ' ', pa.ape_materno) AS apoderado,
       pa.telefono AS telefono_apoderado, a.correo AS correo_apoderado
FROM persona p
INNER JOIN estudiante e ON e.persona_id = p.id
LEFT JOIN apoderado a ON a.persona_id = e.apoderado_id
LEFT JOIN persona pa ON pa.id = a.persona_id
ORDER BY p.ape_paterno, p.ape_materno;

-- 1b. Apoderados con la cantidad de estudiantes a su cargo
SELECT pa.nro_doc, CONCAT(pa.ape_paterno, ' ', pa.ape_materno, ', ', pa.nombres) AS apoderado,
       a.parentesco, pa.telefono, COUNT(e.persona_id) AS estudiantes
FROM apoderado a
INNER JOIN persona pa ON pa.id = a.persona_id
LEFT JOIN estudiante e ON e.apoderado_id = a.persona_id
GROUP BY pa.nro_doc, pa.ape_paterno, pa.ape_materno, pa.nombres, a.parentesco, pa.telefono
ORDER BY pa.ape_paterno;

-- 2. Oferta de ciclos con los datos de su tipo y la cantidad de matriculados
SELECT c.codigo, c.tipo_ciclo, c.nombre, c.modalidad, c.costo_base, c.vacantes,
       (SELECT COUNT(*) FROM matricula m WHERE m.ciclo_id = c.id) AS matriculados,
       r.turno, r.meses_duracion, r.nro_simulacros, i.area, i.semanas_duracion, i.horas_diarias
FROM ciclo c
LEFT JOIN ciclo_regular r ON r.ciclo_id = c.id
LEFT JOIN ciclo_intensivo i ON i.ciclo_id = c.id
ORDER BY c.codigo;

-- 3. Matriculas con estudiante, tutor y ciclo (ASOCIACION: JOIN de cuatro tablas)
SELECT m.codigo, m.fecha, e.codigo AS cod_estudiante,
       CONCAT(pe.ape_paterno, ' ', pe.ape_materno, ', ', pe.nombres) AS estudiante,
       CONCAT(pd.nombres, ' ', pd.ape_paterno) AS tutor, c.codigo AS ciclo,
       m.forma_pago, m.nro_cuotas, m.nombre_campana, m.precio_final
FROM matricula m
INNER JOIN estudiante e ON e.persona_id = m.estudiante_id
INNER JOIN persona pe ON pe.id = e.persona_id
INNER JOIN docente d ON d.persona_id = m.docente_id
INNER JOIN persona pd ON pd.id = d.persona_id
INNER JOIN ciclo c ON c.id = m.ciclo_id
ORDER BY m.codigo;

-- 4. Cronograma y saldo de cada matricula (COMPOSICION: matricula + cuota)
SELECT m.codigo, m.precio_final,
       SUM(CASE WHEN q.pagada THEN q.monto ELSE 0 END) AS pagado,
       m.precio_final - SUM(CASE WHEN q.pagada THEN q.monto ELSE 0 END) AS saldo,
       SUM(CASE WHEN q.pagada = FALSE AND q.fec_vencimiento < CURRENT_DATE THEN 1 ELSE 0 END) AS cuotas_vencidas
FROM matricula m
INNER JOIN cuota q ON q.matricula_id = m.id
GROUP BY m.id, m.codigo, m.precio_final
ORDER BY m.codigo;

-- 5. Matriculas e ingresos por ciclo (grafico de barras del programa)
SELECT c.codigo, c.nombre, c.vacantes, COUNT(m.id) AS matriculas,
       COALESCE(SUM(m.precio_final), 0) AS ingreso
FROM ciclo c
LEFT JOIN matricula m ON m.ciclo_id = c.id
GROUP BY c.id, c.codigo, c.nombre, c.vacantes
ORDER BY c.codigo;

-- 6. Porcentaje de asistencia por estudiante y ciclo; menos de 70% = riesgo de desercion
SELECT e.codigo, CONCAT(p.ape_paterno, ' ', p.ape_materno, ', ', p.nombres) AS estudiante, c.codigo AS ciclo,
       SUM(CASE WHEN a.estado <> 'AUSENTE' THEN 1 ELSE 0 END) AS asistio,
       COUNT(*) AS sesiones,
       ROUND(SUM(CASE WHEN a.estado <> 'AUSENTE' THEN 1 ELSE 0 END) * 100 / COUNT(*)) AS porcentaje
FROM asistencia a
INNER JOIN estudiante e ON e.persona_id = a.estudiante_id
INNER JOIN persona p ON p.id = e.persona_id
INNER JOIN ciclo c ON c.id = a.ciclo_id
GROUP BY e.codigo, p.ape_paterno, p.ape_materno, p.nombres, c.codigo
ORDER BY porcentaje;

-- 7. Planilla docente: pago por horas + bonificacion sobre lo que gestiona como tutor
SELECT d.codigo, CONCAT(p.ape_paterno, ' ', p.ape_materno, ', ', p.nombres) AS docente, d.especialidad,
       d.tarifa_hora * d.horas_dictadas AS pago_horas,
       ROUND(COALESCE(SUM(m.precio_final), 0) * d.bonificacion / 100, 2) AS bonificacion,
       COUNT(m.id) AS tutorias
FROM docente d
INNER JOIN persona p ON p.id = d.persona_id
LEFT JOIN matricula m ON m.docente_id = d.persona_id
GROUP BY d.persona_id, d.codigo, p.ape_paterno, p.ape_materno, p.nombres, d.especialidad, d.tarifa_hora,
         d.horas_dictadas, d.bonificacion
ORDER BY d.codigo;
