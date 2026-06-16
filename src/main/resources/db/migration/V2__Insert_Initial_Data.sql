
-- Insertar clientes en tabla PERSONAS
INSERT INTO personas (nombre, genero, edad, identificacion, direccion, telefono, estado, created_at, updated_at)
VALUES
('Jose Lema', 'MASCULINO', 25, '0950576609-7', 'Otavalo sn y principal', '098254785', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Marianela Montalvo', 'FEMENINO', 28, '1754969541-1', 'Amazonas y NNUU', '097548965', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Juan Osorio', 'MASCULINO', 30, '1547489617-8', '13 junio y Equinoccial', '098874587', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Nota: Las contraseñas se insertan con hash BCrypt
-- La tabla CLIENTES se llena con contraseñas encriptadas
INSERT INTO clientes (cliente_id, contrasena, estado)
VALUES
(1, '$2a$10$HUEsMz0ZaGN5U6tVCEJw3eHV7f8aM.C3P.dWOWltPvLfM7SzSZH3C', TRUE),
(2, '$2a$10$aXR2K8n5Uj8yHGVJZfH9qOTiD5FnU7W6QwJ3m8x9R2K7t5Z8n9Q6a', TRUE),
(3, '$2a$10$WxYzA1b2C3d4E5f6G7h8i9J0k1L2m3N4o5P6q7R8s9T0u1V2w3X4y', TRUE);

-- Insertar cuentas
INSERT INTO cuentas (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_disponible, estado, cliente_id, created_at, updated_at)
VALUES
('478758', 'AHORROS', 2000.00, 2000.00, TRUE, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('225487', 'CORRIENTE', 100.00, 100.00, TRUE, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('495878', 'AHORROS', 0.00, 0.00, TRUE, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('496825', 'AHORROS', 540.00, 540.00, TRUE, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('585545', 'CORRIENTE', 1000.00, 1000.00, TRUE, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar movimientos
INSERT INTO movimientos (tipo_movimiento, valor, saldo, eliminado, cuenta_id, fecha, created_at, updated_at)
VALUES
('RETIRO', 575.00, 1425.00, FALSE, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE cuentas SET saldo_disponible = 1425.00 WHERE cuenta_id = 1;

INSERT INTO movimientos (tipo_movimiento, valor, saldo, eliminado, cuenta_id, fecha, created_at, updated_at)
VALUES
('DEPOSITO', 600.00, 700.00, FALSE, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE cuentas SET saldo_disponible = 700.00 WHERE cuenta_id = 2;

INSERT INTO movimientos (tipo_movimiento, valor, saldo, eliminado, cuenta_id, fecha, created_at, updated_at)
VALUES
('DEPOSITO', 150.00, 150.00, FALSE, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE cuentas SET saldo_disponible = 150.00 WHERE cuenta_id = 3;

INSERT INTO movimientos (tipo_movimiento, valor, saldo, eliminado, cuenta_id, fecha, created_at, updated_at)
VALUES
('RETIRO', 540.00, 0.00, FALSE, 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE cuentas SET saldo_disponible = 0.00 WHERE cuenta_id = 4;

