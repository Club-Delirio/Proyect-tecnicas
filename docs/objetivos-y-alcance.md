# Objetivos del proyecto y alcance de la solución

**Proyecto:** Sistema de gestión de matrícula y control de asistencia — Academia Preuniversitaria San Fernando
**Curso:** Técnicas de Programación Orientada a Objetos (SIST1202A) — UPN Cajamarca, 2026-2
**Semana del sílabo:** 7 (actualizado para el proyecto final, semana 16)

---

## 1. Problema que origina el proyecto

La Academia Preuniversitaria San Fernando ofrece ciclos regulares de varios meses y ciclos intensivos de pocas semanas, en modalidad presencial y virtual, con campañas de descuento que cambian cada periodo y pago fraccionado en cuotas. Toda esa operación se lleva en cuadernos de admisión y hojas de cálculo que cada persona mantiene por su cuenta. De ese modo de trabajo se desprenden cuatro consecuencias concretas:

1. **Se matricula a más estudiantes de los que caben en el aula.** Como el número de vacantes ocupadas solo está en la cabeza de quien atendió, dos asesores pueden comprometer el mismo cupo y el primer día de clases hay gente de pie.
2. **Cada asesor cotiza un precio distinto.** El descuento de campaña, el descuento por modalidad virtual o por ciclo corto y el recargo por fraccionamiento se calculan a mano, de modo que dos apoderados reciben dos precios diferentes por el mismo ciclo el mismo día.
3. **El estudiante que vuelve se registra de nuevo.** El padrón acumula a la misma persona varias veces con grafías distintas de su nombre, y se pierde el historial de los ciclos que ya llevó.
4. **La inasistencia se detecta tarde.** Las listas de asistencia se archivan sin consolidarse. Cuando se advierte que un estudiante dejó de venir, ya acumuló semanas de ausencia y la deserción es un hecho.

El problema central no es la falta de registros: es que los registros están dispersos, no se consolidan y no imponen una sola regla de precio ni un solo control de aforo.

---

## 2. Objetivo general

Desarrollar un sistema de escritorio en Java, bajo el paradigma orientado a objetos, con interfaz gráfica JavaFX y base de datos MySQL, que centralice la oferta académica, el padrón de estudiantes y docentes, las matrículas con su cronograma de pagos y el control de asistencia de la Academia Preuniversitaria San Fernando, aplicando una sola regla de precio para todo el personal de admisión e impidiendo que se matricule a más estudiantes de los que caben en el aula.

---

## 3. Objetivos específicos

Cada objetivo específico es verificable: se cumple o no se cumple, y su cumplimiento se comprueba ejecutando el programa o revisando la base de datos.

