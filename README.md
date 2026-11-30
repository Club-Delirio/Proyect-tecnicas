# Academia Preuniversitaria San Fernando — matrícula, pagos y control de asistencia

Proyecto final del curso **Técnicas de Programación Orientada a Objetos** (SIST1202A), Ingeniería de Sistemas Computacionales, Universidad Privada del Norte, periodo 2026-2. Docente: Ing. Manuel Torrel Villanueva.

Sistema de escritorio en **Java 21** con interfaz **Swing** hecha con el **diseñador de formularios de NetBeans** (cada ventana es un *JFrame Form* o *JInternalFrame Form* que se edita arrastrando componentes desde la paleta, pestaña **Design**), gráficos y sonidos con **JavaFX**, y base de datos **MySQL** (XAMPP, administrada con phpMyAdmin) a la que se accede con **JDBC**. Centraliza la oferta de ciclos, el padrón de estudiantes y docentes, la matrícula con su cronograma de cuotas, los pagos y el control de asistencia.

## Integrantes

| Apellidos y nombres | Usuario de GitHub | Participación |
|---|---|---|
| Cachi Tantaleán, Anderson Alexis | Anderson-Cachi | 100 % |
| Chuquimango Verástegui, Jhocep Jhanpier | JhocepGab | 100 % |
| Rodrigo Ortiz, Sumil Arturo | init57 | 100 % |
| Rojas Valdivia, Jhann Frank | Jhann-999 | 100 % |

## Inicio rápido

1. En XAMPP pulse **Start** en MySQL.
2. Ejecute `sql/01_crear_base_datos.sql` y luego `sql/02_datos_iniciales.sql` (phpMyAdmin › Importar, o `mysql -u root < archivo.sql`).
3. Abra la carpeta en Apache NetBeans (**File › Open Project**), cree la librería **JavaFx24** con los .jar de su JavaFX SDK 21 y ponga en **Properties › Run › VM Options** la ruta de **su** SDK:
   `--module-path "C:\javafx-sdk-21.0.13.1\lib" --add-modules javafx.controls,javafx.media,javafx.swing -Dstdout.encoding=UTF-8`
4. **Run Project** (F6).

Los pasos completos, cómo editar las ventanas en la pestaña **Design** de NetBeans, la solución de errores frecuentes y un **manual breve de usuario** (cómo se usa cada módulo) están en **[docs/MANUAL_INSTALACION.md](docs/MANUAL_INSTALACION.md)**.

## Qué hace el sistema

| Menú | Ventana (formulario NetBeans) | Operaciones |
|---|---|---|
| Datos básicos | `FrmCiclos` | Registrar, modificar y eliminar ciclos regulares (`CIC-000`) e intensivos (`INT-000`); categoría y descuento automáticos; filtros por tipo y categoría |
| Datos básicos | `FrmEstudiantes` | Registrar, buscar, modificar y eliminar; sección **Datos del apoderado** (obligatoria para menores de 18; se reutiliza entre hermanos); reconoce al estudiante que vuelve; historial y tipo NUEVO / RECURRENTE |
| Datos básicos | `FrmDocentes` | Registrar, modificar y eliminar; pago por horas, bonificación por tutorías y planilla |
| Procesos | `FrmMatricula` | Campaña vigente, cotización con desglose y cronograma, matrícula con sus cuotas en una transacción |
| Procesos | `FrmPagos` | Cronograma (pagada, pendiente, vencida), pago de cuotas y anulación de matrículas sin pagos |
| Procesos | `FrmAsistencia` | Registro con cuatro estados, eliminación, porcentaje y alerta de riesgo de deserción |
| Reportes | `FrmReportes` | Ocho indicadores, gráficos de barras y circular, historial y exportación a CSV |
| Archivo | `VentanaPrincipal` / `FrmInicio` | Inicio con totales y accesos, exportar matrículas a CSV, salir |

Los datos se guardan al instante en MySQL; no hay un botón de guardar.

## Estructura del repositorio

| Carpeta / archivo | Contenido |
|---|---|
| `src/academia/` | **Un solo paquete** `academia` con todo el programa (en NetBeans: *Source Packages › academia*) |
| · clase principal | `AcademiaSanFernando` (`main`): comprueba la conexión y abre la ventana principal |
| · modelo | `Registrable` (interfaz), `Persona` y `Ciclo` (abstractas), `Estudiante`, `Docente`, `Apoderado`, `CicloRegular`, `CicloIntensivo`, `Matricula`, `Cuota`, `Asistencia`, `Campana` |
| · acceso a datos | `Conexion` (JDBC con MySQL) y `PersonaController`, `CicloController`, `MatriculaController`, `AsistenciaController` (CRUD con `PreparedStatement` y transacciones) |
| · interfaz | `VentanaPrincipal` (JFrame con menú y `JDesktopPane`) y las ventanas internas `FrmInicio`, `FrmCiclos`, `FrmEstudiantes`, `FrmDocentes`, `FrmMatricula`, `FrmPagos`, `FrmAsistencia`, `FrmReportes`. Cada una tiene su `.java` y su `.form` (el diseño que NetBeans abre en la pestaña **Design**). Además, la interfaz `Refrescable` y la clase de ayuda `FormularioBase` (lectura y validación de campos, tablas y mensajes) |
| · utilidades y recursos | `Sonido`, `ReporteCSV`, el logo, las imágenes de los tipos de ciclo y los sonidos `.wav` |
| `sql/` | `01_crear_base_datos.sql`, `02_datos_iniciales.sql`, `03_consultas_reportes.sql`, `backup/academia_san_fernando_backup.sql` |
| `lib/` | Driver JDBC de MySQL: `mysql-connector-j-9.5.0.jar` |
| `docs/` | Plantilla de historias de usuario, requerimientos, objetivos, restricciones, diagramas (clases, base de datos, Ishikawa), manual de instalación y entregas anteriores |
| `evidencias/` | 36 capturas del sistema y los registros de las pruebas (índice en `evidencias/README.md`) |
| `build.xml`, `nbproject/` | Proyecto de Apache NetBeans (Ant) |

