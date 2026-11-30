# Requerimientos funcionales y criterios de aceptación

**Proyecto:** Sistema de gestión de matrícula y control de asistencia — Academia Preuniversitaria San Fernando
**Curso:** Técnicas de Programación Orientada a Objetos (SIST1202A) — UPN Cajamarca, 2026-2
**Equipo:** Cachi Tantaleán Anderson Alexis · Chuquimango Verástegui Jhocep Jhanpier · Rodrigo Ortiz Sumil Arturo · Rojas Valdivia Jhann Frank
**Repositorio:** `Club-Delirio/Proyect-tecnicas` · **Paquete:** `academia`  
**Última actualización:** semana 16 (proyecto final) — 28 requerimientos implementados de un catálogo de 50. El sistema final usa Java 21, interfaz Swing hecha con el diseñador de formularios de NetBeans (gráficos con JavaFX) y base de datos MySQL con JDBC.

---

## 1. Convenciones

| Elemento | Significado |
|---|---|
| **RF-nn** | Código del requerimiento funcional. Es inmutable: una vez asignado no se reutiliza. |
| **Prioridad Alta** | Sin este requerimiento el sistema no cumple su propósito mínimo. |
| **Prioridad Media** | Agrega valor relevante, pero el sistema opera sin él. |
| **Prioridad Baja** | Mejora la experiencia o la presentación de la información. |
| **Implementado** | Codificado en Java, compilado y verificado en esta entrega. |
| **Reemplazado** | Requerimiento de una entrega anterior que la versión final resuelve de otra forma (se explica en su fila). |
| **Pendiente** | Documentado y con criterios de aceptación definidos; queda fuera del alcance del proyecto final. |
| **Evidencia** | Captura de la carpeta `evidencias/` que muestra el criterio cumplido en la ejecución. |

Los criterios de aceptación se redactan en el formato **Dado / Cuando / Entonces**. Cada criterio describe una condición verificable: o se cumple o no se cumple, sin interpretación intermedia.

---

## 2. Resumen por módulo

| Módulo | Códigos | Total | Implementados | Pendientes |
|---|---|---|---|---|
| M1. Oferta académica | RF-01 a RF-08, RF-48 | 9 | 5 | 4 |
| M2. Plana docente | RF-09 a RF-14, RF-47 | 7 | 2 | 5 |
| M3. Estudiantes | RF-15 a RF-21, RF-46 | 8 | 5 | 3 |
| M4. Matrícula y pagos | RF-22 a RF-30 | 9 | 6 | 3 |
| M5. Control de asistencia | RF-31 a RF-34, RF-50 | 5 | 2 | 3 |
| M6. Reportes, persistencia e interfaz | RF-35 a RF-45, RF-49 | 12 | 8 (+1 reemplazado) | 3 |
| **Total** | **RF-01 a RF-50** | **50** | **28** | **21** |

RF-46 a RF-50 se agregaron en el proyecto final (los códigos no se reutilizan, por eso van al final de la numeración). Los 45 requerimientos originales tienen **192 criterios de aceptación** en la sección 4 (197 con los cinco del apoderado que se agregaron a RF-15 en el proyecto final); los escenarios verificados sobre la versión final (94, en 23 historias) están en `docs/Plantilla Historias Usuario_.xlsx`.

---

## 3. Catálogo de requerimientos

### M1. Oferta académica

| Código | Requerimiento | Prioridad | Estado |
|---|---|---|---|
| RF-01 | Registrar en la oferta un ciclo regular o un ciclo intensivo, con los datos comunes y los que son propios de su tipo. | Alta | Implementado |
| RF-02 | Impedir que el mismo ciclo se registre dos veces, comparando su código. | Alta | Implementado |
| RF-03 | Clasificar automáticamente cada ciclo en categoría básica, intermedia o premium según las reglas de su tipo. | Alta | Implementado |
| RF-04 | Modificar el costo base de un ciclo que todavía tiene vacantes abiertas. | Alta | Implementado |
| RF-05 | Cancelar un ciclo que no alcanzó el mínimo de matriculados, notificando a los inscritos. | Media | Pendiente |
| RF-06 | Definir el plan de estudios de cada ciclo indicando qué asignaturas lo componen. | Alta | Pendiente |
| RF-07 | Registrar el horario semanal de cada ciclo, con día y hora de cada sesión. | Alta | Pendiente |
| RF-08 | Asignar un aula física a cada ciclo presencial y comprobar que su aforo cubra las vacantes. | Media | Pendiente |
| RF-48 | Eliminar un ciclo registrado por error, solo si no tiene matrículas ni asistencias. | Media | Implementado |

### M2. Plana docente

| Código | Requerimiento | Prioridad | Estado |
|---|---|---|---|
| RF-09 | Registrar un docente con su especialidad, su tarifa por hora y su bonificación, y acumular las horas que dicta y las matrículas que tutorea. | Alta | Implementado |
| RF-10 | Asignar a cada docente las asignaturas que dicta según su especialidad. | Alta | Pendiente |
| RF-11 | Detectar y rechazar los cruces de horario de un mismo docente en dos ciclos. | Alta | Pendiente |
| RF-12 | Registrar la asistencia del docente a cada sesión dictada. | Alta | Pendiente |
| RF-13 | Dar de baja a un docente conservando el historial de los ciclos que dictó. | Media | Pendiente |
| RF-14 | Liquidar y registrar el pago efectivo de la planilla docente de cada periodo. | Alta | Pendiente |
| RF-47 | Modificar los datos de un docente y eliminarlo solo si no es tutor de ninguna matrícula. | Media | Implementado |

### M3. Estudiantes

| Código | Requerimiento | Prioridad | Estado |
|---|---|---|---|
| RF-15 | Registrar un estudiante con su documento, sus datos de contacto, su colegio de procedencia, la carrera a la que postula y su apoderado. | Alta | Implementado |
| RF-16 | Reconocer al estudiante que ya está registrado y actualizar su fecha de última visita en lugar de duplicarlo. | Alta | Implementado |
| RF-17 | Guardar en la ficha del estudiante el historial de los ciclos en los que se matriculó. | Alta | Implementado |
| RF-18 | Registrar el resultado de los simulacros de cada estudiante y su puntaje acumulado. | Alta | Pendiente |
| RF-19 | Emitir el carné del estudiante con su código y su fotografía. | Baja | Pendiente |
| RF-20 | Registrar el resultado del examen de admisión al que postuló el estudiante. | Media | Pendiente |
| RF-21 | Clasificar a los estudiantes en nuevos y recurrentes según su historial de matrículas. | Media | Implementado |
| RF-46 | Buscar estudiantes por código, documento, nombre o apellido, modificar sus datos y eliminarlos si no tienen matrículas ni asistencias. | Alta | Implementado |

### M4. Matrícula y pagos

| Código | Requerimiento | Prioridad | Estado |
|---|---|---|---|
| RF-22 | Configurar la campaña de descuento vigente y aplicar además el descuento propio del tipo de ciclo. | Alta | Implementado |
| RF-23 | Cotizar el precio final de la matrícula mostrando el desglose completo, sin registrarla. | Alta | Implementado |
| RF-24 | Registrar la matrícula indicando la forma de pago: al contado o fraccionada en 2, 3 o 4 cuotas. | Alta | Implementado |
| RF-25 | Impedir matricular a un estudiante en un ciclo sin vacantes o en el que ya está matriculado. | Alta | Implementado |
| RF-26 | Emitir el comprobante de la matrícula en formato PDF con el desglose del precio. | Media | Pendiente |
| RF-27 | Registrar el cronograma de cuotas y el estado de pago de cada una. | Alta | Implementado |
| RF-28 | Anular una matrícula y devolver la vacante al ciclo. | Alta | Implementado |
| RF-29 | Trasladar a un estudiante de un ciclo a otro conservando lo pagado. | Media | Pendiente |
| RF-30 | Aplicar descuento por hermanos matriculados en el mismo periodo. | Media | Pendiente |