| Código | Objetivo específico | Verificación | Estado |
|---|---|---|---|
| OE-01 | Modelar el dominio con clases abstractas, de modo que los datos y las validaciones comunes se escriban una sola vez. | `Persona` y `Ciclo` son abstractas; `Estudiante`, `Docente`, `CicloRegular` y `CicloIntensivo` las extienden y reutilizan sus validaciones con `super`. | Cumplido |
| OE-02 | Aplicar polimorfismo para que cada objeto responda según su tipo real. | `verDatos()`, `calcularCategoria()`, `calcularDescuento()`, `getPrefijo()` y `convertirALinea()` se sobrescriben en cada clase hija; `Matricula` calcula el precio sin preguntar el tipo de ciclo. | Cumplido |
| OE-03 | Validar los datos en el momento de asignarlos, de modo que ningún objeto llegue a la base de datos incompleto. | Las validaciones están en los `set`; la ventana muestra todos los errores juntos (HU-01 y HU-07). | Cumplido |
| OE-04 | Impedir que un ciclo reciba más matriculados que vacantes y que un estudiante se matricule dos veces en el mismo ciclo. | HU-14; además, la restricción `UNIQUE (estudiante_id, ciclo_id)` en MySQL. | Cumplido |
| OE-05 | Aplicar una sola regla de precio: campaña, descuento propio del tipo de ciclo y recargo por fraccionamiento. | HU-11 y HU-12. | Cumplido |
| OE-06 | Reconocer al estudiante que ya está registrado y conservar su historial de matrículas. | HU-08 y HU-10. | Cumplido |
| OE-07 | Registrar la asistencia con cuatro estados y señalar a los estudiantes en riesgo de deserción. | HU-17 y HU-18. | Cumplido |
| OE-08 | Llevar el cronograma de cuotas, registrar los pagos y anular matrículas sin pagos. | HU-15 y HU-16 (composición `Matricula` ◆— `Cuota`, `ON DELETE CASCADE`). | Cumplido |
| OE-09 | Calcular la planilla docente a partir de las horas dictadas y la bonificación por tutoría. | HU-06 y el tablero de HU-19. | Cumplido |
| OE-10 | Guardar toda la información en una base de datos relacional y acceder a ella con JDBC. | 11 tablas en `sql/01_crear_base_datos.sql`; clase `Conexion` y cuatro controladores con `PreparedStatement` y transacciones (HU-20). | Cumplido |
| OE-11 | Ofrecer una interfaz gráfica cuyas ventanas se diseñen arrastrando componentes en el diseñador de formularios de NetBeans, sin repetir las reglas de validación. | 9 formularios (`.java` + `.form`); las ventanas llaman a los mismos `set` y controladores (HU-22). | Cumplido |
| OE-12 | Permitir registrar, modificar, eliminar y buscar los datos básicos respetando la integridad referencial. | HU-04, HU-06 y HU-09. | Cumplido |
| OE-13 | Presentar los indicadores del periodo con gráficos. | `BarChart` y `PieChart` en Reportes y gráficos (HU-19). | Cumplido |
| OE-14 | Documentar los requerimientos con sus criterios de aceptación y evidenciar su cumplimiento. | 50 requerimientos en `docs/requerimientos-funcionales.md`; 23 historias con 94 escenarios en `docs/Plantilla Historias Usuario_.xlsx`; 36 capturas y 107 casos de prueba en `evidencias/`. | Cumplido |
| OE-15 | Dejar registro auditable de la participación de cada integrante. | Historial de commits y pull requests de `Club-Delirio/Proyect-tecnicas`. | Cumplido |

---

## 4. Alcance de la solución

### 4.1 Lo que el sistema hace

| Proceso | Operaciones incluidas |
|---|---|
| **Oferta académica** | Registrar, modificar y eliminar ciclos regulares e intensivos con los datos propios de cada tipo. Validar código según el tipo (`CIC-000` o `INT-000`), fechas, costo, modalidad y vacantes. Impedir códigos repetidos. Clasificar cada ciclo en básico, intermedio o premium. Filtrar por tipo y categoría. |
| **Plana docente** | Registrar, modificar y eliminar docentes (solo si no son tutores). Calcular el pago por horas, la bonificación por tutorías y la planilla del periodo. Filtrar por especialidad. |
| **Estudiantes** | Registrar, buscar, modificar y eliminar estudiantes (solo sin matrículas ni asistencias). Validar la edad y registrar los datos del apoderado (documento, nombres, parentesco, teléfono y correo), obligatorio para el menor de edad y reutilizable entre hermanos. Reconocer al estudiante que vuelve. Mostrar su historial y si es nuevo o recurrente. |
| **Matrícula** | Registrar la campaña vigente. Cotizar con el desglose del precio y el cronograma. Registrar la matrícula con sus cuotas en una transacción, descontar la vacante, cerrar el ciclo al llenarse e impedir la matrícula duplicada. |
| **Pagos** | Mostrar el cronograma con cuotas pagadas, pendientes y vencidas; registrar el pago de cada cuota; anular una matrícula sin pagos y devolver la vacante. |
| **Control de asistencia** | Registrar la asistencia con cuatro estados, impedir el doble registro y las fechas futuras, eliminar un registro equivocado y mostrar el porcentaje con la alerta de riesgo de deserción. |
| **Reportes** | Tablero con ocho indicadores, gráficos de barras y circular, historial de matrículas y exportación a CSV. |
| **Persistencia** | Base de datos MySQL `academia_san_fernando` con 11 tablas; scripts de creación, datos de prueba, consultas y respaldo en `sql/`. |

