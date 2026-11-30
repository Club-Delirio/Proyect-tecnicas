# Evidencias de funcionamiento

Capturas del sistema (ventanas Swing hechas con el diseñador de formularios de NetBeans; gráficos con JavaFX) conectado a la base de datos `academia_san_fernando`.
Se tomaron recorriendo el programa con los datos del script `sql/02_datos_iniciales.sql`.

Los archivos `log_pruebas_bd.txt` y `log_interfaz.txt` son el registro de las pruebas:
el primero muestra los 107 casos de prueba de la capa de datos (controladores + JDBC) y el
segundo los mensajes que muestra la interfaz en cada captura. Los números HU-xx son los
de la plantilla de historias de usuario (`docs/Plantilla Historias Usuario_.xlsx`).
La sección 3b prueba la clase `Apoderado` y su asociación con `Estudiante`.

## Inicio y ciclos (HU-01 a HU-04, HU-22)

| Captura | Qué se prueba |
|---|---|
| `01_inicio.png` | Ventana principal (JFrame con JDesktopPane): menú, ventana interna de inicio con totales leídos de la base de datos y botones de cada módulo. |
| `02_ciclos_detalle.png` | Al seleccionar un ciclo de la tabla se cargan sus datos en el formulario y se muestra el detalle polimórfico (`verDatos()`). |
| `03_ciclo_registrado.png` | Registro de un ciclo regular `CIC-003` (INSERT en `ciclo` + `ciclo_regular` dentro de una transacción). |
| `04_ciclo_validaciones.png` | Validaciones de los setters: formato `INT-000`, fechas, costo, vacantes por aula, semanas y horas. |
| `05_ciclos_filtro_premium.png` | Filtro por tipo y categoría (ciclos intensivos PREMIUM). |

## Estudiantes (HU-07 a HU-10)

| Captura | Qué se prueba |
|---|---|
| `06_estudiantes_historial.png` | Historial del estudiante: ciclos en los que se matriculó (JOIN matrícula + ciclo). |
| `07_estudiante_registrado.png` | Registro de un estudiante menor de edad con tildes y ñ y la sección **Datos del apoderado** llena (padre, teléfono y correo); se calcula la edad y el apoderado se guarda en la misma transacción (HU-07, HU-23). |
| `08_estudiante_validaciones.png` | Validaciones: DNI, código `EST-000`, nombres solo letras, teléfono, colegio y apoderado obligatorio para menores (la sección del apoderado vacía con 15 años). |
| `09_estudiante_reconocido.png` | Si el DNI ya existe no se duplica: se reconoce al estudiante y se actualiza su última visita. |
| `09b_apoderado_encontrado.png` | **Buscar** en la sección del apoderado: la madre de EST-001 ya está registrada; se llenan sus datos y se indica qué estudiantes tiene a cargo, para reutilizarla con un hermano (HU-23). |
| `10_estudiante_modificado.png` | Botón **Modificar** (UPDATE en `persona` y `estudiante`). |
| `11_estudiante_eliminar_confirmar.png` | Botón **Eliminar**: pide confirmación antes de borrar. |
| `12_estudiante_eliminado.png` | El estudiante se borra de la base de datos (DELETE). |
| `13_estudiante_no_se_elimina.png` | No se elimina a un estudiante que tiene matrículas (integridad referencial). |
| `14_estudiantes_buscar.png` | Búsqueda por apellido, nombre, código o DNI (LIKE). |

## Docentes (HU-05, HU-06)

| Captura | Qué se prueba |
|---|---|
| `15_docente_registrado.png` | Registro de un docente y cálculo del pago por horas. |
| `16_docentes_plana.png` | Plana docente con tutorías, pago por horas y bonificación. |

## Matrícula (HU-11 a HU-14)

| Captura | Qué se prueba |
|---|---|
| `17_campana_aplicada.png` | Registro de la campaña de descuento vigente. |
| `18_cotizacion.png` | Cotización: descuento de campaña, descuento propio del ciclo, recargo por fraccionado y cronograma. |
| `19_confirmar_matricula.png` | Confirmación antes de matricular. |
| `20_matricula_registrada.png` | Matrícula registrada con sus cuotas (transacción + `executeBatch`); se descuenta la vacante. |
| `21_matricula_duplicada.png` | No se permite matricular dos veces al mismo estudiante en el mismo ciclo. |
| `22_sin_vacantes.png` | No se matricula en un ciclo CERRADO. |

## Pagos y anulaciones (HU-15, HU-16)

| Captura | Qué se prueba |
|---|---|
| `23_pagos_cronograma.png` | Cronograma de cuotas de una matrícula con su estado (pagada, pendiente, vencida). |
| `24_pago_registrado.png` | Pago de una cuota y saldo pendiente. |
| `25_pago_duplicado.png` | Una cuota ya pagada no se vuelve a pagar. |
| `26_anular_con_pagos.png` | No se anula una matrícula con cuotas pagadas. |
| `27_confirmar_anulacion.png` | Confirmación de la anulación. |
| `28_anulacion_ok.png` | Matrícula anulada: sus cuotas se borran en cascada (composición) y la vacante vuelve al ciclo. |

## Asistencia (HU-17, HU-18)

| Captura | Qué se prueba |
|---|---|
| `29_asistencia_registrada.png` | Registro de asistencia y alerta de riesgo de deserción (menos de 70 %) con el contacto del apoderado para avisarle (HU-17, HU-23). |
| `30_asistencia_duplicada.png` | No se registra dos veces la asistencia del mismo día. |
| `31_reporte_asistencia.png` | Reporte de asistencia por estudiante y ciclo. |

## Reportes, persistencia e interfaz (HU-19 a HU-22)

| Captura | Qué se prueba |
|---|---|
| `32_reportes_graficos.png` | Tablero con ocho indicadores, gráficos de barras (matrículas y vacantes por ciclo, ingresos por ciclo), gráfico circular (forma de pago) e historial de matrículas con botón **Exportar CSV**. |
| `33_acerca_de.png` | Ventana "Acerca de" con los integrantes. |
| `34_sin_conexion.png` | Mensaje cuando MySQL de XAMPP está apagado, con los pasos para solucionarlo. |
| `35_salir.png` | Confirmación al salir del sistema. |