### M5. Control de asistencia

| Código | Requerimiento | Prioridad | Estado |
|---|---|---|---|
| RF-31 | Registrar la asistencia de un estudiante a una sesión de su ciclo, con su estado y una observación opcional. | Alta | Implementado |
| RF-32 | Registrar la asistencia de forma masiva para todos los estudiantes de un ciclo en una sola operación. | Media | Pendiente |
| RF-33 | Justificar una ausencia adjuntando el documento de sustento del apoderado. | Media | Pendiente |
| RF-34 | Notificar al apoderado el mismo día en que el estudiante registra una ausencia. | Alta | Pendiente |
| RF-50 | Eliminar un registro de asistencia equivocado, con confirmación. | Baja | Implementado |

### M6. Reportes, persistencia e interfaz

| Código | Requerimiento | Prioridad | Estado |
|---|---|---|---|
| RF-35 | Mostrar la oferta académica agrupada por categoría, con el estado y las vacantes de cada ciclo. | Alta | Implementado |
| RF-36 | Emitir el listado de estudiantes y docentes, el historial de matrículas, las estadísticas del periodo, el reporte financiero y el reporte de asistencia con alerta de riesgo. | Alta | Implementado |
| RF-37 | Mostrar un tablero con los indicadores del periodo: matriculados, ingreso y ocupación. | Media | Implementado |
| RF-38 | Comparar las matrículas del periodo contra las del periodo anterior. | Media | Pendiente |
| RF-39 | Guardar la información en archivos de texto, recuperarla al iniciar y exportar el historial de matrículas a un archivo CSV. | Alta | Implementado (exporta a CSV; el guardado en archivos de texto se reemplazó por la base de datos, RF-42) |
| RF-40 | Recuperar los archivos de forma automática al abrir el programa, sin que el usuario deba solicitarlo. | Alta | Implementado (al abrir, los datos se leen de MySQL) |
| RF-41 | Generar una copia de respaldo cuyo nombre incluya la fecha y la hora de creación. | Media | Reemplazado (el respaldo se hace con mysqldump o phpMyAdmin; ver el manual de instalación) |
| RF-42 | Migrar el almacenamiento de archivos de texto a una base de datos relacional. | Alta | Implementado (MySQL con JDBC) |
| RF-43 | Ofrecer una interfaz gráfica de escritorio para el personal de la academia. | Alta | Implementado (formularios Swing del diseñador de NetBeans, con gráficos JavaFX) |
| RF-44 | Controlar el acceso con usuario, contraseña y perfil diferenciado por cargo. | Alta | Pendiente |
| RF-45 | Registrar en una bitácora quién hizo cada matrícula, anulación y cambio de costo. | Media | Pendiente |
| RF-49 | Mostrar gráficos de barras y circular con las matrículas, vacantes e ingresos por ciclo y la forma de pago. | Media | Implementado |

---

## 4. Criterios de aceptación

> Estos criterios se redactaron entre las semanas 9 y 13, cuando el programa guardaba en archivos de texto. Para la versión final (JavaFX + MySQL) los escenarios verificados, con su evidencia, están en `docs/Plantilla Historias Usuario_.xlsx`. RF-46 a RF-50 solo tienen sus escenarios en esa plantilla.

### RF-01 — Registrar un ciclo en la oferta · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 1.1 | Alta de un ciclo regular | El operador elige el tipo `CICLO` | Se crea el objeto y se le asignan sus datos | Se instancia un `CicloRegular` y se guarda en la colección de `Ciclo` por upcasting |
| 1.2 | Alta de un ciclo intensivo | El operador elige el tipo `CURSO` | Se crea el objeto y se le asignan sus datos | Se instancia un `CicloIntensivo` y se guarda en la misma colección |
| 1.3 | Datos propios del tipo | El ciclo ya tiene sus datos comunes | El programa comprueba `c instanceof CicloRegular` y hace el downcasting | Al ciclo regular se le piden turno, meses y simulacros; al curso, área, semanas y horas diarias |
| 1.4 | Código con formato inválido | El código no tiene la forma `CIC-000` ni `CUR-000` | Se invoca `setCodigo()` | Se muestra el formato esperado y el atributo queda sin asignar |
| 1.5 | Orden de las fechas | Se intenta asignar la fecha de fin sin haber asignado la de inicio | Se invoca `setFec_fin()` | Se muestra `Error: primero debe ingresar la fecha de inicio` |
| 1.6 | Fecha de fin anterior al inicio | La fecha de fin no es posterior a la de inicio | Se invoca `setFec_fin()` | Se muestra `Error: la fecha de fin debe ser posterior a la de inicio` |
| 1.7 | Costo base fuera de rango | El costo es menor a 150 o mayor a 5000 soles | Se invoca `setCosto_base()` | Se muestra `Error: el costo base debe estar entre S/ 150 y S/ 5000` |
| 1.8 | Modalidad no reconocida | La modalidad no es `PRESENCIAL` ni `VIRTUAL` | Se invoca `setModalidad()` | Se muestra `Error: la modalidad debe ser PRESENCIAL o VIRTUAL` |
| 1.9 | Orden de las vacantes | Se intenta asignar las vacantes sin haber asignado la modalidad | Se invoca `setVacantes()` | Se muestra `Error: primero debe ingresar si es PRESENCIAL o VIRTUAL` |
| 1.10 | Aforo del presencial | La modalidad es `PRESENCIAL` y se piden más de 45 vacantes | Se invoca `setVacantes()` | Se muestra `Error: un ciclo PRESENCIAL no puede superar las 45 vacantes por aula` |
| 1.11 | Coherencia de los simulacros | El ciclo dura 5 meses y se indican 3 simulacros | Se invoca `setNro_simulacros()` | Se exige al menos un simulacro por mes y se vuelve a pedir el dato |
| 1.12 | Entrada no numérica | El operador escribe texto donde se espera un número | `Integer.parseInt()` lanza `NumberFormatException` | `leerEntero()` la captura, muestra el aviso y vuelve a pedir el dato |
| 1.13 | Fecha mal escrita | La fecha no tiene el formato `aaaa-mm-dd` | `LocalDate.parse()` lanza `DateTimeParseException` | `leerFecha()` la captura y vuelve a pedir la fecha |

**Clases involucradas:** `Ciclo`, `CicloRegular`, `CicloIntensivo`, `AcademiaSanFernando`


**Evidencia:** [`03_ciclo_registrado`](../evidencias/03_ciclo_registrado.png), [`04_ciclo_validaciones`](../evidencias/04_ciclo_validaciones.png)
---

### RF-02 — Impedir el registro duplicado por código · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 2.1 | Código nuevo | El código no existe en la colección | Se recorre la colección antes de asignarlo | El código se asigna y el registro continúa |
| 2.2 | Código repetido | Ya hay un ciclo con ese código | El recorrido encuentra la coincidencia | Se muestra `Error: ya existe un ciclo con el codigo ...` y no se registra |
| 2.3 | Comparación sin distinguir mayúsculas | El código se escribe en minúsculas | La comparación usa `equalsIgnoreCase()` | Se detecta igual como duplicado |
| 2.4 | La colección no se altera | Se rechazó un código duplicado | Se consulta el tamaño de la colección | La cantidad de ciclos es la misma que antes del intento |

**Clases involucradas:** `Ciclo`, `AcademiaSanFernando`


**Evidencia:** [`log_pruebas_bd.txt`](../evidencias/log_pruebas_bd.txt)
---

