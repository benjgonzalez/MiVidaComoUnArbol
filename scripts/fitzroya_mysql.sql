-- =====================================================================
-- Soy Fitzroya - Memorias Vivas de un Alerce Milenario - Base de datos (MySQL)
-- Crea la base de datos fitzroya, sus tablas y datos iniciales.
-- Patrón de tabla única para los tres tipos de recuerdo.
-- =====================================================================

DROP DATABASE IF EXISTS fitzroya;
CREATE DATABASE fitzroya CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE fitzroya;

-- Catálogo de tipos de recuerdo
CREATE TABLE tipo_recuerdo (
                               id_tipo      INT          NOT NULL,
                               descripcion  VARCHAR(40)  NOT NULL,
                               CONSTRAINT pk_tipo_recuerdo PRIMARY KEY (id_tipo),
                               CONSTRAINT uq_tipo_recuerdo_descripcion UNIQUE (descripcion)
);

-- Guardabosques que registran los recuerdos (un guardabosques puede tener varios recuerdos)
CREATE TABLE guardabosques (
                               id               INT          NOT NULL AUTO_INCREMENT,
                               rut              VARCHAR(12)  NOT NULL,
                               nombre_completo  VARCHAR(80)  NOT NULL,
                               telefono         CHAR(9)      NOT NULL,
                               CONSTRAINT pk_guardabosques PRIMARY KEY (id),
                               CONSTRAINT uq_guardabosques_rut UNIQUE (rut)
);

-- Recuerdos vitales registrados.
-- cantidad_semillas y vigor_fotosintetico se usan solo en Primavera de Floración;
-- area_danada y tipo_amenaza se usan solo en Herida de Fuego o Sequía;
-- litros_diarios y raices_madre se usan solo en Alianza Micorrízica.
CREATE TABLE recuerdo_vital (
                                id                   INT           NOT NULL AUTO_INCREMENT,
                                id_tipo              INT           NOT NULL,
                                id_guardabosques     INT           NOT NULL,
                                codigo_anillo        VARCHAR(6)    NOT NULL,
                                sector               VARCHAR(30)   NOT NULL,
                                nombre_episodio      VARCHAR(80)   NOT NULL,
                                anio_anillo          INT           NOT NULL,
                                altura_copa          DECIMAL(5,2)  NOT NULL,
                                estado               VARCHAR(30)   NOT NULL,
                                cantidad_semillas    INT           NULL,
                                vigor_fotosintetico  VARCHAR(10)   NULL,
                                area_danada          INT           NULL,
                                tipo_amenaza         VARCHAR(20)   NULL,
                                litros_diarios       DECIMAL(6,2)  NULL,
                                raices_madre         INT           NULL,
                                CONSTRAINT pk_recuerdo_vital PRIMARY KEY (id),
                                CONSTRAINT uq_recuerdo_codigo UNIQUE (codigo_anillo),
                                CONSTRAINT fk_recuerdo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_recuerdo (id_tipo),
                                CONSTRAINT fk_recuerdo_guardabosques FOREIGN KEY (id_guardabosques) REFERENCES guardabosques (id),
                                CONSTRAINT ck_recuerdo_anio CHECK (anio_anillo BETWEEN 1850 AND 2026),
                                CONSTRAINT ck_recuerdo_altura CHECK (altura_copa BETWEEN 0 AND 60)
);

-- Datos iniciales
INSERT INTO tipo_recuerdo (id_tipo, descripcion) VALUES (1, 'Primavera de Floración');
INSERT INTO tipo_recuerdo (id_tipo, descripcion) VALUES (2, 'Herida de Fuego o Sequía');
INSERT INTO tipo_recuerdo (id_tipo, descripcion) VALUES (3, 'Alianza Micorrízica');