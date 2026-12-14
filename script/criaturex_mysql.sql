-- ============================================================
--  Criaturex - Script de base de datos
--  Motor: MySQL 8.0
-- ============================================================

DROP DATABASE IF EXISTS criaturex;
CREATE DATABASE criaturex CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE criaturex;

-- Catálogo: los 3 hábitats (discriminador de la jerarquía)
CREATE TABLE tipo_habitat (
                              id_habitat  INT         NOT NULL,
                              descripcion VARCHAR(30) NOT NULL,
                              CONSTRAINT pk_tipo_habitat PRIMARY KEY (id_habitat),
                              CONSTRAINT uq_tipo_habitat_descripcion UNIQUE (descripcion)
);

-- Una tabla para los 3 subtipos; cada fila llena solo su columna propia
CREATE TABLE criatura (
                          id                   INT           NOT NULL AUTO_INCREMENT,
                          id_habitat           INT           NOT NULL,
                          nombre               VARCHAR(80)   NOT NULL,
                          especie              VARCHAR(80)   NOT NULL,
                          tipo_animal          VARCHAR(30)   NOT NULL,
                          peso                 DECIMAL(10,2) NOT NULL,
                          en_peligro_extincion BOOLEAN       NOT NULL DEFAULT FALSE,
                          alimentacion         VARCHAR(20)   NULL,
                          rol                  VARCHAR(20)   NULL,
                          respiracion          VARCHAR(20)   NULL,
                          CONSTRAINT pk_criatura PRIMARY KEY (id),
                          CONSTRAINT fk_criatura_habitat FOREIGN KEY (id_habitat)
                              REFERENCES tipo_habitat (id_habitat),
                          CONSTRAINT uq_criatura_habitat_nombre UNIQUE (id_habitat, nombre),
                          CONSTRAINT ck_criatura_peso CHECK (peso > 0),
                          CONSTRAINT ck_criatura_adaptacion CHECK (
                              (id_habitat = 1 AND alimentacion IS NOT NULL AND rol IS NULL AND respiracion IS NULL) OR
                              (id_habitat = 2 AND rol IS NOT NULL AND alimentacion IS NULL AND respiracion IS NULL) OR
                              (id_habitat = 3 AND respiracion IS NOT NULL AND alimentacion IS NULL AND rol IS NULL)
                              )
);

INSERT INTO tipo_habitat (id_habitat, descripcion) VALUES
                                                       (1, 'Bosque'), (2, 'Montaña'), (3, 'Playa');

INSERT INTO criatura (id_habitat, nombre, especie, tipo_animal, peso, en_peligro_extincion, alimentacion)
VALUES (1, 'Rex', 'Lobo', 'MAMIFERO', 40.00, TRUE, 'CARNIVORO');

INSERT INTO criatura (id_habitat, nombre, especie, tipo_animal, peso, en_peligro_extincion, rol)
VALUES (2, 'Andes', 'Cóndor', 'AVE', 12.50, TRUE, 'CAZADOR');

INSERT INTO criatura (id_habitat, nombre, especie, tipo_animal, peso, en_peligro_extincion, respiracion)
VALUES (3, 'Nemo', 'Pez payaso', 'PEZ', 0.50, FALSE, 'BRANQUIAS');