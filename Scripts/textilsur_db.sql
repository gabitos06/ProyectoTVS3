DROP DATABASE IF EXISTS textilsur_db;
CREATE DATABASE textilsur_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE textilsur_db;

CREATE TABLE cliente (
                         codigo VARCHAR(10) NOT NULL,
                         nombre VARCHAR(100) NOT NULL,
                         correo VARCHAR(120) NOT NULL,
                         PRIMARY KEY (codigo)
);

CREATE TABLE orden_textil (
                              codigo VARCHAR(10) NOT NULL,
                              tipo VARCHAR(20) NOT NULL,
                              descripcion VARCHAR(255) NOT NULL,
                              cantidad_prendas INT NOT NULL,
                              estado VARCHAR(20) NOT NULL,
                              cliente_codigo VARCHAR(10) NOT NULL,
                              puntadas_centenas INT NULL,
                              tipo_hilo VARCHAR(20) NULL,
                              tamano VARCHAR(20) NULL,
                              acabado VARCHAR(20) NULL,
                              PRIMARY KEY (codigo),
                              CONSTRAINT fk_orden_cliente FOREIGN KEY (cliente_codigo)
                                  REFERENCES cliente(codigo)
                                  ON UPDATE CASCADE
                                  ON DELETE RESTRICT
);


INSERT INTO cliente (codigo, nombre, correo) VALUES
                                                 ('ENT-0001', 'Colegio San Andrés', 'contacto@sanandres.cl'),
                                                 ('ENT-0002', 'Club Deportivo Sur', 'deportes@clubsur.cl'),
                                                 ('ENT-0003', 'Constructora Austral Ltda.', 'compras@austral.cl');

INSERT INTO orden_textil (codigo, tipo, descripcion, cantidad_prendas, estado, cliente_codigo, puntadas_centenas, tipo_hilo, tamano, acabado) VALUES
                                                                                                                                                  ('TEX-0001', 'BORDADO', 'Insignia institucional en poleras pique', 25, 'En proceso', 'ENT-0001', 18, 'especial', NULL, NULL),
                                                                                                                                                  ('TEX-0002', 'ESTAMPADO', 'Logo frontal y dorsal camisetas equipo', 15, 'Pendiente', 'ENT-0002', NULL, NULL, 'grande', 'brillante'),
                                                                                                                                                  ('TEX-0003', 'BORDADO', 'Logo empresa en chaquetas corporativas', 10, 'Finalizada', 'ENT-0003', 12, 'normal', NULL, NULL);