## Base de datos

Base `academia_san_fernando` con 11 tablas (diagrama en `docs/diagrama_bd.png`). Cada jerarquía de herencia del modelo se guarda con una tabla para la clase padre y una para cada hija, que usa como llave primaria la llave del padre:

| Clases | Tablas |
|---|---|
| `Persona` → `Estudiante`, `Docente`, `Apoderado` | `persona`, `estudiante`, `docente`, `apoderado` |
| `Estudiante` → `Apoderado` (asociación) | `estudiante.apoderado_id` (NULL si es mayor de edad sin apoderado) |
| `Ciclo` → `CicloRegular`, `CicloIntensivo` | `ciclo`, `ciclo_regular`, `ciclo_intensivo` |
| `Matricula` ◆— `Cuota` (composición) | `matricula`, `cuota` (`ON DELETE CASCADE`) |
| `Asistencia`, `Campana` | `asistencia`, `campana` |

La integridad la protegen las llaves foráneas (no se borra un estudiante, docente o ciclo con matrículas), las restricciones `UNIQUE` (código de ciclo, documento, un estudiante una vez por ciclo, una asistencia por día) y las `CHECK` (costos, tarifas, estados).

## Diseño orientado a objetos

| Concepto | Dónde está |
|---|---|
| Clases abstractas | `Persona`, `Ciclo` |
| Herencia | `Estudiante`, `Docente`, `Apoderado` ← `Persona`; `CicloRegular`, `CicloIntensivo` ← `Ciclo`; las 8 ventanas `Frm*` ← `JInternalFrame` |
| Interfaz | `Registrable`, implementada por `Persona`, `Ciclo`, `Matricula` y `Asistencia`; `Refrescable`, implementada por las ventanas `Frm*` |
| Polimorfismo | `calcularCategoria()`, `calcularDescuento()`, `getPrefijo()`, `verDatos()`; `buscarPorDocumento()` devuelve un `Estudiante`, un `Docente` o un `Apoderado` como `Persona`; `Matricula` calcula el precio sin preguntar el tipo de ciclo; `refrescar()` de cada ventana |
| Encapsulamiento | Atributos privados o protegidos con validación en los `set` |
| Sobrecarga | `listarCiclos()`, `listarMatriculas()`, `registrarPagoCuota()`, `calcularPorcentaje()` |
| Asociación | `Estudiante` → `Apoderado` (0..1; un apoderado puede tener a cargo a varios hermanos); `Matricula` → `Estudiante`, `Docente` (tutor), `Ciclo`; `Asistencia` → `Estudiante`, `Ciclo` |
| Agregación | `Estudiante` ◇— `Ciclo` (historial de matrículas) |
| Composición | `Matricula` ◆— `Cuota` (las cuotas solo existen dentro de su matrícula) |
| Dependencia | `Matricula` usa `Campana` al calcular el precio |

El diagrama de clases está en `docs/diagrama_clases.png` (editable en `docs/diagrama_clases.drawio`). Por convención del curso no incluye los controladores ni las ventanas.

## Entregables del proyecto final

| Entregable | Archivo |
|---|---|
| Informe final | `docs/2026-2 ISC-InformeProyecto Final_Técnicas de Programación Orientada a Objetos.docx` (se sube a Blackboard) |
| Historias de usuario y criterios de aceptación | `docs/Plantilla Historias Usuario_.xlsx` |
| Código fuente | `src/` |
| Respaldo de la base de datos | `sql/backup/academia_san_fernando_backup.sql` |
| Scripts SQL | `sql/01_crear_base_datos.sql`, `sql/02_datos_iniciales.sql`, `sql/03_consultas_reportes.sql` |
| README y manual de instalación, ejecución y uso | `README.md`, `docs/MANUAL_INSTALACION.md` |

## Convención de trabajo

- Ramas: `main` (versión entregada), `develop` (integración) y ramas de tarea `feat/`, `fix/`, `docs/`.
- Mensajes de commit convencionales: `feat:`, `fix:`, `docs:`, `refactor:`.
- Todo cambio entra por pull request hacia `develop`; al cerrar cada entrega, `develop` se fusiona en `main` y se etiqueta la versión.
- Atributos en minúsculas con guion bajo; validación dentro de los `set` con mensajes que empiezan por `Error:`; cada clase firmada por los cuatro integrantes.

## Historial de versiones

| Versión | Entrega | Contenido |
|---|---|---|
| semanas 1 a 6 | Entrega 1 | Primera versión de consola (paquete `semana5`); documentos en `docs/semanas-1-6/` |
| semanas 7 a 11 | Entrega 2 | Consola con 14 clases y archivos de texto; documentos en `docs/semanas-7-13/` |
| semanas 12 y 13 | Entrega 3 (T3) | Interfaz Swing, composición `Matricula`–`Cuota` e interfaz `Registrable` |
| semanas 14 a 16 | Proyecto final | Formularios Swing del diseñador de NetBeans, gráficos JavaFX, JDBC con MySQL, modificar y eliminar, gráficos, `CicloIntensivo` |