### RF-03 — Clasificación automática por categoría · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 3.1 | Ciclo regular básico | El costo base del ciclo regular es menor a 600 soles | Se invoca `calcularCategoria()` | Devuelve `BASICO` |
| 3.2 | Ciclo regular intermedio | El costo base está entre 600 y 1200 soles | Se invoca `calcularCategoria()` | Devuelve `INTERMEDIO` |
| 3.3 | Ciclo regular premium | El costo base supera los 1200 soles | Se invoca `calcularCategoria()` | Devuelve `PREMIUM` |
| 3.4 | Ciclo intensivo por carga horaria | El curso tiene 6 o más horas diarias | Se invoca `calcularCategoria()` | Devuelve `PREMIUM` sin considerar el costo |
| 3.5 | Ciclo intensivo por costo | El curso tiene menos de 6 horas diarias | Se invoca `calcularCategoria()` | Clasifica por costo: menos de 400 básico, hasta 900 intermedio, más premium |
| 3.6 | Clasificación automática | Se termina de registrar un ciclo | El programa muestra la confirmación | Informa la categoría y el descuento asignados sin que el operador los haya ingresado |

**Clases involucradas:** `Ciclo`, `CicloRegular`, `CicloIntensivo`


**Evidencia:** [`03_ciclo_registrado`](../evidencias/03_ciclo_registrado.png), [`05_ciclos_filtro_premium`](../evidencias/05_ciclos_filtro_premium.png)
---

### RF-04 — Modificar el costo base · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 4.1 | Cambio permitido | El ciclo sigue con vacantes abiertas | Se modifica su costo base | El nuevo costo se asigna y la categoría se recalcula |
| 4.2 | Cambio bloqueado | El ciclo ya tiene matriculados | Se intenta modificar su costo | La operación se rechaza para no alterar lo ya cobrado |
| 4.3 | Registro del cambio | Se modifica el costo | Se confirma la operación | Queda registrado el costo anterior, el nuevo y la fecha |

---

### RF-05 — Cancelar un ciclo sin quórum · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 5.1 | Cancelación | El ciclo no alcanzó el mínimo de matriculados antes de su fecha de inicio | Se cancela | El ciclo deja de aparecer en la oferta y se marca como cancelado |
| 5.2 | Notificación | El ciclo se cancela | Se confirma la operación | Se listan los estudiantes afectados para contactarlos |

---

### RF-06 — Plan de estudios del ciclo · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 6.1 | Asociación de asignaturas | Existen asignaturas registradas | Se agregan al plan de un ciclo | El ciclo muestra la lista de asignaturas que lo componen |
| 6.2 | Asignatura repetida | La asignatura ya está en el plan | Se intenta agregarla otra vez | Se rechaza indicando que ya pertenece al plan |

---

### RF-07 — Horario semanal · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 7.1 | Bloque válido | El día es de lunes a sábado y la hora corresponde al turno del ciclo | Se registra el bloque | El bloque queda asociado al ciclo |
| 7.2 | Bloque fuera del turno | La hora no corresponde al turno | Se registra el bloque | Se rechaza indicando el rango horario del turno |

---

### RF-08 — Aula física del ciclo presencial · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 8.1 | Aforo suficiente | El aula tiene capacidad igual o mayor a las vacantes del ciclo | Se asigna el aula | La asignación procede |
| 8.2 | Aforo insuficiente | El aula tiene menos capacidad que las vacantes | Se asigna el aula | Se rechaza indicando el aforo del aula y las vacantes del ciclo |

---

### RF-09 — Registrar docente y calcular su pago · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 9.1 | Código con el formato exigido | El código tiene la forma `DOC-000` | Se invoca `setCodigo()` | El código se asigna en mayúsculas |
| 9.2 | Código con formato inválido | El código es `D-1` o `DOCENTE1` | Se invoca `setCodigo()` | Se muestra `Error: el codigo debe tener el formato DOC-000 (ejemplo DOC-001)` |
| 9.3 | Especialidad no reconocida | La especialidad no está entre las seis que dicta la academia | Se invoca `setEspecialidad()` | Se muestra la lista de especialidades válidas |
| 9.4 | Tarifa fuera de rango | La tarifa es menor a 15 o mayor a 120 soles | Se invoca `setTarifa_hora()` | Se muestra `Error: la tarifa por hora debe estar entre S/ 15 y S/ 120` |
| 9.5 | Bonificación fuera de rango | El porcentaje es 0 o mayor a 5 | Se invoca `setBonificacion()` | Se muestra `Error: la bonificacion debe estar entre 1 y 5 por ciento` |
| 9.6 | Documento ya registrado | El documento pertenece a otra persona de la colección | El recorrido encuentra la coincidencia | Se muestra `Error: ya existe una persona con el documento ...` y no se registra |
| 9.7 | Horas fuera de rango | Se indican 0 o más de 200 horas en el mes | Se invoca `registrarHoras()` | Se muestra el rango permitido y el acumulado no cambia |
| 9.8 | Pago por dictado | La tarifa es 35 soles y dictó 80 horas | Se invoca `calcularPagoHoras()` | Devuelve 2800.00 |
| 9.9 | Bonificación por tutoría | El monto gestionado es 5096.30 y la bonificación 3 % | Se invoca `calcularBonificacion()` | Devuelve 152.89, redondeado a dos decimales |
| 9.10 | Pago total | Se suman el pago por dictado y la bonificación | Se invoca `calcularPagoTotal()` | Devuelve 2952.89 |

**Clases involucradas:** `Persona`, `Docente`, `AcademiaSanFernando`


**Evidencia:** [`15_docente_registrado`](../evidencias/15_docente_registrado.png), [`16_docentes_plana`](../evidencias/16_docentes_plana.png)
---

### RF-10 — Asignaturas por especialidad · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 10.1 | Asignación coherente | La asignatura corresponde a la especialidad del docente | Se asigna | La asignación procede |
| 10.2 | Asignación incoherente | La asignatura no corresponde a su especialidad | Se asigna | Se emite un aviso y se pide confirmación |

---

### RF-11 — Cruce de horario del docente · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 11.1 | Sin cruce | El docente no dicta en otro ciclo en ese día y hora | Se asigna el bloque | La asignación procede |
| 11.2 | Con cruce | El docente ya dicta en otro ciclo en ese día y hora | Se asigna el bloque | Se rechaza indicando el ciclo en conflicto |

---

### RF-12 — Asistencia del docente · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 12.1 | Sesión dictada | El docente dicta la sesión | Se registra su asistencia | Las horas cuentan para el cálculo de su pago |
| 12.2 | Sesión no dictada | El docente no asiste | Se registra la ausencia | Las horas de esa sesión se descuentan de su pago |

---

### RF-13 — Baja de docente · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 13.1 | Baja lógica | El docente tiene ciclos dictados | Se da de baja | Deja de aparecer en la lista activa pero su historial se conserva |
| 13.2 | Bloqueo de nuevas tutorías | El docente está dado de baja | Se intenta asignarle una tutoría | La operación se rechaza |

---

### RF-14 — Liquidación de la planilla · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 14.1 | Liquidación del periodo | El periodo se cierra | Se liquida la planilla | Se registra el monto pagado y los acumulados vuelven a cero |
| 14.2 | Doble liquidación | El periodo ya fue liquidado | Se intenta liquidar otra vez | La operación se rechaza indicando la fecha anterior |

---