### 4.2 Lo que el sistema no hace

| Función excluida | Requerimiento | Motivo de la exclusión |
|---|---|---|
| Control de acceso por usuario y perfil | RF-44 | Queda fuera del plazo del proyecto (restricción R-04) |
| Bitácora de quién hizo cada operación | RF-45 | Depende del control de acceso |
| Comprobante de matrícula en PDF | RF-26 | El reporte se exporta a CSV (restricción R-09) |
| Traslado de un estudiante entre ciclos | RF-29 | Restricción R-04 |
| Horarios, cruces del docente, plan de estudios y aulas | RF-06, RF-07, RF-08, RF-11 | Restricción R-04 |
| Simulacros y resultados de admisión | RF-18, RF-20 | Fuera del problema central: el proyecto atiende matrícula, pagos y asistencia |
| Notificación al apoderado | RF-34 | Requiere un servicio de mensajería externo |
| Respaldo desde el propio programa | RF-41 | Se hace con `mysqldump` o phpMyAdmin, como indica el manual |

### 4.3 Límites técnicos de lo entregado

| Aspecto | Límite |
|---|---|
| Entorno de ejecución | JDK 21, JavaFX SDK 21 y Apache NetBeans (proyecto Ant) |
| Interfaz | Swing: 9 formularios del diseñador de NetBeans (JFrame + JInternalFrame), gráficos con JavaFX |
| Almacenamiento | MySQL 8 o MariaDB 10.4+ (XAMPP) en `localhost:3306`, usuario `root` sin contraseña por defecto (se cambia en la clase `Conexion`) |
| Conector | `lib/mysql-connector-j-9.5.0.jar` |
| Concurrencia | Varios equipos pueden apuntar a la misma base de datos cambiando la URL de `Conexion`; no hay control de usuarios |
| Moneda e idioma | Soles; español con tildes (proyecto en UTF-8) |

---

## 5. Entregables del proyecto final

| Entregable | Archivo |
|---|---|
| Informe final | `docs/2026-2 ISC-InformeProyecto Final_Técnicas de Programación Orientada a Objetos.docx` |
| Historias de usuario y criterios de aceptación | `docs/Plantilla Historias Usuario_.xlsx` |
| Código fuente | `src/academia/` (un solo paquete: modelo, acceso a datos, formularios `.java` + `.form`, recursos) |
| Scripts SQL y respaldo de la base de datos | `sql/01_crear_base_datos.sql`, `sql/02_datos_iniciales.sql`, `sql/03_consultas_reportes.sql`, `sql/backup/academia_san_fernando_backup.sql` |
| README y manual de instalación y ejecución | `README.md`, `docs/MANUAL_INSTALACION.md` |
| Diagramas | `docs/diagrama_clases.*`, `docs/diagrama_bd.*`, `docs/ishikawa.*` |
| Evidencias | `evidencias/` (35 capturas y registros de prueba) |
| Entregas anteriores | `docs/semanas-1-6/` y `docs/semanas-7-13/` |

---

## 6. Criterio de éxito del proyecto

1. El proyecto compila en NetBeans sin errores y se ejecuta contra la base de datos creada con los scripts de `sql/`.
2. Las 23 historias de usuario cumplen sus 94 escenarios (columna "Sí" de la plantilla).
3. Lo registrado en una sesión se ve en la siguiente porque queda en MySQL.
4. La base de datos protege la integridad: llaves foráneas, `UNIQUE` y `CHECK`.
5. El historial del repositorio muestra la participación de los cuatro integrantes.
