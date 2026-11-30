# Historias de usuario y criterios de aceptación

**Proyecto:** Sistema de gestión de matrícula, pagos y control de asistencia — Academia Preuniversitaria San Fernando  
**Curso:** Técnicas de Programación Orientada a Objetos (SIST1202A) — UPN, 2026-2  
**Versión:** proyecto final (Java 21 + Swing con el diseñador de formularios de NetBeans + MySQL con JDBC)

Este documento es la versión en texto de `docs/Plantilla Historias Usuario_.xlsx`. Cada historia sigue el formato *Como… necesito… con la finalidad de…* (Cohn, 2004) y tiene entre cuatro y seis escenarios con contexto, evento y resultado esperado. La columna **Evidencia** indica la captura de `evidencias/` o el caso de `evidencias/log_pruebas_bd.txt` que lo demuestra.

| Historia | Requerimiento | Título | Responsable |
|---|---|---|---|
| HU-01 | RF-01 | Registrar en la oferta cada ciclo regular o ciclo intensivo con los datos que son propios de su tipo | Rojas Valdivia, Jhann Frank |
| HU-02 | RF-02 | Que el sistema impida registrar dos veces el mismo ciclo, comparando su código | Rojas Valdivia, Jhann Frank |
| HU-03 | RF-03 · RF-35 | Que el sistema clasifique solo cada ciclo en categoría básica, intermedia o premium y le asigne su descuento propio | Cachi Tantaleán, Anderson Alexis |
| HU-04 | RF-04 · RF-48 | Modificar los datos de un ciclo y eliminar los ciclos que se registraron por error | Rojas Valdivia, Jhann Frank |
| HU-05 | RF-09 | Registrar a cada docente con su especialidad, su tarifa por hora, su bonificación y sus horas dictadas | Rojas Valdivia, Jhann Frank |
| HU-06 | RF-47 | Modificar o eliminar a un docente y ver su pago del mes con la bonificación por tutorías | Rojas Valdivia, Jhann Frank |
| HU-07 | RF-15 | Registrar al postulante con su documento, sus datos de contacto, su colegio, la carrera a la que postula y su apoderado | Chuquimango Verástegui, Jhocep Jhanpier |
| HU-08 | RF-16 | Que el sistema reconozca al postulante que ya está registrado y actualice su última visita en lugar de crearlo otra vez | Chuquimango Verástegui, Jhocep Jhanpier |
| HU-09 | RF-46 | Buscar a un estudiante, modificar sus datos y eliminarlo si se registró por error | Chuquimango Verástegui, Jhocep Jhanpier |
| HU-10 | RF-17 · RF-21 | Ver el historial de ciclos de cada estudiante y saber si es nuevo o ya llevó otros ciclos con nosotros | Chuquimango Verástegui, Jhocep Jhanpier |
| HU-11 | RF-22 | Configurar la campaña de descuento vigente y que el sistema aplique además el descuento propio de cada tipo de ciclo | Cachi Tantaleán, Anderson Alexis |
| HU-12 | RF-23 | Cotizar el precio final con todo el desglose y el cronograma a la vista, sin registrar la matrícula | Rodrigo Ortiz, Sumil Arturo |
| HU-13 | RF-24 | Registrar la matrícula al contado o en cuotas, asociada al estudiante, al docente tutor y al ciclo | Rodrigo Ortiz, Sumil Arturo |
| HU-14 | RF-25 | Que el sistema impida matricular a alguien en un ciclo sin vacantes o en el que ya está matriculado | Rodrigo Ortiz, Sumil Arturo |
| HU-15 | RF-27 | Ver el cronograma de cuotas de cada matrícula y registrar el pago de cada una | Rodrigo Ortiz, Sumil Arturo |
| HU-16 | RF-28 | Anular una matrícula hecha por error y que la vacante vuelva al ciclo | Rodrigo Ortiz, Sumil Arturo |
| HU-17 | RF-31 | Registrar la asistencia de cada estudiante a las sesiones de su ciclo, con su estado y una observación | Cachi Tantaleán, Anderson Alexis |
| HU-18 | RF-36 · RF-50 | El porcentaje de asistencia de cada estudiante por ciclo y poder corregir un registro equivocado | Cachi Tantaleán, Anderson Alexis |
| HU-19 | RF-37 · RF-49 | Ver en una sola pantalla los indicadores del periodo y gráficos de matrículas, ingresos y forma de pago | Cachi Tantaleán, Anderson Alexis |
| HU-20 | RF-40 · RF-42 | Que toda la información se guarde en una base de datos MySQL y se recupere sola al abrir el programa | Chuquimango Verástegui, Jhocep Jhanpier |
| HU-21 | RF-39 | Exportar el historial de matrículas a un archivo CSV que se abra en Excel | Chuquimango Verástegui, Jhocep Jhanpier |
| HU-22 | RF-43 | Trabajar con ventanas, menús, tablas y botones en lugar de responder preguntas en la consola | Rojas Valdivia, Jhann Frank |
| HU-23 | RF-15 | Registrar los datos del apoderado de cada estudiante (documento, nombres, apellidos, parentesco, teléfono y correo) en una sección de la ficha del estudiante | Chuquimango Verástegui, Jhocep Jhanpier |

---

## Módulo 1 — Oferta Académica

*Clases Ciclo, CicloRegular y CicloIntensivo · FrmCiclos (.java + .form) · CicloController · tablas ciclo, ciclo_regular y ciclo_intensivo*

### HU-01 (RF-01) — Ventana Ciclos