### RF-15 — Registrar un estudiante · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 15.1 | Registro válido | Todos los datos cumplen las validaciones de la clase base y de la clase `Estudiante` | Se completa el ingreso | El estudiante se guarda en la colección de `Persona` por upcasting |
| 15.2 | Tipo de documento no reconocido | El tipo no es `DNI` ni `CE` | Se invoca `setTipo_doc()` | Se muestra `Error: tipo de documento invalido, solo se acepta DNI o CE` |
| 15.3 | Orden de ingreso del documento | Se intenta asignar el número antes del tipo | Se invoca `setNro_doc()` | Se muestra `Error: primero debe ingresar el tipo de documento` |
| 15.4 | DNI con longitud incorrecta | El tipo es `DNI` y el número no tiene 8 dígitos | Se invoca `setNro_doc()` | Se muestra `Error: el DNI debe tener 8 digitos` |
| 15.5 | CE con longitud incorrecta | El tipo es `CE` y el número no tiene 9 dígitos | Se invoca `setNro_doc()` | Se muestra `Error: el CE debe tener 9 digitos` |
| 15.6 | Código con formato inválido | El código no tiene la forma `EST-000` | Se invoca `setCodigo()` | Se muestra el formato esperado con un ejemplo |
| 15.7 | Edad fuera del rango del postulante | La fecha de nacimiento da una edad menor a 14 o mayor a 30 | Se invoca `setFec_nacimiento()` | Se muestra el rango permitido y la edad calculada |
| 15.8 | Menor de edad sin apoderado | La edad calculada es menor a 18 y la sección del apoderado está vacía | Se invoca `setApoderado(null)` | Se muestra `Error: el postulante es menor de edad (15 años), registre los datos de su apoderado` |
| 15.9 | Teléfono inválido | El teléfono no tiene 9 dígitos o no empieza con 9 | Se invoca `setTelefono()` | Se muestra `Error: el telefono debe tener 9 digitos y empezar con 9` |
| 15.10 | Nombres con números | Los nombres contienen dígitos | Se invoca `setNombres()` | Se muestra `Error: los nombres solo deben tener letras (minimo 2)` |
| 15.11 | Datos del apoderado | El estudiante tiene apoderado | Se registra el estudiante | Se guarda un objeto `Apoderado` (hereda de `Persona`) con documento, nombres, apellidos, teléfono, parentesco y correo, en la misma transacción que el estudiante |
| 15.12 | Parentesco y correo | El parentesco no está en la lista o el correo no tiene la forma `nombre@dominio` | Se invocan `setParentesco()` y `setCorreo()` | Se rechaza el dato con un mensaje que empieza por *Apoderado* |
| 15.13 | Apoderado compartido | El documento del apoderado ya pertenece a un apoderado (hermanos) | Se registra al segundo estudiante | Se reutiliza el apoderado y se actualizan sus datos; no se crea otra persona |
| 15.14 | El apoderado es otra persona | El documento del apoderado es el del estudiante o el de un docente | Se registra el estudiante | No se registra y se deshace la transacción |
| 15.15 | Mayor de edad | El estudiante tiene 18 años o más | Se deja vacía la sección del apoderado | Se registra sin apoderado (`apoderado_id` NULL) |

**Clases involucradas:** `Persona`, `Estudiante`, `Apoderado`


**Evidencia:** [`07_estudiante_registrado`](../evidencias/07_estudiante_registrado.png), [`08_estudiante_validaciones`](../evidencias/08_estudiante_validaciones.png), [`09b_apoderado_encontrado`](../evidencias/09b_apoderado_encontrado.png)
---

### RF-16 — Reconocer al estudiante ya registrado · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 16.1 | Estudiante que vuelve | El documento ya pertenece a un estudiante | El recorrido lo encuentra y se hace el downcasting a `Estudiante` | Se invoca `registrarVisita()`, se avisa que ya estaba registrado y se muestran sus datos |
| 16.2 | Sin duplicado | El estudiante ya existía | Se consulta el tamaño de la colección | La cantidad de personas no aumenta |
| 16.3 | Documento de un docente | El documento pertenece a un docente, no a un estudiante | El recorrido lo encuentra pero el `instanceof` falla | Se muestra `Error: ese documento ya pertenece a un docente` |
| 16.4 | Actualización de la visita | El estudiante vuelve a la academia | Se invoca `registrarVisita()` | La fecha de última visita pasa a ser la del día |

**Clases involucradas:** `Estudiante`, `Persona`, `AcademiaSanFernando`


**Evidencia:** [`09_estudiante_reconocido`](../evidencias/09_estudiante_reconocido.png)
---

### RF-17 — Historial de matrículas del estudiante · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 17.1 | Registro de la matrícula | La matrícula se confirma | Se invoca `agregarMatricula()` | El ciclo entra en la lista del estudiante y se actualiza su última visita |
| 17.2 | Varias matrículas | El estudiante se matriculó en más de un ciclo | Se consulta su ficha | Se listan todos sus ciclos con tipo, código, nombre y categoría |
| 17.3 | Estudiante sin matrículas | El estudiante nunca se matriculó | Se consulta su ficha | Se muestra `No tiene matriculas` |
| 17.4 | La lista acumula | El estudiante acumula matrículas sucesivas | Se consulta la colección interna | Los elementos anteriores se conservan: la relación es de uno a muchos |

**Clases involucradas:** `Estudiante`, `Ciclo`


**Evidencia:** [`06_estudiantes_historial`](../evidencias/06_estudiantes_historial.png)
---

### RF-18 — Resultados de los simulacros · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 18.1 | Registro del puntaje | El estudiante rinde un simulacro | Se registra su puntaje | El puntaje queda asociado al estudiante y al simulacro |
| 18.2 | Promedio acumulado | El estudiante rindió varios simulacros | Se consulta su ficha | Se muestra su promedio y su evolución |

---

### RF-19 — Carné del estudiante · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 19.1 | Emisión | El estudiante está matriculado | Se solicita el carné | Se genera con su código, su nombre, su ciclo y su fotografía |
| 19.2 | Sin matrícula | El estudiante no está matriculado | Se solicita el carné | La emisión se rechaza |

---

### RF-20 — Resultado del examen de admisión · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 20.1 | Ingreso registrado | El estudiante ingresó a la universidad | Se registra el resultado | Queda asociado a su ficha y al ciclo que llevó |
| 20.2 | Tasa de ingreso | Varios estudiantes de un ciclo rindieron el examen | Se consulta el ciclo | Se muestra el porcentaje de ingresantes |

---

### RF-21 — Clasificación de estudiantes · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 21.1 | Estudiante recurrente | El estudiante tiene dos o más ciclos en su historial | Se invoca `calcularTipoEstudiante()` | Devuelve `RECURRENTE` |
| 21.2 | Estudiante nuevo | El estudiante tiene una sola matrícula o ninguna | Se invoca `calcularTipoEstudiante()` | Devuelve `NUEVO` |
| 21.3 | Reclasificación al anular | Un estudiante recurrente pierde su segunda matrícula por anulación | Se vuelve a consultar su tipo | Vuelve a ser `NUEVO` |
| 21.4 | Visible en pantalla | Hay estudiantes de los dos tipos | Se abre la ventana Estudiantes o el tablero | La columna Tipo muestra la clasificación y el tablero, el conteo de nuevos y recurrentes |

**Clases involucradas:** `Estudiante`, `FrmEstudiantes`, `FrmTablero`


**Evidencia:** [`06_estudiantes_historial`](../evidencias/06_estudiantes_historial.png), [`20_matricula_registrada`](../evidencias/20_matricula_registrada.png), [`32_reportes_graficos`](../evidencias/32_reportes_graficos.png)
---

