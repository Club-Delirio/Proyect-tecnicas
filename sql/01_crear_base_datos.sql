-- =====================================================================
-- ACADEMIA PREUNIVERSITARIA SAN FERNANDO
-- Script 01: creacion de la base de datos y de sus tablas
-- Motor: MySQL 8 / MariaDB 10.4 o superior (XAMPP)
--
-- Como ejecutarlo (CMD, desde C:\xampp\mysql\bin):
--   mysql -h localhost -u root -p < ruta\01_crear_base_datos.sql
-- o en phpMyAdmin: pestana "Importar" y elegir este archivo.
--
-- Autores: Cachi Tantalean, Anderson Alexis
--          Chuquimango Verastegui, Jhocep Jhanpier
--          Rodrigo Ortiz, Sumil Arturo
--          Rojas Valdivia, Jhann Frank
-- =====================================================================

DROP DATABASE IF EXISTS academia_san_fernando;
CREATE DATABASE academia_san_fernando CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE academia_san_fernando;
SET NAMES utf8mb4;

-- ---------------------------------------------------------------------
-- HERENCIA Persona -> Estudiante / Docente / Apoderado
-- Una tabla para la clase padre (persona) y una por cada clase hija.
-- La hija usa como llave primaria el id de la persona (relacion 1 a 1).
-- ---------------------------------------------------------------------
CREATE TABLE persona (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    tipo_doc      VARCHAR(3)  NOT NULL,
    nro_doc       VARCHAR(9)  NOT NULL UNIQUE,
    nombres       VARCHAR(60) NOT NULL,
    ape_paterno   VARCHAR(40) NOT NULL,
    ape_materno   VARCHAR(40) NOT NULL,
    telefono      CHAR(9)     NOT NULL,
    tipo_persona  VARCHAR(10) NOT NULL,
    CONSTRAINT chk_persona_tipo_doc CHECK (tipo_doc IN ('DNI', 'CE')),
    CONSTRAINT chk_persona_tipo CHECK (tipo_persona IN ('ESTUDIANTE', 'DOCENTE', 'APODERADO'))
) ENGINE=InnoDB;

-- Apoderado: padre, madre u otro adulto responsable del estudiante.
-- Un apoderado puede estar a cargo de varios estudiantes (hermanos).
CREATE TABLE apoderado (
    persona_id  INT PRIMARY KEY,
    parentesco  VARCHAR(12) NOT NULL,
    correo      VARCHAR(80) NOT NULL DEFAULT '',
    CONSTRAINT fk_apoderado_persona FOREIGN KEY (persona_id)
        REFERENCES persona (id) ON DELETE CASCADE,
    CONSTRAINT chk_apoderado_parentesco CHECK (parentesco IN ('PADRE', 'MADRE', 'HERMANO(A)',
        'ABUELO(A)', 'TIO(A)', 'TUTOR LEGAL', 'OTRO'))
) ENGINE=InnoDB;

CREATE TABLE estudiante (
    persona_id         INT PRIMARY KEY,
    codigo             CHAR(7)     NOT NULL UNIQUE,
    fec_nacimiento     DATE        NOT NULL,
    colegio            VARCHAR(80) NOT NULL,
    carrera_objetivo   VARCHAR(80) NOT NULL,
    apoderado_id       INT         NULL,
    fec_ultima_visita  DATE        NOT NULL,
    CONSTRAINT fk_estudiante_persona FOREIGN KEY (persona_id)
        REFERENCES persona (id) ON DELETE CASCADE,
    -- ASOCIACION Estudiante -> Apoderado (NULL si es mayor de edad y no tiene)
    CONSTRAINT fk_estudiante_apoderado FOREIGN KEY (apoderado_id)
        REFERENCES apoderado (persona_id)
) ENGINE=InnoDB;