**Como coordinador de admisión de la academia**, necesito registrar en la oferta cada ciclo regular o ciclo intensivo con los datos que son propios de su tipo, con la finalidad de que todos los asesores ofrezcan lo mismo y con las mismas condiciones.  
Responsable: Rojas Valdivia, Jhann Frank

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Alta de un ciclo regular | En caso que el operador elija el tipo CICLO REGULAR y todos los datos cumplan las validaciones | cuando pulsa Registrar y el controlador guarda la fila en ciclo y en ciclo_regular dentro de una transacción | el sistema confirma el registro, muestra la categoría y el descuento calculados y el ciclo aparece en la tabla | CICLO REGULAR CIC-003 registrado. Categoría: INTERMEDIO   Descuento propio: 8.0%  (03_ciclo_registrado.png) |
| 2 | Alta de un ciclo intensivo | En caso que el operador elija el tipo CICLO INTENSIVO | cuando cambia el combo Tipo y luego pulsa Registrar | el formulario cambia los campos a área, semanas y horas diarias, y el ciclo se guarda en ciclo y en ciclo_intensivo | Registrar ciclo intensivo INT-001 -> aceptado  (log_pruebas_bd.txt, CIC-REG) |
| 3 | Prefijo del código según el tipo | En caso que se registre un ciclo intensivo con un código que empieza con CIC- | cuando setCodigo() compara el prefijo con getPrefijo(), que cada clase hija responde distinto (polimorfismo) | el sistema rechaza el código e indica el formato correcto para ese tipo | Error: el código de un ciclo intensivo debe tener el formato INT-000  (04_ciclo_validaciones.png) |
| 4 | Todas las validaciones en un solo mensaje | En caso que varios datos sean inválidos a la vez | cuando la ventana llama a los setters y recoge los mensajes de error que imprimen | el sistema muestra todos los errores juntos, no registra nada y conserva lo escrito para corregirlo | 7 errores: formato INT-000, nombre, fechas, costo, 45 vacantes por aula, semanas y horas  (04_ciclo_validaciones.png) |

### HU-02 (RF-02) — Ventana Ciclos

**Como coordinador de admisión de la academia**, necesito que el sistema impida registrar dos veces el mismo ciclo, comparando su código, con la finalidad de que la oferta no muestre ciclos repetidos con vacantes distintas.  
Responsable: Rojas Valdivia, Jhann Frank

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Código nuevo aceptado | En caso que el código ingresado no exista en la tabla ciclo | cuando existeCodigo() hace SELECT COUNT(*) con ese código y devuelve 0 | el sistema continúa con el registro | CICLO REGULAR CIC-003 registrado  (03_ciclo_registrado.png) |
| 2 | Código repetido rechazado | En caso que ya exista un ciclo con ese código | cuando agregarCiclo() encuentra el código antes de hacer el INSERT | el sistema muestra el error y no registra el ciclo | Error: el código CIC-001 ya está registrado  (log_pruebas_bd.txt, CIC-DUP) |
| 3 | Respaldo en la base de datos | En caso que alguien intente insertar el código repetido directamente en MySQL | cuando se ejecuta el INSERT sobre la tabla ciclo | MySQL lo rechaza por la restricción UNIQUE de la columna codigo | La base rechaza el duplicado (Duplicate entry 'CIC-001')  (log_pruebas_bd.txt, UQ-CIC) |
| 4 | La oferta no se altera | En caso que se haya rechazado un código duplicado | cuando se vuelve a listar la oferta | el sistema devuelve la misma cantidad de ciclos que antes del intento | listarCiclos() devuelve 5 ciclos  (log_pruebas_bd.txt, CIC-LIS) |

### HU-03 (RF-03 · RF-35) — Ventana Ciclos

**Como directora académica**, necesito que el sistema clasifique solo cada ciclo en categoría básica, intermedia o premium y le asigne su descuento propio, con la finalidad de que el asesor no decida la categoría a ojo y toda la oferta se ordene con el mismo criterio.  
Responsable: Cachi Tantaleán, Anderson Alexis

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Categoría del ciclo regular por costo | En caso que el ciclo sea regular | cuando se invoca calcularCategoria() de CicloRegular | el sistema devuelve BASICO bajo S/ 600, INTERMEDIO hasta S/ 1200 y PREMIUM por encima | CIC-001 PREMIUM · CIC-002 INTERMEDIO  (02_ciclos_detalle.png) |
| 2 | Categoría del ciclo intensivo por carga horaria | En caso que el ciclo intensivo tenga 6 o más horas diarias | cuando se invoca calcularCategoria() de CicloIntensivo | el sistema devuelve PREMIUM sin evaluar el costo | INT-003 PREMIUM  (02_ciclos_detalle.png) |
| 3 | Descuento propio de cada tipo | En caso que el ciclo regular sea VIRTUAL o el intensivo dure 4 semanas o menos | cuando se invoca calcularDescuento(), que cada clase hija sobrescribe | el sistema asigna 8 % al regular virtual y 6 % al intensivo corto; en otro caso 0 % | CIC-003 VIRTUAL: Descuento propio 8.0%  ·  INT-001: 6.0% (MAT-017)  (03_ciclo_registrado.png, log_pruebas_bd.txt) |
| 4 | Filtro por categoría y tipo | En caso que la coordinadora quiera ver solo los ciclos premium | cuando elige PREMIUM en el filtro de categoría | la tabla muestra solo los ciclos de esa categoría | listarPorCategoria("PREMIUM") devuelve CIC-001 e INT-003  (05_ciclos_filtro_premium.png) |

### HU-04 (RF-04 · RF-48) — Ventana Ciclos

**Como coordinador de admisión de la academia**, necesito modificar los datos de un ciclo y eliminar los ciclos que se registraron por error, con la finalidad de corregir la oferta sin perder las matrículas que ya existen.  
Responsable: Rojas Valdivia, Jhann Frank

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Selección en la tabla | En caso que el operador haga clic en un ciclo de la tabla | cuando se dispara el listener de selección de la tabla | el sistema carga sus datos en el formulario y muestra el detalle del ciclo | Formulario en modo "Editando INT-003"  (02_ciclos_detalle.png) |
| 2 | Modificar un ciclo | En caso que se cambie el nombre de un ciclo existente | cuando pulsa Modificar y el controlador ejecuta los UPDATE en ciclo y en su tabla hija | el sistema guarda el cambio y refresca la tabla | Modificar nombre de INT-002 -> aceptado  (log_pruebas_bd.txt, CIC-MOD) |
| 3 | Ciclo con matriculados | En caso que el ciclo tenga matrículas | cuando pulsa Eliminar y eliminarCiclo() cuenta sus matrículas | el sistema no lo elimina e indica que primero hay que anular las matrículas | Error: no se puede eliminar CIC-001 porque tiene 3 matrícula(s); anúlelas primero  (log_pruebas_bd.txt, ELI-CIC) |
| 4 | Ciclo sin matriculados | En caso que el ciclo no tenga matrículas ni asistencias | cuando se confirma la eliminación | el sistema borra el ciclo y su fila de ciclo_regular se borra en cascada | Eliminar CIC-099 -> aceptado; la fila de ciclo_regular se borra en cascada  (log_pruebas_bd.txt, ELI-CI2) |

