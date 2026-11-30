# Manual de instalación, ejecución y uso

**Sistema:** Academia Preuniversitaria San Fernando — matrícula, pagos y control de asistencia
**Tecnología:** Java 21 · Swing con el diseñador de formularios de NetBeans · JavaFX 21 (gráficos y sonidos) · JDBC con MySQL / MariaDB de XAMPP (phpMyAdmin) · Apache NetBeans

Este manual explica cómo dejar el sistema funcionando en un equipo con Windows, desde cero. Los pasos 1 a 3 se hacen una sola vez por equipo.

---

## 1. Programas necesarios

| Programa | Versión probada | Para qué sirve |
|---|---|---|
| JDK | 21 (Oracle JDK o Eclipse Temurin) | Compilar y ejecutar Java |
| Apache NetBeans | 21 o superior | Abrir, compilar y ejecutar el proyecto |
| JavaFX SDK | 21.0.x (Gluon, *openjfx-21_windows-x64_bin-sdk.zip*) | Gráficos de barras y circular del módulo Reportes y sonidos |
| XAMPP | 8.x (incluye MariaDB 10.4+ y phpMyAdmin) | Servidor de base de datos MySQL |
| Git | cualquiera | Descargar el repositorio |

El driver JDBC de MySQL ya viene en la carpeta `lib/` del proyecto: `mysql-connector-j-9.5.0.jar` (MySQL Connector/J).

Descomprima el JavaFX SDK en una carpeta sin espacios raros, por ejemplo `C:\javafx-sdk-21.0.13.1`. Dentro debe haber una carpeta `lib` con archivos como `javafx.controls.jar`.

---

## 2. Crear la base de datos

1. Abra el **XAMPP Control Panel** y pulse **Start** en la fila **MySQL**. Debe ponerse en verde (puerto 3306).
2. Ejecute los scripts de la carpeta `sql/` en este orden. Puede hacerlo de dos formas:

**Opción A — phpMyAdmin.** Pulse **Admin** en la fila de MySQL (se abre `http://localhost/phpmyadmin`), vaya a la pestaña **Importar**, elija `sql/01_crear_base_datos.sql` y pulse **Importar**. Repita con `sql/02_datos_iniciales.sql`.

**Opción B — consola (CMD).**

```bat
cd C:\xampp\mysql\bin
mysql -h localhost -u root < "C:\ruta\del\proyecto\sql\01_crear_base_datos.sql"
mysql -h localhost -u root < "C:\ruta\del\proyecto\sql\02_datos_iniciales.sql"
```

| Script | Qué hace |
|---|---|
| `01_crear_base_datos.sql` | Borra y crea la base `academia_san_fernando` con sus 11 tablas, llaves, restricciones y la campaña inicial `SIN CAMPANA` |
| `02_datos_iniciales.sql` | Carga los datos de prueba: 4 docentes, 10 estudiantes con 7 apoderados, 5 ciclos, 2 campañas, 20 matrículas con 34 cuotas y 66 asistencias. Se puede ejecutar de nuevo para volver a los datos iniciales |
| `03_consultas_reportes.sql` | Siete consultas de reportes (las mismas que usa el programa) para revisar los datos en phpMyAdmin |
| `backup/academia_san_fernando_backup.sql` | Copia completa (estructura y datos) de la base después del recorrido de pruebas |

Para comprobar: en phpMyAdmin debe aparecer la base `academia_san_fernando` con las tablas `persona`, `apoderado`, `estudiante`, `docente`, `ciclo`, `ciclo_regular`, `ciclo_intensivo`, `campana`, `matricula`, `cuota` y `asistencia`.

**Restaurar el respaldo** (en lugar de 01 y 02): `mysql -h localhost -u root < "C:\ruta\del\proyecto\sql\backup\academia_san_fernando_backup.sql"`.

---

## 3. Abrir el proyecto en NetBeans

1. Descargue el repositorio (`git clone https://github.com/Club-Delirio/Proyect-tecnicas.git`) **o** descomprima `AcademiaSanFernando_ProyectoFinal.zip` (clic derecho › *Extraer todo*). No lo abra desde dentro del zip.
2. En Apache NetBeans: **File › Open Project** y elija la carpeta **AcademiaSanFernando** (la que contiene `build.xml` y `nbproject`; NetBeans la muestra con el ícono de taza). Es un proyecto *Java with Ant*, igual al de las prácticas del curso.

