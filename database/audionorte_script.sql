CREATE DATABASE IF NOT EXISTS audionorte_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE audionorte_db;

DROP TABLE IF EXISTS mezcla;
DROP TABLE IF EXISTS grabacion;
DROP TABLE IF EXISTS orden_audio;
DROP TABLE IF EXISTS artista;

CREATE TABLE artista (
codigo_artista VARCHAR(10) PRIMARY KEY,
nombre VARCHAR(100) NOT NULL,
correo VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE orden_audio (
codigo_orden VARCHAR(10) PRIMARY KEY,
tipo_orden VARCHAR(15) NOT NULL,
descripcion VARCHAR(255) NOT NULL,
cantidad_sesiones INT NOT NULL CHECK (cantidad_sesiones BETWEEN 1 AND 100),
estado VARCHAR(20) NOT NULL,
codigo_artista VARCHAR(10) NOT NULL,
CONSTRAINT fk_orden_artista FOREIGN KEY (codigo_artista)
REFERENCES artista(codigo_artista)
ON UPDATE CASCADE
ON DELETE RESTRICT
);
CREATE TABLE grabacion (
codigo_orden VARCHAR(10) PRIMARY KEY,
pistas INT NOT NULL CHECK (pistas BETWEEN 1 AND 500),
formato VARCHAR(15) NOT NULL,
CONSTRAINT fk_grabacion_orden FOREIGN KEY (codigo_orden)
REFERENCES orden_audio(codigo_orden)
ON DELETE CASCADE
);

CREATE TABLE mezcla (
codigo_orden VARCHAR(10) PRIMARY KEY,
genero VARCHAR(20) NOT NULL,
entrega VARCHAR(20) NOT NULL,
CONSTRAINT fk_mezcla_orden FOREIGN KEY (codigo_orden)
REFERENCES orden_audio(codigo_orden)
ON DELETE CASCADE
);
INSERT INTO artista (codigo_artista, nombre, correo) VALUES
('ENT-0001', 'Banda Los Ecos', 'contacto@losecos.cl'),
('ENT-0002', 'Valeria Solís', 'valeria.solis@estudioficticio.cl');

INSERT INTO orden_audio (codigo_orden, tipo_orden, descripcion, cantidad_sesiones, estado, codigo_artista)
VALUES ('AUD-0001', 'GRABACION', 'Grabación single acústico', 2, 'PENDIENTE', 'ENT-0001');

INSERT INTO grabacion (codigo_orden, pistas, formato)
VALUES ('AUD-0001', 10, 'estéreo');

INSERT INTO orden_audio (codigo_orden, tipo_orden, descripcion, cantidad_sesiones, estado, codigo_artista)
VALUES ('AUD-0002', 'MEZCLA', 'Mezcla y máster pista base', 3, 'EN_PROCESO', 'ENT-0002');

INSERT INTO mezcla (codigo_orden, genero, entrega)
VALUES ('AUD-0002', 'instrumental', 'masterizada');