---

## Módulo 2 — Plana Docente

*Clases Persona y Docente · FrmDocentes (.java + .form) · PersonaController · tablas persona y docente*

### HU-05 (RF-09) — Ventana Docentes

**Como directora académica**, necesito registrar a cada docente con su especialidad, su tarifa por hora, su bonificación y sus horas dictadas, con la finalidad de asignarlo como tutor y armar la planilla del mes sin rehacer la cuenta a mano.  
Responsable: Rojas Valdivia, Jhann Frank

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Registro válido del docente | En caso que el código tenga el formato DOC-000, la tarifa esté entre 15 y 120 soles y la bonificación entre 1 y 5 % | cuando pulsa Registrar y el controlador inserta en persona y en docente dentro de una transacción | el sistema confirma el registro con el pago por horas y el docente queda disponible como tutor | Docente DOC-005 registrado: Milagros Chávez Rabanal / Pago por horas: S/ 960.00  (15_docente_registrado.png) |
| 2 | Tarifa fuera de rango | En caso que la tarifa por hora sea mayor a 120 soles | cuando se invoca setTarifa_hora() | el sistema rechaza el dato y no registra al docente | Error: la tarifa por hora debe estar entre S/ 15 y S/ 120  (log_pruebas_bd.txt, DOC-VAL) |
| 3 | Documento ya registrado | En caso que el documento ya pertenezca a otra persona | cuando agregarDocente() busca el documento en la tabla persona | el sistema no registra al docente e indica a quién pertenece el documento | Error: el documento 41256378 ya está registrado (Rosa Elena Vásquez Mendoza)  (log_pruebas_bd.txt, DOC-DUP) |
| 4 | Filtro por especialidad | En caso que la directora quiera ver solo una especialidad | cuando elige la especialidad en el filtro | la tabla muestra solo los docentes de esa especialidad | listarDocentes("MATEMATICA") devuelve 1  (16_docentes_plana.png) |

### HU-06 (RF-47) — Ventana Docentes

**Como directora académica**, necesito modificar o eliminar a un docente y ver su pago del mes con la bonificación por tutorías, con la finalidad de mantener la plana al día y pagar a cada docente lo que corresponde.  
Responsable: Rojas Valdivia, Jhann Frank

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Modificar un docente | En caso que cambie la tarifa por hora de un docente | cuando lo selecciona en la tabla, cambia el dato y pulsa Modificar | el sistema actualiza persona y docente y refresca la tabla | Modificar tarifa de DOC-002 a S/ 42 -> aceptado  (log_pruebas_bd.txt, DOC-MOD) |
| 2 | Docente que es tutor | En caso que el docente sea tutor de alguna matrícula | cuando pulsa Eliminar y eliminarDocente() cuenta sus tutorías | el sistema no lo elimina para no dejar matrículas sin tutor | Error: no se puede eliminar a DOC-001 porque es tutor de 7 matrícula(s)  (log_pruebas_bd.txt, ELI-DOC) |
| 3 | Sin docente seleccionado | En caso que se pulse Modificar o Eliminar sin elegir una fila | cuando el formulario comprueba la selección de la tabla | el sistema pide seleccionar primero al docente | Error: seleccione en la tabla al docente que desea modificar |
| 4 | Pago del mes | En caso que el docente tenga horas dictadas y matrículas como tutor | cuando se calcula el pago por horas y la bonificación sobre lo que gestionó | la tabla muestra tutorías, pago por horas, bonificación y total; el tablero suma la planilla | Pago por horas S/ 2880.00 · Planilla docente: S/ 8141.70  (16_docentes_plana.png, log_pruebas_bd.txt) |

---

## Módulo 3 — Estudiantes Y Apoderados

*Clases Persona, Estudiante y Apoderado · FrmEstudiantes (.java + .form) · PersonaController · tablas persona, estudiante y apoderado*

### HU-07 (RF-15) — Ventana Estudiantes

**Como asistente de admisión**, necesito registrar al postulante con su documento, sus datos de contacto, su colegio, la carrera a la que postula y su apoderado, con la finalidad de poder matricularlo y de poder ubicar a su familia durante el ciclo.  
Responsable: Chuquimango Verástegui, Jhocep Jhanpier

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Registro válido del estudiante | En caso que todos los datos cumplan las validaciones de Persona y de Estudiante | cuando pulsa Registrar y el controlador inserta en persona y en estudiante dentro de una transacción | el sistema confirma el registro, calcula la edad y acepta nombres con tilde y ñ | Estudiante EST-011 registrado: Andrea Belén Ñontol Céspedes / Edad: 17 años (menor de edad)  (07_estudiante_registrado.png) |
| 2 | Documento con longitud incorrecta | En caso que el tipo sea DNI y el número no tenga 8 dígitos | cuando se invoca setNro_doc(), que antes comprueba el tipo de documento | el sistema rechaza el dato e indica la longitud esperada | Error: el DNI debe tener 8 dígitos  (08_estudiante_validaciones.png) |
| 3 | Menor de edad sin apoderado | En caso que la edad calculada sea menor a 18 y la sección del apoderado esté vacía | cuando setApoderado() evalúa esMenorDeEdad() | el sistema exige los datos del apoderado | Error: el postulante es menor de edad (15 años), registre los datos de su apoderado  (08_estudiante_validaciones.png) |
| 4 | Código ya usado | En caso que el código EST-000 ya pertenezca a otra persona | cuando agregarEstudiante() comprueba el código antes del INSERT | el sistema no registra al estudiante | Error: el código EST-001 ya pertenece a otra persona  (log_pruebas_bd.txt, EST-COD) |