### RF-22 — Campaña de descuento y descuento del ciclo · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 22.1 | Campaña vigente | La administración indica que hay campaña | Se ingresa su nombre y su porcentaje | El descuento se aplica a todas las matrículas del periodo |
| 22.2 | Descuento fuera de rango | El porcentaje es negativo o mayor a 25 | El bucle `while` valida el valor | Se muestra `Error: el descuento debe estar entre 0 y 25%` y se vuelve a pedir |
| 22.3 | Sin campaña | No hay campaña vigente | Se omite la configuración | La campaña queda como `SIN CAMPANA` con 0 % de descuento |
| 22.4 | Descuento del ciclo virtual | El ciclo regular tiene modalidad `VIRTUAL` | Se invoca `calcularDescuento()` | Devuelve 8 % de descuento adicional |
| 22.5 | Descuento vacacional | El ciclo intensivo dura 4 semanas o menos | Se invoca `calcularDescuento()` | Devuelve 6 % de descuento adicional |
| 22.6 | Sin descuento aplicable | El ciclo no cumple ninguna condición | Se invoca `calcularDescuento()` | Devuelve 0 y el precio no se altera por este concepto |
| 22.7 | Descuento por polimorfismo | La matrícula no sabe si el ciclo es regular o intensivo | `Matricula` invoca `ciclo.calcularDescuento()` | Se ejecuta la versión de `CicloRegular` o la de `CicloIntensivo` según el objeto real |

**Clases involucradas:** `Ciclo`, `CicloRegular`, `CicloIntensivo`, `Matricula`, `AcademiaSanFernando`


**Evidencia:** [`17_campana_aplicada`](../evidencias/17_campana_aplicada.png), [`18_cotizacion`](../evidencias/18_cotizacion.png)
---

### RF-23 — Cotizar sin registrar la matrícula · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 23.1 | Desglose completo | La matrícula está construida con su estudiante, tutor y ciclo | Se invoca `calcularPrecioFinal()` y luego `verDetallePrecio()` | Se muestran costo base, descuento de campaña, descuento del ciclo, subtotal, recargo y precio final |
| 23.2 | Recargo al contado | La forma de pago es `CONTADO` | Se invoca `calcularPorcentajeRecargo()` | Devuelve 0 y el precio final coincide con el subtotal |
| 23.3 | Recargo por cuotas | La forma de pago es `FRACCIONADO` | Se invoca `calcularPorcentajeRecargo()` | Devuelve 4 % a 2 cuotas, 7 % a 3 y 10 % a 4 |
| 23.4 | Cuota mensual | La matrícula es fraccionada | Se invoca `calcularPrecioFinal()` | Se calcula y se muestra la cuota mensual y la cantidad de cuotas |
| 23.5 | Redondeo a dos decimales | Los montos salen con más decimales | Se invoca el método privado `redondear()` | Todos los importes se muestran con dos decimales |
| 23.6 | Cotización sin efecto | El apoderado no confirma la matrícula | Se responde que no al confirmar | La vacante sigue disponible y no se agrega ninguna matrícula |

**Clases involucradas:** `Matricula`, `Ciclo`, `AcademiaSanFernando`


**Evidencia:** [`18_cotizacion`](../evidencias/18_cotizacion.png)
---

### RF-24 — Registrar la matrícula · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 24.1 | Matrícula confirmada | El estudiante, el tutor y el ciclo existen y el ciclo tiene vacantes | Se confirma la matrícula | Se asigna el código correlativo `MAT-n`, se descuenta una vacante, se agrega el ciclo al historial y se acumula al tutor |
| 24.2 | Estudiante inexistente | El código no corresponde a ningún estudiante | Se busca el estudiante | Se muestra `Error: no existe un estudiante con ese codigo. Primero debe registrarlo` |
| 24.3 | Docente inexistente | El código no corresponde a ningún docente | Se busca el tutor | Se muestra `Error: no existe un docente con ese codigo` |
| 24.4 | Ciclo inexistente | El código no corresponde a ningún ciclo | Se busca el ciclo | Se muestra `Error: no existe un ciclo con ese codigo` |
| 24.5 | Forma de pago no reconocida | La forma de pago no es `CONTADO` ni `FRACCIONADO` | Se invoca `setForma_pago()` | Se muestra `Error: la forma de pago debe ser CONTADO o FRACCIONADO` y se vuelve a pedir |
| 24.6 | Número de cuotas no permitido | Las cuotas no son 2, 3 ni 4 | Se invoca `setNro_cuotas()` | Se muestra `Error: solo se fracciona en 2, 3 o 4 cuotas` |
| 24.7 | Código correlativo | Ya existen cinco matrículas | Se confirma la sexta | El código asignado es `MAT-6` |
| 24.8 | Efectos de la matrícula | La matrícula se confirma | Se ejecutan las tres actualizaciones | El ciclo descuenta una vacante, el estudiante suma el ciclo y el tutor suma la matrícula y su monto |

**Clases involucradas:** `Matricula`, `Estudiante`, `Docente`, `Ciclo`, `AcademiaSanFernando`


**Evidencia:** [`19_confirmar_matricula`](../evidencias/19_confirmar_matricula.png), [`20_matricula_registrada`](../evidencias/20_matricula_registrada.png)
---

### RF-25 — Impedir la matrícula sin vacantes o duplicada · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 25.1 | Ciclo con vacantes | El estado es `ABIERTO` y hay cupos libres | Se invoca `hayVacantes()` | Devuelve verdadero y la matrícula continúa |
| 25.2 | Ciclo sin vacantes | Los matriculados igualan a las vacantes | Se invoca `hayVacantes()` | Se muestra `SIN VACANTES: el ciclo ... ya esta CERRADO` y la matrícula se cancela |
| 25.3 | Cierre automático | Se matricula al último cupo disponible | Se invoca `registrarMatriculado()` | El estado pasa de `ABIERTO` a `CERRADO` sin intervención del operador |
| 25.4 | Matrícula duplicada | El estudiante ya figura en ese ciclo | Se recorre su historial antes de matricular | Se muestra `Error: el estudiante ya esta matriculado en ese ciclo` |

**Clases involucradas:** `Ciclo`, `Estudiante`, `AcademiaSanFernando`


**Evidencia:** [`21_matricula_duplicada`](../evidencias/21_matricula_duplicada.png), [`22_sin_vacantes`](../evidencias/22_sin_vacantes.png)
---

### RF-26 — Comprobante en PDF · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 26.1 | Emisión | La matrícula se confirmó | Se solicita el comprobante | Se genera un PDF con el desglose completo del precio |
| 26.2 | Numeración | Ya se emitieron comprobantes | Se emite uno nuevo | El número es consecutivo y no se repite |

---

### RF-27 — Cronograma de cuotas · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 27.1 | Generación | La matrícula es fraccionada en 3 cuotas | Se calcula su precio | La propia matrícula crea 3 cuotas con su monto y su vencimiento mensual (composición) |
| 27.2 | Suma exacta | Se suman todas las cuotas | Se compara con el precio final | Coinciden al céntimo: la última cuota absorbe el redondeo |
| 27.3 | Cuota vencida | Una cuota pasó su fecha sin pago | Se consulta su estado | Aparece como `VENCIDA` |
| 27.4 | Pago | La cuota está pendiente o vencida | Se registra el pago | Pasa a `PAGADA` con la fecha de pago y el saldo se recalcula |
| 27.5 | Pago duplicado | La cuota ya está pagada | Se intenta pagar otra vez | Se rechaza con `Error: la cuota n ya fue pagada el ...` |
| 27.6 | Pago al contado | La matrícula es al contado | Se calcula su precio | Tiene una sola cuota por el precio final |
| 27.7 | Persistencia del pago | Hay cuotas pagadas | Se guarda, se cierra y se vuelve a abrir el programa | Las cuotas pagadas se recuperan de `cuotas.txt` |

**Clases involucradas:** `Matricula`, `Cuota`, `MatriculaController`, `FrmMatricula`, `FrmPagos`