### 3.1 Crear la librería JavaFx24 (una sola vez por equipo)

El proyecto usa una librería global de NetBeans llamada **JavaFx24**. Si al abrirlo aparece *"Resolve Problems"* o la librería en rojo:

1. **Tools › Libraries › New Library…**, nombre: `JavaFx24` (exactamente así), tipo *Class Libraries*.
2. Con la librería seleccionada, en la pestaña **Classpath** pulse **Add JAR/Folder…** y agregue **todos los .jar** de `C:\javafx-sdk-21.0.13.1\lib`.
3. **OK**.

### 3.2 Revisar las librerías del proyecto

Clic derecho en el proyecto › **Properties › Libraries**. En **Classpath** deben estar:

- `JavaFx24`
- `mysql-connector-j-9.5.0.jar` (driver JDBC de MySQL, carpeta `lib/`)

Si falta alguno: **Add JAR/Folder…** y elíjalo de la carpeta `lib/`.

### 3.3 Opciones de la máquina virtual (VM Options)

Los gráficos y sonidos usan JavaFX, que necesita saber dónde está su SDK. Clic derecho en el proyecto › **Properties › Run › VM Options** y escriba **la ruta de su propia carpeta** de JavaFX:

```
--module-path "C:\javafx-sdk-21.0.13.1\lib" --add-modules javafx.controls,javafx.media,javafx.swing -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8
```

> El repositorio trae la ruta del equipo de un integrante (`C:\Users\jhose\Downloads\...`). Cada integrante debe cambiarla por la suya; si no, aparece *"JavaFX runtime components are missing"*.

En **Properties › Run** la clase principal debe ser `academia.AcademiaSanFernando`.

---

## 4. Editar las ventanas con el diseñador de NetBeans (arrastrar y soltar)

Las ventanas son **formularios Swing de NetBeans**, iguales a los de las prácticas (*JFrame Form*): se diseñan arrastrando componentes desde la paleta, sin escribir el código del diseño. Cada ventana tiene **dos archivos** en `src/academia/`:

| Archivo | Qué es |
|---|---|
| `FrmEstudiantes.java` | La clase: el código de los botones (registrar, modificar, eliminar…) y el método `initComponents()` que NetBeans genera solo |
| `FrmEstudiantes.form` | El diseño de la ventana (posición y propiedades de cada componente). NetBeans lo oculta en el árbol del proyecto y lo usa para la pestaña **Design** |

Las ventanas son: `VentanaPrincipal` (*JFrame Form*: menú, encabezado con el logo y un `JDesktopPane` donde se abren las demás) y las ventanas internas (*JInternalFrame Form*) `FrmInicio`, `FrmCiclos`, `FrmEstudiantes`, `FrmDocentes`, `FrmMatricula`, `FrmPagos`, `FrmAsistencia` y `FrmReportes`.

**Cómo abrir el diseñador:** doble clic en `FrmEstudiantes.java` › arriba del editor, pestaña **Design** (la pestaña **Source** muestra el código).

| Quiero… | En la pestaña Design |
|---|---|
| Mover o cambiar el tamaño de un componente | Arrastrarlo o estirarlo con el mouse; las ventanas usan *Null Layout* (posición libre) |
| Agregar un botón, etiqueta, caja de texto, combo o tabla | Arrastrarlo desde la **Palette** (*Swing Controls*: Button, Label, Text Field, Combo Box, Table…) |
| Cambiar un texto, color, fuente o ícono | Seleccionar el componente › panel **Properties** (`text`, `foreground`, `font`, `icon`) |
| Cambiar el nombre de la variable | Clic derecho › **Change Variable Name…** (por ejemplo `btnExportar`) |
| Programar lo que hace un botón | Doble clic sobre el botón (o clic derecho › **Events › Action › actionPerformed**): NetBeans crea el método `btnExportarActionPerformed` y ahí se escribe el código |
| Cambiar las columnas de una tabla | Clic derecho en la tabla › **Table Contents…** › pestaña *Columns* |
| Cambiar las opciones de un combo | Propiedad **model** del combo |
| Cambiar el logo de la academia | No se hace en Design: reemplace el archivo `src/academia/logo.png` por la imagen de la academia (PNG, con el mismo nombre). El programa la ajusta sola al encabezado, a Inicio, a *Acerca de* y al ícono de la ventana |

Reglas para no romper nada:

- El `.form` debe quedarse **junto** a su `.java` y con el mismo nombre. Si se borra, NetBeans ya no muestra la pestaña Design.
- El código en gris (`initComponents()` y la lista de variables al final) lo escribe NetBeans: no se edita a mano, se cambia desde Design.
- **No cambie los nombres** de los componentes existentes (`txtDocumento`, `tblEstudiantes`, `btnRegistrar`…): el código de la clase los usa.

Los gráficos de **Reportes** se dibujan con JavaFX dentro del panel `pnlGraficos` (un `JFXPanel`); en Design ese panel aparece vacío y se llena al ejecutar.

---

## 5. Ejecutar el sistema

1. Verifique que MySQL esté en verde en XAMPP.
2. En NetBeans: **Clean and Build** (martillo con escoba) y luego **Run Project** (F6).
3. Se abre la ventana *Academia Preuniversitaria San Fernando* con la ventana interna **Inicio** y los totales: 10 estudiantes, 4 docentes, 5 ciclos y 20 matrículas con los datos de prueba.

Recorrido sugerido para probarlo: **Datos básicos › Ciclos** (registrar o filtrar), **Estudiantes** (buscar, registrar, modificar, eliminar), **Procesos › Matrícula y cotización** (cotizar y matricular), **Pagos y anulaciones**, **Control de asistencia** y **Reportes › Tablero y gráficos**. Todo se guarda al instante en la base de datos; no hay un botón de guardar.

Si MySQL está apagado, el programa no se cierra: muestra un mensaje con los pasos para solucionarlo.

---

## 6. Cambiar la contraseña o el puerto de MySQL

Se configura en las constantes del inicio de `src/academia/Conexion.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/academia_san_fernando";
private static final String USUARIO = "root";
private static final String CLAVE = "";   // XAMPP viene sin contraseña
```

Si su MySQL tiene contraseña, escríbala en `CLAVE`; si usa otro puerto, cambie el `3306` de `URL`.

---

## 7. Sacar una copia de respaldo

**phpMyAdmin (MySQL):** seleccione la base `academia_san_fernando` › pestaña **Exportar** › método *Rápido*, formato *SQL* › **Exportar**.

**Consola:**

```bat
cd C:\xampp\mysql\bin
mysqldump -u root --databases academia_san_fernando > "C:\ruta\academia_san_fernando_backup.sql"
```

---

## 8. Problemas frecuentes

| Mensaje o síntoma | Causa | Solución |
|---|---|---|
| *Error: JavaFX runtime components are missing* | Falta o está mal la ruta de VM Options | Paso 3.3 con la ruta de su carpeta `javafx-sdk-…\lib` |
| `package javafx.… does not exist` al compilar | No existe la librería `JavaFx24` | Paso 3.1 |
| *No se pudo conectar a la base de datos academia_san_fernando* | MySQL apagado o no se ejecutó el script 01 | Start en XAMPP y paso 2 |
| *no se encontró el conector JDBC de MySQL* | Falta el .jar del conector en Libraries | Paso 3.2 |
| *Access denied for user 'root'@'localhost'* | Su MySQL tiene contraseña | Paso 6 |
| MySQL no arranca en XAMPP (puerto 3306 ocupado) | Otro MySQL instalado usa el puerto | Detener el otro servicio o cambiar el puerto en XAMPP (`my.ini`) y en `Conexion` |
| Tildes raras en la consola de NetBeans | Codificación de la salida | Mantener `-Dstdout.encoding=UTF-8` en VM Options |
| No suenan los efectos | El equipo no tiene salida de audio o falta `javafx.media` en `--add-modules` | El programa funciona igual; revise VM Options |
| `package javafx.embed.swing does not exist` o los gráficos no aparecen | Falta `javafx.swing` en `--add-modules` o su .jar en `JavaFx24` | Pasos 3.1 y 3.3 |
| No aparece la pestaña **Design** | Se borró o se renombró el `.form` | Recupérelo del repositorio (`git checkout -- src/academia/Frm….form`) |
| *Error al cargar el formulario* en Design | NetBeans no encuentra una clase o una imagen | **Clean and Build** y vuelva a abrir el formulario |

---

## 9. Manual breve de usuario

Todas las ventanas siguen la misma lógica: el formulario a la izquierda, la tabla a la derecha. **Al hacer clic en una fila, sus datos pasan al formulario** para modificarla o eliminarla; **Limpiar** vuelve al modo de registro nuevo. Si un dato es inválido, el sistema muestra todos los errores juntos y no borra lo escrito.