### HU-08 (RF-16) — Ventana Estudiantes

**Como asistente de admisión**, necesito que el sistema reconozca al postulante que ya está registrado y actualice su última visita en lugar de crearlo otra vez, con la finalidad de que un mismo estudiante no aparezca dos veces en el padrón con datos distintos.  
Responsable: Chuquimango Verástegui, Jhocep Jhanpier

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Estudiante que vuelve a la academia | En caso que el documento ya pertenezca a un estudiante | cuando pulsa Buscar o Registrar y buscarPorDocumento() devuelve un Estudiante (downcasting) | el sistema avisa que ya estaba registrado, actualiza su última visita y lo selecciona en la tabla | El estudiante ya está registrado: Diego Armando Huamán Torres (EST-001). Se actualizó su última visita  (09_estudiante_reconocido.png) |
| 2 | El padrón no se duplica | En caso que se intente registrar otra vez el mismo DNI | cuando agregarEstudiante() encuentra el documento | el sistema no inserta una segunda fila | Error: el documento 72345678 ya está registrado (Diego Armando Huamán Torres)  (log_pruebas_bd.txt, EST-DUP) |
| 3 | Documento que pertenece a un docente | En caso que el documento exista pero sea de un docente | cuando buscarPorDocumento() devuelve un objeto Docente (polimorfismo: devuelve Persona) | el sistema informa que el documento es de un docente y no registra nada | Error: el documento 41256378 pertenece a un docente  (log_pruebas_bd.txt, BUS-DOC) |
| 4 | Documento no registrado | En caso que el documento no exista | cuando pulsa Buscar | el sistema indica que puede completar la ficha para registrarlo | El documento … no está registrado. Complete la ficha para registrarlo |

### HU-09 (RF-46) — Ventana Estudiantes

**Como asistente de admisión**, necesito buscar a un estudiante, modificar sus datos y eliminarlo si se registró por error, con la finalidad de mantener el padrón limpio sin tener que borrar todo el formulario.  
Responsable: Chuquimango Verástegui, Jhocep Jhanpier

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Búsqueda en la tabla | En caso que se escriba parte del apellido, nombre, código o DNI | cuando se escribe en el campo Buscar y se ejecuta la consulta con LIKE | la tabla muestra solo los estudiantes que coinciden | Se listan los estudiantes con "Rojas"  (14_estudiantes_buscar.png) |
| 2 | Modificar un estudiante | En caso que cambie el teléfono o la carrera del estudiante | cuando lo selecciona, cambia los datos y pulsa Modificar | el sistema actualiza persona y estudiante y refresca la tabla | Se modificaron los datos de EST-011 - Andrea Belén Ñontol Céspedes  (10_estudiante_modificado.png) |
| 3 | Eliminar con confirmación | En caso que el estudiante no tenga matrículas ni asistencias | cuando pulsa Eliminar y confirma el mensaje | el sistema borra al estudiante de la base de datos y lo quita de la tabla | ¿Eliminar al estudiante EST-011…? → Estudiante EST-011 eliminado.  (11_estudiante_eliminar_confirmar.png, 12_estudiante_eliminado.png) |
| 4 | Estudiante con matrículas | En caso que el estudiante tenga matrículas | cuando eliminarEstudiante() cuenta sus matrículas | el sistema no lo elimina e indica qué hacer primero | Error: no se puede eliminar a EST-001 porque tiene 3 matrícula(s); primero anúlelas en Pagos y anulaciones  (13_estudiante_no_se_elimina.png) |

### HU-10 (RF-17 · RF-21) — Ventana Estudiantes

**Como asistente de admisión**, necesito ver el historial de ciclos de cada estudiante y saber si es nuevo o ya llevó otros ciclos con nosotros, con la finalidad de atender distinto a quien vuelve y de saber qué ya llevó antes de ofrecerle algo.  
Responsable: Chuquimango Verástegui, Jhocep Jhanpier

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Historial del estudiante | En caso que se seleccione un estudiante en la tabla | cuando cargarHistoriales() lee sus matrículas con un JOIN entre matricula y ciclo | el sistema muestra en el detalle todos los ciclos en los que se matriculó | Diego Armando Huamán Torres (EST-001) — RECURRENTE — 3 ciclo(s)  (06_estudiantes_historial.png) |
| 2 | Estudiante recurrente | En caso que el estudiante tenga dos o más matrículas | cuando se invoca calcularTipoEstudiante() | el sistema lo clasifica como RECURRENTE | Historial de EST-001: 3 ciclos y tipo RECURRENTE  (log_pruebas_bd.txt, REP-HIS) |
| 3 | Estudiante nuevo | En caso que el estudiante tenga una sola matrícula o ninguna | cuando se invoca calcularTipoEstudiante() | el sistema lo clasifica como NUEVO | Columna Tipo: NUEVO  (06_estudiantes_historial.png) |
| 4 | Tipo actualizado al matricular | En caso que un estudiante nuevo se matricule en un segundo ciclo | cuando se confirma la matrícula | el mensaje de confirmación ya lo muestra como RECURRENTE | Estudiante: RECURRENTE (2 ciclo(s))  (20_matricula_registrada.png) |

### HU-23 (RF-15) — Ventana Estudiantes (sección Datos del apoderado)