CREATE TABLE docente (
    persona_id      INT PRIMARY KEY,
    codigo          CHAR(7)      NOT NULL UNIQUE,
    especialidad    VARCHAR(15)  NOT NULL,
    tarifa_hora     DECIMAL(6,2) NOT NULL,
    bonificacion    DECIMAL(4,2) NOT NULL,
    horas_dictadas  INT          NOT NULL DEFAULT 0,
    CONSTRAINT fk_docente_persona FOREIGN KEY (persona_id)
        REFERENCES persona (id) ON DELETE CASCADE,
    CONSTRAINT chk_docente_tarifa CHECK (tarifa_hora BETWEEN 15 AND 120),
    CONSTRAINT chk_docente_bonificacion CHECK (bonificacion BETWEEN 1 AND 5)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- HERENCIA Ciclo -> CicloRegular / CicloIntensivo
-- ---------------------------------------------------------------------
CREATE TABLE ciclo (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    codigo      CHAR(7)      NOT NULL UNIQUE,
    tipo_ciclo  VARCHAR(10)  NOT NULL,
    nombre      VARCHAR(80)  NOT NULL,
    fec_inicio  DATE         NOT NULL,
    fec_fin     DATE         NOT NULL,
    costo_base  DECIMAL(8,2) NOT NULL,
    modalidad   VARCHAR(10)  NOT NULL,
    vacantes    INT          NOT NULL,
    CONSTRAINT chk_ciclo_tipo CHECK (tipo_ciclo IN ('REGULAR', 'INTENSIVO')),
    CONSTRAINT chk_ciclo_costo CHECK (costo_base BETWEEN 150 AND 5000),
    CONSTRAINT chk_ciclo_modalidad CHECK (modalidad IN ('PRESENCIAL', 'VIRTUAL')),
    CONSTRAINT chk_ciclo_fechas CHECK (fec_fin > fec_inicio)
) ENGINE=InnoDB;

CREATE TABLE ciclo_regular (
    ciclo_id        INT PRIMARY KEY,
    turno           VARCHAR(6) NOT NULL,
    meses_duracion  INT        NOT NULL,
    nro_simulacros  INT        NOT NULL,
    CONSTRAINT fk_regular_ciclo FOREIGN KEY (ciclo_id)
        REFERENCES ciclo (id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE ciclo_intensivo (
    ciclo_id          INT PRIMARY KEY,
    area              VARCHAR(10) NOT NULL,
    semanas_duracion  INT         NOT NULL,
    horas_diarias     INT         NOT NULL,
    CONSTRAINT fk_intensivo_ciclo FOREIGN KEY (ciclo_id)
        REFERENCES ciclo (id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Campanas de descuento: la vigente es la ultima registrada
-- ---------------------------------------------------------------------
CREATE TABLE campana (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    nombre        VARCHAR(40)  NOT NULL,
    descuento     DECIMAL(5,2) NOT NULL,
    fec_registro  DATE         NOT NULL,
    CONSTRAINT chk_campana_descuento CHECK (descuento BETWEEN 0 AND 25)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ASOCIACION: la matricula une a un estudiante, un docente tutor y un ciclo.
-- Un estudiante no puede matricularse dos veces en el mismo ciclo.
-- Las llaves foraneas son RESTRICT: no se puede borrar un estudiante, un
-- docente o un ciclo que tenga matriculas.
-- ---------------------------------------------------------------------
CREATE TABLE matricula (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    codigo           VARCHAR(8)   NOT NULL UNIQUE,
    fecha            DATE         NOT NULL,
    estudiante_id    INT          NOT NULL,
    docente_id       INT          NOT NULL,
    ciclo_id         INT          NOT NULL,
    forma_pago       VARCHAR(11)  NOT NULL,
    nro_cuotas       INT          NOT NULL,
    nombre_campana   VARCHAR(40)  NOT NULL,
    desc_campana     DECIMAL(5,2) NOT NULL,
    monto_campana    DECIMAL(8,2) NOT NULL,
    monto_descuento  DECIMAL(8,2) NOT NULL,
    subtotal         DECIMAL(8,2) NOT NULL,
    recargo          DECIMAL(8,2) NOT NULL,
    precio_final     DECIMAL(8,2) NOT NULL,
    cuota_mensual    DECIMAL(8,2) NOT NULL,
    CONSTRAINT uq_matricula_estudiante_ciclo UNIQUE (estudiante_id, ciclo_id),
    CONSTRAINT fk_matricula_estudiante FOREIGN KEY (estudiante_id)
        REFERENCES estudiante (persona_id),
    CONSTRAINT fk_matricula_docente FOREIGN KEY (docente_id)
        REFERENCES docente (persona_id),
    CONSTRAINT fk_matricula_ciclo FOREIGN KEY (ciclo_id)
        REFERENCES ciclo (id),
    CONSTRAINT chk_matricula_forma CHECK (forma_pago IN ('CONTADO', 'FRACCIONADO'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- COMPOSICION Matricula <>-- Cuota
-- ON DELETE CASCADE: si se anula la matricula, sus cuotas se borran con ella.
-- ---------------------------------------------------------------------
CREATE TABLE cuota (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    matricula_id     INT          NOT NULL,
    numero           INT          NOT NULL,
    monto            DECIMAL(8,2) NOT NULL,
    fec_vencimiento  DATE         NOT NULL,
    pagada           BOOLEAN      NOT NULL DEFAULT FALSE,
    fec_pago         DATE         NULL,
    CONSTRAINT uq_cuota_numero UNIQUE (matricula_id, numero),
    CONSTRAINT fk_cuota_matricula FOREIGN KEY (matricula_id)
        REFERENCES matricula (id) ON DELETE CASCADE,
    CONSTRAINT chk_cuota_numero CHECK (numero BETWEEN 1 AND 4)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ASOCIACION Asistencia: estudiante + ciclo + fecha (no se repite)
-- ---------------------------------------------------------------------
CREATE TABLE asistencia (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    codigo         VARCHAR(8)   NOT NULL UNIQUE,
    estudiante_id  INT          NOT NULL,
    ciclo_id       INT          NOT NULL,
    fecha          DATE         NOT NULL,
    estado         VARCHAR(11)  NOT NULL,
    observacion    VARCHAR(120) NOT NULL DEFAULT '',
    CONSTRAINT uq_asistencia_dia UNIQUE (estudiante_id, ciclo_id, fecha),
    CONSTRAINT fk_asistencia_estudiante FOREIGN KEY (estudiante_id)
        REFERENCES estudiante (persona_id),
    CONSTRAINT fk_asistencia_ciclo FOREIGN KEY (ciclo_id)
        REFERENCES ciclo (id),
    CONSTRAINT chk_asistencia_estado CHECK (estado IN ('PRESENTE', 'TARDANZA', 'AUSENTE', 'JUSTIFICADO'))
) ENGINE=InnoDB;

-- Campana inicial: sin descuento
INSERT INTO campana (nombre, descuento, fec_registro) VALUES ('SIN CAMPANA', 0, CURRENT_DATE);