**Evidencia:** [`18_cotizacion`](../evidencias/18_cotizacion.png), [`23_pagos_cronograma`](../evidencias/23_pagos_cronograma.png), [`24_pago_registrado`](../evidencias/24_pago_registrado.png), [`25_pago_duplicado`](../evidencias/25_pago_duplicado.png)
---

### RF-28 — Anular una matrícula · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 28.1 | Anulación válida | La matrícula existe y no tiene cuotas pagadas | Se anula | Sale de la colección, el ciclo recupera la vacante y vuelve a `ABIERTO` si estaba cerrado |
| 28.2 | Reversión de acumulados | La matrícula se anula | Se actualizan los acumulados | El tutor descuenta la matrícula y su monto, y el ciclo sale del historial del estudiante |
| 28.3 | Doble anulación | La matrícula ya fue anulada | Se intenta anular otra vez | Se rechaza porque el código ya no existe |
| 28.4 | Matrícula con pagos | La matrícula tiene al menos una cuota pagada | Se intenta anular | Se rechaza: correspondería una devolución, que está fuera del alcance |
| 28.5 | Composición | La matrícula anulada tenía cuotas | Se anula | Sus cuotas desaparecen con ella |
| 28.6 | Código único | Se anuló una matrícula | Se registra otra | El código nuevo no repite ninguno que esté en uso |

**Clases involucradas:** `MatriculaController`, `Matricula`, `Cuota`, `Ciclo`, `Estudiante`, `Docente`, `FrmPagos`


**Evidencia:** [`26_anular_con_pagos`](../evidencias/26_anular_con_pagos.png), [`27_confirmar_anulacion`](../evidencias/27_confirmar_anulacion.png), [`28_anulacion_ok`](../evidencias/28_anulacion_ok.png)
---

### RF-29 — Traslado entre ciclos · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 29.1 | Traslado válido | El ciclo destino tiene vacantes | Se solicita el traslado | El estudiante queda en el ciclo destino y libera la vacante del origen |
| 29.2 | Diferencia de costo | El ciclo destino cuesta más | Se confirma el traslado | Se calcula y se informa la diferencia a pagar |

---

### RF-30 — Descuento por hermanos · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 30.1 | Hermano matriculado | Otro estudiante con el mismo apoderado está matriculado en el periodo | Se calcula el precio | Se aplica el descuento configurado |
| 30.2 | Descuentos no acumulables | Corresponden el descuento por hermanos y el del ciclo | Se calcula el precio | Se aplica solo el mayor de los dos |

---

### RF-31 — Registrar la asistencia · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 31.1 | Registro válido | El estudiante está matriculado en el ciclo y la fecha no es futura | Se completa el ingreso | Se asigna el código correlativo `ASI-n` y la asistencia entra en la colección |
| 31.2 | Estudiante sin matrícula | El estudiante no tiene ninguna matrícula | Se intenta registrar su asistencia | Se muestra que el estudiante no tiene matrícula y no se pide más datos |
| 31.3 | Ciclo no cursado | El estudiante no está matriculado en el ciclo indicado | Se busca el ciclo en su historial | Se muestra `Error: el estudiante no esta matriculado en ese ciclo` |
| 31.4 | Fecha futura | La fecha de la sesión es posterior a hoy | Se invoca `setFecha()` | Se muestra `Error: no se puede registrar la asistencia de una fecha futura` |
| 31.5 | Estado no permitido | El estado no es uno de los cuatro admitidos | Se invoca `setEstado()` | Se muestra la lista de estados válidos y se vuelve a pedir |
| 31.6 | Registro duplicado | Ya existe la asistencia de ese estudiante, ciclo y fecha | Se recorre la colección antes de agregar | Se muestra `Error: ya existe la asistencia de ese estudiante en ese ciclo y fecha` |
| 31.7 | Observación opcional | El operador deja la observación vacía | Se registra la asistencia | La asistencia se registra y la observación no se muestra al listar |
| 31.8 | Cómputo de la asistencia | El estado es `PRESENTE`, `TARDANZA` o `JUSTIFICADO` | Se invoca `cuentaComoAsistio()` | Devuelve verdadero; con `AUSENTE` devuelve falso |

**Clases involucradas:** `Asistencia`, `Estudiante`, `Ciclo`, `AcademiaSanFernando`


**Evidencia:** [`29_asistencia_registrada`](../evidencias/29_asistencia_registrada.png), [`30_asistencia_duplicada`](../evidencias/30_asistencia_duplicada.png)
---

### RF-32 — Registro masivo de asistencia · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 32.1 | Carga masiva | El ciclo tiene treinta matriculados | Se marca a todos como presentes | Se generan treinta registros en una sola operación |
| 32.2 | Excepciones | Dos estudiantes faltaron | Se marcan antes de confirmar | Esos dos quedan como `AUSENTE` y el resto como `PRESENTE` |

---

### RF-33 — Justificación de ausencia · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 33.1 | Justificación aceptada | Se adjunta el documento dentro del plazo | Se procesa | El estado cambia de `AUSENTE` a `JUSTIFICADO` |
| 33.2 | Sin documento | No se adjunta sustento | Se intenta justificar | La ausencia se mantiene |

---

### RF-34 — Notificación al apoderado · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 34.1 | Envío | Se registra una ausencia y el apoderado tiene teléfono | Termina la jornada | Se envía el mensaje y queda registrada la hora |
| 34.2 | Sin teléfono | El apoderado no tiene teléfono registrado | Termina la jornada | Se informa que no se pudo notificar |

---

### RF-35 — Oferta agrupada por categoría · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 35.1 | Agrupación correcta | Hay ciclos de las tres categorías | Se muestra la oferta | Cada ciclo aparece bajo el encabezado de la categoría que le corresponde |
| 35.2 | Reglas visibles | Se muestra la oferta | Se imprime el encabezado | Se explican las reglas de categoría de ciclos regulares y de ciclos intensivos |
| 35.3 | Vacantes y estado | Hay ciclos abiertos y cerrados | Se muestra la oferta | Cada línea indica los matriculados sobre las vacantes y el estado |
| 35.4 | Categoría sin elementos | No hay ciclos de una categoría | Se muestra la oferta | El encabezado aparece sin elementos debajo, sin lanzar excepción |

**Clases involucradas:** `Ciclo`, `AcademiaSanFernando`


**Evidencia:** [`05_ciclos_filtro_premium`](../evidencias/05_ciclos_filtro_premium.png)
---

### RF-36 — Listados, estadísticas y reportes · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 36.1 | Listado polimórfico de personas | Hay estudiantes y docentes en la colección de `Persona` | Se recorre invocando `p.verDatos()` | Cada objeto responde con su propia versión: polimorfismo en tiempo de ejecución |
| 36.2 | Listado polimórfico de ciclos | Hay ciclos regulares y ciclos intensivos | Se recorre la colección de `Ciclo` | El ciclo regular muestra turno, meses y simulacros; el curso, área, semanas y horas |
| 36.3 | Datos comunes reutilizados | Se muestra cualquier ciclo | La clase hija invoca `verDatosGenerales()` | Los datos comunes se imprimen una sola vez, definidos en la clase abstracta |
| 36.4 | Historial de matrículas | Hay matrículas registradas | Se muestra el historial | Cada línea trae código, fecha, estudiante, ciclo, forma de pago y precio final |
| 36.5 | Sin matrículas | No hay matrículas registradas | Se muestra el historial | Se informa `Aun no hay matriculas registradas` y no se calcula el promedio |
| 36.6 | Estadísticas del periodo | Hay matrículas de los dos tipos y las tres categorías | Se acumulan los contadores en un solo recorrido | Se muestra el conteo por tipo, por categoría y por forma de pago, más la matrícula promedio |
| 36.7 | Reporte financiero | Hay matrículas y docentes con bonificación | Se genera el reporte | Se muestran los descuentos, los recargos, el ingreso total, la planilla docente y el ingreso neto |
| 36.8 | Porcentaje de asistencia | El estudiante tiene tres registros y asistió a dos | Se calcula su porcentaje | Devuelve 67 % redondeado con `Math.round()` |
| 36.9 | Alerta de riesgo | El porcentaje de asistencia es menor a 70 | Se genera el reporte | La línea del estudiante muestra `<-- RIESGO DE DESERCION` |
| 36.10 | Totales por estado | Hay registros de los cuatro estados | Se genera el reporte | Se muestra el consolidado de presentes, tardanzas, ausentes y justificados |