**Como asistente de admisión**, necesito registrar los datos del apoderado de cada estudiante (documento, nombres, apellidos, parentesco, teléfono y correo) en una sección de la ficha del estudiante, con la finalidad de saber a quién llamar si el estudiante falta o tiene cuotas vencidas, y de no volver a escribir los datos del padre o la madre cuando matricula a otro hijo.  
Responsable: Chuquimango Verástegui, Jhocep Jhanpier

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Estudiante registrado con su apoderado | En caso que el estudiante sea menor de edad y se llenen los datos del apoderado | cuando pulsa Registrar y agregarEstudiante() guarda primero al apoderado (persona y apoderado) y luego al estudiante con su apoderado_id, en una sola transacción | el sistema confirma el registro y muestra al apoderado con su parentesco y su teléfono | Apoderado: PADRE: Luis Alberto Ñontol Vargas (976554433)  (07_estudiante_registrado.png) |
| 2 | Apoderado que ya está registrado (hermanos) | En caso que el apoderado ya esté a cargo de otro estudiante | cuando escribe su documento y pulsa Buscar en la sección del apoderado | el sistema llena sus datos, indica qué estudiantes tiene a cargo y al guardar lo reutiliza sin crear otra persona | Apoderado encontrado: MADRE: Marta Torres Gil · Ya es apoderado de: EST-001  (09b_apoderado_encontrado.png; log_pruebas_bd.txt, APO-HER) |
| 3 | Datos del apoderado inválidos | En caso que no se elija el parentesco o el correo no tenga la forma nombre@dominio | cuando se invocan setParentesco() y setCorreo() de Apoderado | el sistema rechaza el dato y muestra el error con el prefijo "Apoderado" | Error: el correo del apoderado no es válido (ejemplo: nombre@gmail.com)  (log_pruebas_bd.txt, APO-PAR y APO-COR) |
| 4 | El apoderado debe ser otra persona | En caso que el documento del apoderado sea el del mismo estudiante o el de un docente | cuando setApoderado() compara los documentos y guardarApoderado() revisa el tipo de persona | el sistema no registra al estudiante y deshace la transacción | Error: el documento del apoderado 41256378 ya pertenece a un docente; el apoderado debe ser otra persona  (log_pruebas_bd.txt, APO-MIS y APO-DOC) |
| 5 | Aviso al apoderado por riesgo de deserción | En caso que la asistencia del estudiante baje de 70 % | cuando se registra su asistencia | el sistema muestra el contacto del apoderado para avisarle | Avise al apoderado — PADRE: Elvis Mendoza Ruiz (932556677)  (29_asistencia_registrada.png) |
| 6 | Apoderado sin estudiantes a cargo | En caso que se elimine al único estudiante de un apoderado | cuando eliminarEstudiante() borra al estudiante | el apoderado también se borra; si tiene otro hijo registrado, se conserva | APO-ELI y APO-HUE correctos  (log_pruebas_bd.txt) |

---

## Módulo 4 — Matrícula Y Pagos

*Clases Matricula, Cuota y Campana · FrmMatricula y FrmPagos (.java + .form) · MatriculaController · tablas matricula, cuota y campana*

### HU-11 (RF-22) — Ventana Matrícula

**Como directora académica**, necesito configurar la campaña de descuento vigente y que el sistema aplique además el descuento propio de cada tipo de ciclo, con la finalidad de que todos los asesores cobren el mismo precio y nadie invente descuentos.  
Responsable: Cachi Tantaleán, Anderson Alexis

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Campaña registrada | En caso que la dirección indique una campaña con un porcentaje entre 0 y 25 | cuando pulsa Aplicar y se inserta en la tabla campana | el sistema la guarda como vigente (la última registrada) y la aplica desde ese momento | Campaña vigente: CYBER MATRÍCULA (12.0%)  (17_campana_aplicada.png) |
| 2 | Descuento fuera de rango | En caso que el porcentaje sea negativo o mayor a 25 | cuando se invoca setDescuento() | el sistema rechaza la campaña | Error: el descuento de la campaña debe estar entre 0 y 25%  (log_pruebas_bd.txt, CAM-VAL) |
| 3 | Descuento del ciclo regular virtual | En caso que el ciclo sea regular y VIRTUAL | cuando Matricula invoca ciclo.calcularDescuento() sin saber de qué tipo es el ciclo | el sistema aplica 8 % adicional, ejecutando la versión de CicloRegular (polimorfismo) | (-) Desc. del ciclo : S/ 78.40 [8.0%]  (18_cotizacion.png) |
| 4 | Descuento del ciclo intensivo corto | En caso que el ciclo intensivo dure 4 semanas o menos | cuando Matricula invoca el mismo método | el sistema aplica 6 %, ejecutando la versión de CicloIntensivo | MAT-017: 450 - 45 - 27 = S/ 378.00  (log_pruebas_bd.txt) |

### HU-12 (RF-23) — Ventana Matrícula

**Como asistente de admisión**, necesito cotizar el precio final con todo el desglose y el cronograma a la vista, sin registrar la matrícula, con la finalidad de que el apoderado vea de dónde sale cada sol antes de decidir.  
Responsable: Rodrigo Ortiz, Sumil Arturo

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Desglose completo del precio | En caso que estén elegidos estudiante, tutor, ciclo y forma de pago | cuando pulsa Cotizar y se invoca calcularPrecioFinal() | el sistema muestra costo base, descuento de campaña, descuento del ciclo, subtotal, recargo y precio final | PRECIO FINAL S/ 838.88 · En 3 cuotas de S/ 279.63  (18_cotizacion.png) |
| 2 | Recargo por fraccionamiento | En caso que la forma de pago sea FRACCIONADO | cuando calcularPorcentajeRecargo() evalúa el número de cuotas | el sistema aplica 4 % en 2 cuotas, 7 % en 3 y 10 % en 4 | MAT-001: 1450 + 10% de recargo = S/ 1595.00 en 4 cuotas  (log_pruebas_bd.txt, MAT-PRE) |
| 3 | Cronograma de la cotización | En caso que se cotice en cuotas | cuando se genera el cronograma | la tabla muestra cada cuota con su monto y vencimiento mensual; la última ajusta los céntimos | Cuotas de S/ 279.63, 279.63 y 279.62  (18_cotizacion.png) |
| 4 | Cotizar no registra | En caso que solo se cotice | cuando termina la cotización | no se inserta nada en la base de datos ni se ocupa la vacante | COTIZACIÓN: no se registró ninguna matrícula  (18_cotizacion.png) |

### HU-13 (RF-24) — Ventana Matrícula