| Módulo (menú) | Cómo se usa |
|---|---|
| **Inicio** | Muestra los totales y botones de acceso a cada módulo. Cada módulo se abre como una ventana interna dentro de la principal (se puede minimizar o cerrar con los botones de su barra). |
| **Datos básicos › Ciclos** | Elija el tipo (CICLO REGULAR o CICLO INTENSIVO): los últimos campos cambian según el tipo. Código `CIC-000` para regulares e `INT-000` para intensivos. **Registrar** guarda; seleccione una fila y use **Modificar** o **Eliminar** (solo si el ciclo no tiene matrículas ni asistencias). Los combos *Tipo* y *Categoría* filtran la tabla. |
| **Datos básicos › Estudiantes** | Escriba el DNI y pulse **Buscar**: si ya existe, se selecciona y se actualiza su última visita. Si no existe, complete la ficha (código `EST-000`) y la sección **Datos del apoderado**: documento, nombres, apellidos, parentesco, teléfono y correo (opcional). El apoderado es obligatorio para menores de 18; si el estudiante es mayor de edad puede dejar la sección vacía. Si el apoderado ya está registrado (por ejemplo, es la madre de otro estudiante), escriba su documento y pulse el **Buscar** de esa sección: sus datos se llenan solos y se reutiliza. Luego pulse **Registrar**. El cuadro *Buscar* filtra por código, documento, nombre o apellido. **Modificar** y **Eliminar** actúan sobre la fila seleccionada; no se elimina a quien tiene matrículas o asistencias. Abajo se ve el historial del estudiante. |
| **Datos básicos › Docentes** | Código `DOC-000`, especialidad, tarifa (S/ 15 a 120), bonificación (1 a 5 %) y horas dictadas. La tabla muestra tutorías, monto gestionado y pago total; abajo, la planilla del periodo. No se elimina a un docente que es tutor. |
| **Procesos › Matrícula y cotización** | 1) Si hay campaña, escriba su nombre y porcentaje y pulse **Aplicar**. 2) Elija estudiante, tutor, ciclo y forma de pago (en FRACCIONADO, 2 a 4 cuotas). 3) **Cotizar** muestra el desglose y el cronograma sin registrar nada. 4) **Matricular** pide confirmación y registra la matrícula con sus cuotas. |
| **Procesos › Pagos y anulaciones** | Elija la matrícula: se ven sus cuotas (PAGADA, PENDIENTE o VENCIDA) y el saldo. Seleccione una cuota y pulse **Registrar pago**. **Anular matrícula** solo funciona si no tiene cuotas pagadas; la vacante vuelve al ciclo. |
| **Procesos › Control de asistencia** | Elija el ciclo (el combo de estudiantes muestra solo a sus matriculados), la fecha, el estado y una observación opcional, y pulse **Registrar asistencia**. Si el porcentaje baja de 70 % aparece la alerta de riesgo con el nombre y el teléfono del apoderado para avisarle. Un registro equivocado se elimina seleccionándolo en la tabla del ciclo. |
| **Reportes › Tablero y gráficos** | Indicadores del periodo, gráficos y el historial de matrículas. **Actualizar** recalcula; **Exportar CSV** guarda el historial para abrirlo en Excel. |
| **Archivo** | *Exportar matrículas a CSV* y *Salir* (pide confirmación). |
| **Ayuda › Acerca de** | Curso, tecnología e integrantes. |

---

## 10. Estructura del proyecto

```
src/academia/                un solo paquete con todo el programa:
  AcademiaSanFernando.java   clase principal (main: comprueba la conexión y abre la ventana)
  Persona, Estudiante, Docente, Apoderado, Ciclo, CicloRegular, CicloIntensivo,
  Matricula, Cuota, Asistencia, Campana, Registrable      (modelo)
  Conexion y los cuatro *Controller                        (acceso a datos con JDBC)
  VentanaPrincipal y Frm*  (.java + .form: formularios del diseñador de NetBeans)
  Refrescable, FormularioBase                              (ayuda de la interfaz)
  Sonido, ReporteCSV, logo.png (logo de la academia), imágenes de los ciclos y sonidos .wav
sql/                         scripts 01, 02, 03 (MySQL) y backup/
lib/                         driver JDBC de MySQL: mysql-connector-j-9.5.0.jar
docs/                        informe, plantilla de historias, diagramas y documentos del proyecto
evidencias/                  capturas del sistema y registros de pruebas
```