**Clases involucradas:** `Persona`, `Estudiante`, `Docente`, `Ciclo`, `Matricula`, `Asistencia`, `AcademiaSanFernando`


**Evidencia:** [`31_reporte_asistencia`](../evidencias/31_reporte_asistencia.png), [`32_reportes_graficos`](../evidencias/32_reportes_graficos.png), [`14_estudiantes_buscar`](../evidencias/14_estudiantes_buscar.png), [`16_docentes_plana`](../evidencias/16_docentes_plana.png)
---

### RF-37 — Tablero de indicadores · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 37.1 | Indicadores visibles | Hay matrículas en el periodo | Se abre el tablero | Se muestran matrículas, ingreso total, recaudado, por cobrar, ocupación, planilla, resultado neto y estudiantes en riesgo |
| 37.2 | Actualización | Se registra, paga o anula una matrícula | La ventana que hizo el cambio refresca las demás | Los indicadores reflejan el cambio sin cerrar el tablero |
| 37.3 | Ocupación | Hay ciclos con vacantes | Se calcula la ocupación | Se muestra el porcentaje de matriculados sobre las vacantes de todos los ciclos |

**Clases involucradas:** `FrmTablero`, `MatriculaController`, `PersonaController`, `AsistenciaController`


**Evidencia:** [`01_inicio`](../evidencias/01_inicio.png), [`32_reportes_graficos`](../evidencias/32_reportes_graficos.png)
---

### RF-38 — Comparación entre periodos · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 38.1 | Variación calculada | Hay datos de dos periodos | Se genera la comparación | Se muestra la diferencia absoluta y porcentual |
| 38.2 | Sin periodo anterior | Es el primer periodo registrado | Se genera la comparación | Se informa que no hay base de comparación |

---

### RF-39 — Persistencia en archivos de texto · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 39.1 | Creación de la carpeta | La carpeta `datos` no existe | Se invoca `guardarLineas()` | La carpeta se crea con `mkdirs()` y se informa su ruta absoluta |
| 39.2 | Escritura de las cuatro colecciones | Hay ciclos, personas, matrículas y asistencias en memoria | Se invoca `guardarTodo()` | Se generan los cuatro archivos y se informa la cantidad guardada en cada uno |
| 39.3 | Formato de la línea | Un ciclo regular se serializa | Se invoca `convertirALinea()` | Se devuelve una línea con los campos separados por punto y coma, encabezada por el discriminador `CICLO` |
| 39.4 | Serialización por polimorfismo | La colección tiene ciclos regulares y ciclos intensivos | Se recorre invocando `convertirALinea()` | Cada objeto arma su propia línea sin que el recorrido pregunte su tipo |
| 39.5 | Reutilización de la clase base | Se serializa cualquier ciclo | La clase hija invoca `datosComunesEnLinea()` | Los campos comunes se arman una sola vez, definidos en la clase abstracta |
| 39.6 | Lectura del archivo | El archivo existe y tiene contenido | Se invoca `leerLineas()` | Se devuelve la lista de líneas no vacías, leídas con `BufferedReader` |
| 39.7 | Archivo inexistente | El archivo todavía no existe | Se invoca `leerLineas()` | Se muestra el aviso y se devuelve una lista vacía, sin lanzar excepción |
| 39.8 | Error de entrada y salida | Ocurre un fallo de lectura o escritura | Se produce la `IOException` | Se captura en el `catch`, se muestra el mensaje y el `finally` cierra el flujo |
| 39.9 | Cierre garantizado | La operación termina con o sin error | Se ejecuta el bloque `finally` | El flujo se cierra y se imprime `[Operacion de lectura finalizada]` o su equivalente de escritura |
| 39.10 | Recuperación de los objetos | Los archivos tienen líneas válidas | Se invocan los métodos de carga | Se vuelven a crear los objetos `CicloRegular`, `CicloIntensivo`, `Estudiante` y `Docente` según el discriminador |
| 39.11 | Vacantes conservadas | Un ciclo tenía tres matriculados al guardar | Se recupera del archivo | Vuelve con `3/30` y su estado original |
| 39.12 | Relaciones reconstruidas | Las matrículas referencian estudiante, tutor y ciclo | Se invoca el método de carga | Se vuelven a enlazar los tres objetos, el historial del estudiante y el acumulado del docente |
| 39.13 | Orden de la carga | Los archivos se leen al iniciar | Se ejecuta la sección 0 | Primero los ciclos, después las personas y al final las matrículas y las asistencias |
| 39.14 | Línea corrupta | Una línea tiene menos campos de los esperados | Se invoca el método de carga | Esa línea se omite con un aviso y la carga continúa con las demás |
| 39.15 | Referencia rota | Una matrícula apunta a un ciclo que ya no existe | Se invoca el método de carga | Esa matrícula se omite con un aviso, sin interrumpir la carga |
| 39.16 | Exportación a CSV | Hay matrículas registradas | Se invoca `exportarReporteMatriculas()` | Se genera `reporte_matriculas.csv` con fila de encabezados y una fila por matrícula |
| 39.17 | Visualización del archivo | Se indica el nombre de un archivo existente | Se invoca `mostrarArchivo()` | Se muestran las líneas numeradas y el tamaño del archivo en bytes |

**Clases involucradas:** `ArchivoUtil`, `AcademiaSanFernando` y el método `convertirALinea()` de todas las entidades


**Evidencia:** [`32_reportes_graficos`](../evidencias/32_reportes_graficos.png), [`log_pruebas_bd.txt`](../evidencias/log_pruebas_bd.txt)
---

### RF-40 — Carga automática al iniciar · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 40.1 | Carga silenciosa | Existen archivos de datos | Se abre la ventana principal | Se recuperan ciclos, personas, matrículas, cuotas y asistencias sin preguntar, y la barra de estado muestra los totales |
| 40.2 | Primera ejecución | No existen archivos de datos | Se abre la ventana principal | Arranca sin error y ofrece cargar los datos de prueba; si se responde que no, las colecciones quedan vacías |

**Clases involucradas:** `VentanaPrincipal`, `AcademiaSanFernando`, `ArchivoUtil`


**Evidencia:** [`01_inicio`](../evidencias/01_inicio.png), [`34_sin_conexion`](../evidencias/34_sin_conexion.png)
---

### RF-41 — Copia de respaldo con fecha · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 41.1 | Nombre con marca temporal | Se solicita el respaldo | Se genera | Se crea `datos/respaldo_aaaa-mm-dd_hh-mm-ss`, que no sobrescribe respaldos anteriores |
| 41.2 | Contenido íntegro | Hay datos en memoria | Se genera el respaldo | Primero se guardan los archivos y luego se copian los cinco `.txt` con la misma cantidad de registros |
| 41.3 | Carpeta inexistente | No existe la carpeta de datos | Se solicita el respaldo | Se informa que no hay nada que respaldar, sin error |

**Clases involucradas:** `ArchivoUtil`, `VentanaPrincipal`