**Como asistente de admisión**, necesito registrar la matrícula al contado o en cuotas, asociada al estudiante, al docente tutor y al ciclo, con la finalidad de que la operación quede documentada y se actualicen solas las vacantes.  
Responsable: Rodrigo Ortiz, Sumil Arturo

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Confirmación previa | En caso que el asistente pulse Matricular | cuando el formulario muestra el precio final | el sistema pide confirmar antes de registrar | ¿Confirmar la matrícula de Brayan Alexis Gálvez Chilón en CIC-002 por S/ 838.88?  (19_confirmar_matricula.png) |
| 2 | Matrícula con sus cuotas | En caso que se confirme | cuando agregarMatricula() inserta la matrícula y sus cuotas con executeBatch() en una sola transacción | el sistema genera el código, guarda las cuotas y descuenta la vacante | Matrícula MAT-021 registrada con 3 cuota(s). CIC-002 tiene ahora 116 vacante(s)  (20_matricula_registrada.png) |
| 3 | Código correlativo | En caso que se registren varias matrículas | cuando se genera el código con el número más alto que existe | el sistema asigna MAT-001, MAT-002… sin repetir | MAT-001 a MAT-020; la siguiente es MAT-021  (log_pruebas_bd.txt) |
| 4 | El precio queda fijado | En caso que después se registre otra campaña | cuando se consulta una matrícula antigua | conserva el nombre y el porcentaje de la campaña con que se hizo, porque la matrícula los copia al registrarse | MAT-001;…;SIN CAMPANA;0.0;1595.0 aunque la vigente es CAMPAÑA ESCOLAR  (log_pruebas_bd.txt, CSV-EXP) |

### HU-14 (RF-25) — Ventana Matrícula

**Como coordinador de admisión de la academia**, necesito que el sistema impida matricular a alguien en un ciclo sin vacantes o en el que ya está matriculado, con la finalidad de no comprometer más sitios de los que hay en el aula ni cobrar dos veces lo mismo.  
Responsable: Rodrigo Ortiz, Sumil Arturo

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Matrícula duplicada | En caso que el estudiante ya esté matriculado en ese ciclo | cuando agregarMatricula() llama a existeMatricula() | el sistema rechaza la matrícula | Brayan Alexis Gálvez Chilón ya está matriculado en CIC-002  (21_matricula_duplicada.png) |
| 2 | Ciclo sin vacantes | En caso que el ciclo esté lleno | cuando se compara matriculados con vacantes | el sistema no matricula e indica que el ciclo está CERRADO | Sin vacantes, el ciclo INT-003 ya está CERRADO (10/10)  (22_sin_vacantes.png) |
| 3 | El ciclo se cierra solo | En caso que se ocupe la última vacante | cuando setMatriculados() recalcula el estado | el ciclo pasa de ABIERTO a CERRADO | INT-003 con 10/10 matriculados queda CERRADO  (log_pruebas_bd.txt, MAT-LLE) |
| 4 | Respaldo en la base de datos | En caso que se intente insertar el mismo par estudiante–ciclo en MySQL | cuando se ejecuta el INSERT | MySQL lo rechaza por la restricción UNIQUE (estudiante_id, ciclo_id) | La base rechaza el duplicado  (log_pruebas_bd.txt, UQ-MAT) |

### HU-15 (RF-27) — Ventana Pagos y anulaciones

**Como asistente de admisión**, necesito ver el cronograma de cuotas de cada matrícula y registrar el pago de cada una, con la finalidad de saber cuánto pagó cada estudiante, cuánto le falta y qué cuotas están vencidas.  
Responsable: Rodrigo Ortiz, Sumil Arturo

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Cronograma con su estado | En caso que se elija una matrícula | cuando se leen sus cuotas de la tabla cuota | la tabla muestra cada cuota como PAGADA, PENDIENTE o VENCIDA, y el saldo | Cronograma y saldo de MAT-006  (23_pagos_cronograma.png) |
| 2 | Pago de una cuota | En caso que la cuota esté pendiente | cuando la selecciona y pulsa Pagar; se hace el UPDATE con la fecha de pago | el sistema la marca como pagada y muestra el nuevo saldo | Cuota 3 de MAT-006 pagada. Saldo pendiente: S/ 220.99  (24_pago_registrado.png) |
| 3 | Cuota ya pagada | En caso que se intente pagar otra vez la misma cuota | cuando registrarPagoCuota() encuentra que ya está pagada | el sistema rechaza el pago e indica la fecha | Error: la cuota 3 ya fue pagada el 2026-11-24  (25_pago_duplicado.png) |
| 4 | Cuota inexistente | En caso que la matrícula no tenga esa cuota | cuando buscarCuota() devuelve null | el sistema rechaza el pago | Error: la matrícula MAT-002 no tiene la cuota 5  (log_pruebas_bd.txt, PAG-NOE) |

### HU-16 (RF-28) — Ventana Pagos y anulaciones

**Como coordinador de admisión de la academia**, necesito anular una matrícula hecha por error y que la vacante vuelva al ciclo, con la finalidad de no perder cupos ni dejar cuotas por cobrar de una matrícula que no va.  
Responsable: Rodrigo Ortiz, Sumil Arturo

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Matrícula con pagos | En caso que la matrícula ya tenga cuotas pagadas | cuando eliminarMatricula() cuenta las cuotas pagadas | el sistema rechaza la anulación | Error: no se puede anular MAT-006 porque ya tiene 3 cuota(s) pagada(s)  (26_anular_con_pagos.png) |
| 2 | Confirmación | En caso que la matrícula no tenga pagos | cuando pulsa Anular | el sistema pide confirmar e informa qué pasará con la vacante y las cuotas | ¿Anular la matrícula MAT-021…? La vacante vuelve a CIC-002 y sus 3 cuota(s) se eliminan  (27_confirmar_anulacion.png) |
| 3 | Las cuotas se borran con la matrícula | En caso que se confirme | cuando se borra la matrícula y MySQL aplica ON DELETE CASCADE en cuota (composición) | el sistema borra la matrícula y sus cuotas | Anular MAT-021 sin pagos: sus 3 cuotas se borran en cascada (37 -> 34)  (log_pruebas_bd.txt, ANU-OK) |
| 4 | La vacante vuelve | En caso que la anulación termine bien | cuando se refrescan las ventanas | el ciclo recupera la vacante | Matrícula MAT-021 anulada. CIC-002 tiene ahora 117 vacante(s) libre(s)  (28_anulacion_ok.png) |

---

## Módulo 5 — Control De Asistencia

*Clase Asistencia · FrmAsistencia (.java + .form) · AsistenciaController · tabla asistencia*

### HU-17 (RF-31) — Ventana Asistencia

**Como auxiliar de aula**, necesito registrar la asistencia de cada estudiante a las sesiones de su ciclo, con su estado y una observación, con la finalidad de llevar el control diario sin las hojas sueltas que se extravían.  
Responsable: Cachi Tantaleán, Anderson Alexis

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Registro y alerta de riesgo | En caso que el estudiante esté matriculado en el ciclo | cuando pulsa Registrar asistencia | el sistema guarda el registro y muestra el porcentaje; bajo 70 % avisa riesgo de deserción | Asistencia ASI-0067 registrada… Asistencia en INT-001: 41% (RIESGO DE DESERCIÓN)  (29_asistencia_registrada.png) |
| 2 | Asistencia repetida | En caso que ya exista el registro de ese día | cuando existeRegistro() lo encuentra | el sistema no lo registra otra vez | Error: ya se registró la asistencia de EST-007 en INT-001 el 2026-11-24  (30_asistencia_duplicada.png) |
| 3 | Estudiante no matriculado | En caso que el estudiante no esté matriculado en ese ciclo | cuando agregarAsistencia() lo comprueba | el sistema rechaza el registro | Error: EST-009 no está matriculado en INT-001  (log_pruebas_bd.txt, ASI-NOM) |
| 4 | Fecha futura | En caso que la fecha de la sesión sea posterior a hoy | cuando se invoca setFecha() | el sistema rechaza la fecha | Error: no se puede registrar la asistencia de una fecha futura  (log_pruebas_bd.txt, ASI-FUT) |

### HU-18 (RF-36 · RF-50) — Ventana Asistencia

**Como directora académica**, necesito el porcentaje de asistencia de cada estudiante por ciclo y poder corregir un registro equivocado, con la finalidad de saber a tiempo qué estudiantes están en riesgo de dejar la academia.  
Responsable: Cachi Tantaleán, Anderson Alexis

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Reporte por estudiante y ciclo | En caso que haya asistencias registradas | cuando se ejecuta la consulta con GROUP BY | la tabla muestra asistió, sesiones, porcentaje y alerta | Reporte de asistencia  (31_reporte_asistencia.png) |
| 2 | Porcentaje con tardanzas y justificadas | En caso que el estudiante tenga tardanzas o faltas justificadas | cuando calcularPorcentaje() cuenta las sesiones distintas de AUSENTE | el sistema las considera como asistencia | porcentaje = 44%  (log_pruebas_bd.txt, ASI-POR) |
| 3 | Conteo de estudiantes en riesgo | En caso que algún estudiante tenga menos de 70 % | cuando se invoca contarEnRiesgo() | el tablero muestra cuántos estudiantes están en riesgo | contarEnRiesgo() = 1  ·  En riesgo: 1 estud.  (32_reportes_graficos.png) |
| 4 | Eliminar un registro equivocado | En caso que se haya registrado mal una asistencia | cuando la selecciona, pulsa Eliminar registro seleccionado y confirma | el sistema la borra de la base de datos | Eliminar la asistencia ASI-0048: 66 -> 65 registros  (log_pruebas_bd.txt, ASI-ELI) |

---

## Módulo 6 — Reportes, Persistencia E Interfaz

*VentanaPrincipal y FrmReportes (.java + .form), Conexion, ReporteCSV e interfaz Registrable*

### HU-19 (RF-37 · RF-49) — Ventana Reportes y gráficos

**Como directora académica**, necesito ver en una sola pantalla los indicadores del periodo y gráficos de matrículas, ingresos y forma de pago, con la finalidad de decidir a tiempo si abro otro ciclo o refuerzo la campaña.  
Responsable: Cachi Tantaleán, Anderson Alexis

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Indicadores del periodo | En caso que haya matrículas registradas | cuando se abre Reportes y gráficos | el sistema muestra matrículas, ingreso total, recaudado, por cobrar, ocupación, planilla, resultado neto y estudiantes en riesgo | 20 matrículas · S/ 18885.32 · Recaudado S/ 15985.01  (32_reportes_graficos.png) |
| 2 | Gráficos de barras por ciclo | En caso que existan ciclos con o sin matrículas | cuando reportePorCiclo() ejecuta LEFT JOIN y GROUP BY | el sistema dibuja matrículas y vacantes por ciclo, e ingresos por ciclo (BarChart) | Matrículas y vacantes por ciclo · Ingresos por ciclo  (32_reportes_graficos.png) |
| 3 | Gráfico circular | En caso que haya matrículas al contado y fraccionadas | cuando contarPorFormaPago() cuenta cada forma | el sistema dibuja el PieChart de forma de pago | Contado (11) · Fraccionado (9)  (32_reportes_graficos.png) |
| 4 | Las cuentas cuadran | En caso que haya cuotas pagadas y pendientes | cuando se suman los montos | el ingreso total es igual a lo recaudado más lo que falta cobrar | Ingreso total = recaudado + por cobrar  (log_pruebas_bd.txt, REP-SUM) |

### HU-20 (RF-40 · RF-42) — Base de datos MySQL