**Evidencia:** [`academia_san_fernando_backup.sql`](../sql/backup/academia_san_fernando_backup.sql)
---

### RF-42 — Migración a base de datos · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 42.1 | Persistencia equivalente | Los datos están en archivos de texto | Se ejecuta la migración | Las mismas entidades quedan en tablas sin pérdida de registros |
| 42.2 | Conexión fallida | La base de datos no está disponible | Se inicia el programa | Se informa el problema sin que el programa termine de forma abrupta |

---

### RF-43 — Interfaz gráfica de escritorio · **Implementado**

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 43.1 | Equivalencia funcional | La consola ofrece quince operaciones | Se usa la interfaz gráfica | Las quince operaciones y las siete nuevas están en ventanas internas que se abren desde el menú |
| 43.2 | Validación en pantalla | Se ingresa un dato inválido | Se confirma el formulario | Se muestran en un mensaje los mismos errores que imprimen los métodos `set`; la ventana no se cierra y conserva lo ingresado |
| 43.3 | Navegación | El usuario elige una opción del menú | Se abre la ventana | Se agrega al escritorio (`JDesktopPane`); si ya estaba abierta, se trae al frente |
| 43.4 | Confirmación | Se va a matricular, anular o salir | Se pulsa el botón | Se pide confirmación; al salir se pregunta si se guardan los cambios |

**Clases involucradas:** `VentanaPrincipal`, `FormularioBase` y las siete ventanas `Frm*`


**Evidencia:** [`01_inicio`](../evidencias/01_inicio.png), [`08_estudiante_validaciones`](../evidencias/08_estudiante_validaciones.png), [`19_confirmar_matricula`](../evidencias/19_confirmar_matricula.png), [`35_salir`](../evidencias/35_salir.png)
---

### RF-44 — Control de acceso · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 44.1 | Acceso válido | El usuario y la contraseña son correctos | Se inicia sesión | Se muestran solo las opciones de su perfil |
| 44.2 | Acceso inválido | La contraseña es incorrecta | Se inicia sesión | Se niega el acceso sin precisar dónde está el error |
| 44.3 | Perfiles diferenciados | El usuario es docente y no administrador | Se inicia sesión | No puede configurar la campaña ni ver el reporte financiero |

---

### RF-45 — Bitácora de operaciones · Pendiente

| # | Criterio | Dado | Cuando | Entonces |
|---|---|---|---|---|
| 45.1 | Registro de la operación | Se concreta una matrícula, una anulación o un cambio de costo | Se completa la operación | Queda registrado el usuario, la fecha, la hora y la operación |
| 45.2 | Bitácora no editable | Un registro ya existe | Se intenta modificarlo | La operación se rechaza |

---

## 5. Trazabilidad de los requerimientos implementados (versión final)

En la versión final el programa se usa solo con la interfaz gráfica (formularios de NetBeans) y los datos viven en MySQL. Cada historia de la plantilla `docs/Plantilla Historias Usuario_.xlsx` tiene cuatro escenarios verificados.

| Requerimiento | Historia | Ventana (formulario NetBeans) | Clases del modelo | Controlador / tabla |
|---|---|---|---|---|
| RF-01 | HU-01 | Ciclos | `Ciclo`, `CicloRegular`, `CicloIntensivo` | `CicloController` · ciclo, ciclo_regular, ciclo_intensivo |
| RF-02 | HU-02 | Ciclos | `Ciclo` | `CicloController` · UNIQUE codigo |
| RF-03, RF-35 | HU-03 | Ciclos (filtros) | `CicloRegular`, `CicloIntensivo` | `CicloController.listarPorCategoria()` |
| RF-04, RF-48 | HU-04 | Ciclos (Modificar / Eliminar) | `Ciclo` | `CicloController.modificarCiclo()`, `eliminarCiclo()` |
| RF-09 | HU-05 | Docentes | `Persona`, `Docente` | `PersonaController` · persona, docente |
| RF-47 | HU-06 | Docentes (Modificar / Eliminar) | `Docente` | `PersonaController.modificarDocente()`, `eliminarDocente()` |
| RF-15 | HU-07, HU-23 | Estudiantes | `Persona`, `Estudiante`, `Apoderado` | `PersonaController` · persona, estudiante, apoderado |
| RF-16 | HU-08 | Estudiantes (Buscar) | `Estudiante` | `PersonaController.buscarPorDocumento()`, `registrarVisita()` |
| RF-46 | HU-09 | Estudiantes (Buscar / Modificar / Eliminar) | `Estudiante` | `PersonaController.listarEstudiantes(texto)`, `eliminarEstudiante()` |
| RF-17, RF-21 | HU-10 | Estudiantes (historial) | `Estudiante`, `Ciclo` | `PersonaController.cargarHistoriales()` |
| RF-22 | HU-11 | Matrícula | `Campana`, `CicloRegular`, `CicloIntensivo`, `Matricula` | `MatriculaController.registrarCampana()` · campana |
| RF-23 | HU-12 | Matrícula (Cotizar) | `Matricula`, `Cuota` | — (no toca la base de datos) |
| RF-24 | HU-13 | Matrícula (Matricular) | `Matricula`, `Cuota` | `MatriculaController.agregarMatricula()` · matricula, cuota |
| RF-25 | HU-14 | Matrícula | `Ciclo`, `Matricula` | `MatriculaController.existeMatricula()` · UNIQUE (estudiante_id, ciclo_id) |
| RF-27 | HU-15 | Pagos y anulaciones | `Matricula`, `Cuota` | `MatriculaController.registrarPagoCuota()` |
| RF-28 | HU-16 | Pagos y anulaciones | `Matricula`, `Cuota` | `MatriculaController.eliminarMatricula()` · ON DELETE CASCADE |
| RF-31 | HU-17 | Asistencia | `Asistencia` | `AsistenciaController.agregarAsistencia()` · asistencia |
| RF-36, RF-50 | HU-18 | Asistencia (reporte / eliminar) | `Asistencia` | `AsistenciaController.reportePorMatricula()`, `eliminarAsistencia()` |
| RF-37, RF-49 | HU-19 | Reportes y gráficos | `Matricula` | `MatriculaController.reportePorCiclo()` (LEFT JOIN, GROUP BY) |
| RF-40, RF-42 | HU-20 | Ventana principal | todas | `Conexion` · scripts `sql/` |
| RF-39 | HU-21 | Archivo > Exportar / Reportes | `Registrable` y sus clases | `ReporteCSV` |
| RF-43 | HU-22 | Toda la interfaz | — | `VentanaPrincipal`, `FormularioBase`, `Frm*` |

Las capturas de cada historia están en `evidencias/README.md` y los casos de prueba de la capa de datos en `evidencias/log_pruebas_bd.txt`.

---

## 6. Documentos relacionados

| Documento | Contenido |
|---|---|
| `docs/Plantilla Historias Usuario_.xlsx` | Las 23 historias de usuario con 94 escenarios y su evidencia |
| `docs/historias-usuario.md` | Las historias de usuario en formato narrativo |
| `docs/restricciones-y-alternativas.md` | Las restricciones del proyecto y las alternativas de solución |
| `docs/objetivos-y-alcance.md` | Los objetivos del proyecto y el alcance de la solución |
| `docs/diagrama_clases.png` / `.drawio` | El diagrama de clases UML del modelo |
| `docs/diagrama_bd.png` | El modelo de la base de datos |
| `docs/ishikawa.png` | El diagrama de Ishikawa del problema |
| `docs/MANUAL_INSTALACION.md` | Instalación de XAMPP, la base de datos, NetBeans y JavaFX; cómo editar las ventanas en la pestaña Design |
| `evidencias/README.md` | Las capturas que prueban cada historia |