**Como asistente de sistemas de la academia**, necesito que toda la información se guarde en una base de datos MySQL y se recupere sola al abrir el programa, con la finalidad de que el trabajo del día no se pierda al cerrar la aplicación y varios equipos vean los mismos datos.  
Responsable: Chuquimango Verástegui, Jhocep Jhanpier

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Guardado inmediato | En caso que se registre, modifique o elimine cualquier dato | cuando el controlador ejecuta el INSERT, UPDATE o DELETE con PreparedStatement | el cambio queda en MySQL sin un paso de "guardar" | Al salir: "Todos los cambios ya están guardados en la base de datos"  (35_salir.png) |
| 2 | Datos al iniciar | En caso que la base de datos tenga información | cuando se abre el programa y la ventana principal consulta los totales | el sistema muestra los datos guardados sin cargar archivos | Inicio: 10 estudiantes, 4 docentes, 5 ciclos, 20 matrículas  (01_inicio.png) |
| 3 | MySQL apagado | En caso que XAMPP no tenga MySQL iniciado | cuando probarConexion() no logra conectar | el sistema muestra los pasos para solucionarlo en lugar de cerrarse con un error | No se pudo conectar a la base de datos academia_san_fernando. 1. Abra XAMPP y presione Start en MySQL…  (34_sin_conexion.png) |
| 4 | Scripts y respaldo | En caso que se instale el sistema en otro equipo | cuando se importan los scripts 01 y 02 o el backup en phpMyAdmin | la base queda creada con sus 11 tablas y los datos de prueba | 11 tablas · 10 estudiantes · 7 apoderados · 20 matrículas · 66 asistencias  (log_pruebas_bd.txt) |

### HU-21 (RF-39) — Menú Archivo / Reportes

**Como asistente de sistemas de la academia**, necesito exportar el historial de matrículas a un archivo CSV que se abra en Excel, con la finalidad de entregar el reporte a la dirección o trabajarlo fuera del sistema.  
Responsable: Chuquimango Verástegui, Jhocep Jhanpier

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Exportar matrículas | En caso que haya matrículas registradas | cuando se elige Archivo > Exportar matrículas a CSV o el botón Exportar CSV y se elige dónde guardar | el sistema escribe el encabezado y una línea por matrícula | 20 líneas + encabezado  (log_pruebas_bd.txt, CSV-EXP) |
| 2 | Tildes en Excel | En caso que los nombres tengan tildes o ñ | cuando se escribe el archivo con UTF-8 y BOM | Excel muestra bien Huamán, Ñontol o Gálvez | MAT-001;2026-04-06;EST-001;Huamán Torres, Diego Armando;…  (log_pruebas_bd.txt) |
| 3 | Polimorfismo por interfaz | En caso que se exporte una lista de otra clase | cuando ReporteCSV recibe una lista de Registrable y pide convertirALinea() a cada objeto | el mismo método sirve para matrículas, estudiantes o ciclos | ReporteCSV exporta también una lista de Estudiante: 10 líneas  (log_pruebas_bd.txt, CSV-POL) |
| 4 | Cancelar | En caso que el usuario cierre la ventana de guardar | cuando showSaveDialog() devuelve null | el sistema no escribe nada y no muestra error | No se crea ningún archivo |

### HU-22 (RF-43) — Interfaz gráfica (formularios NetBeans)

**Como asistente de admisión**, necesito trabajar con ventanas, menús, tablas y botones en lugar de responder preguntas en la consola, con la finalidad de atender más rápido, con el apoderado delante, y equivocarme menos.  
Responsable: Rojas Valdivia, Jhann Frank

| # | Criterio | Contexto | Evento | Resultado esperado | Evidencia |
|---|---|---|---|---|---|
| 1 | Navegación por menú y ventanas internas | En caso que se abra el programa | cuando se elige una opción del menú o un botón de Inicio | el sistema abre el módulo como ventana interna (JInternalFrame) dentro del JDesktopPane | Archivo · Datos básicos · Procesos · Reportes · Ayuda  (01_inicio.png) |
| 2 | Formularios diseñados con el diseñador de NetBeans | En caso que se quiera cambiar el diseño de una ventana | cuando se abre el Frm*.java en la pestaña Design y se arrastran componentes desde la paleta | NetBeans regenera initComponents() desde el .form; la lógica no cambia: cada botón llama a su método desde btnXxxActionPerformed | Capturas 01 a 35 |
| 3 | Confirmación antes de operaciones importantes | En caso que se vaya a matricular, anular, eliminar o salir | cuando se pulsa el botón | el sistema pide confirmación con JOptionPane | ¿Desea salir del sistema?  (19, 27, 11 y 35_salir.png) |
| 4 | Ayuda e identificación | En caso que se elija Ayuda > Acerca de | cuando se ejecuta acercaDe() | el sistema muestra el curso, la tecnología y los integrantes | Java 21 + Swing (formularios de NetBeans) + JavaFX (gráficos) + MySQL con JDBC  (33_acerca_de.png) |

---

## Reparto de historias

| Integrante | Usuario de GitHub | Historias | Clases y vistas a su cargo |
|---|---|---|---|
| Cachi Tantaleán Anderson Alexis | Anderson-Cachi | HU-03, HU-11, HU-17, HU-18, HU-19 | CicloRegular.java, CicloIntensivo.java, Asistencia.java, Campana.java, AsistenciaController.java, FrmAsistencia (.java y .form), FrmReportes (.java y .form) |
| Chuquimango Verástegui Jhocep Jhanpier | JhocepGab | HU-07, HU-08, HU-09, HU-10, HU-20, HU-21, HU-23 | Persona.java, Estudiante.java, Apoderado.java, Registrable.java, PersonaController.java, Conexion.java, ReporteCSV.java, FrmEstudiantes (.java y .form), sql/ |
| Rodrigo Ortiz Sumil Arturo | init57 | HU-12, HU-13, HU-14, HU-15, HU-16 | Matricula.java, Cuota.java, MatriculaController.java, FrmMatricula (.java y .form), FrmPagos (.java y .form) |
| Rojas Valdivia Jhann Frank | Jhann-999 | HU-01, HU-02, HU-04, HU-05, HU-06, HU-22 | Ciclo.java, Docente.java, CicloController.java, FrmCiclos (.java y .form), FrmDocentes (.java y .form), VentanaPrincipal (.java y .form), FormularioBase.java |

Referencia: Cohn, M. (2004). *User stories applied: For agile software development*. Addison-Wesley.
