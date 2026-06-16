-- Insertar clientes
INSERT INTO PERSONAS (nombre, genero, edad, identificacion, direccion, telefono, estado, created_at, updated_at)
VALUES
('Jose Lema', 'MASCULINO', 25, '0950576609-7', 'Otavalo sn y principal', '098254785', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Marianela Montalvo', 'FEMENINO', 28, '1754969541-1', 'Amazonas y NNUU', '097548965', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Juan Osorio', 'MASCULINO', 30, '1547489617-8', '13 junio y Equinoccial', '098874587', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar clientes en tabla CLIENTES
INSERT INTO CLIENTES (persona_id, contrasena, estado)
VALUES
(1, '1234', TRUE),
(2, '5678', TRUE),
(3, '1245', TRUE);

-- Insertar cuentas
INSERT INTO CUENTAS (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_disponible, estado, persona_id, created_at, updated_at)
VALUES
('478758', 'AHORROS', 2000.00, 2000.00, TRUE, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('225487', 'CORRIENTE', 100.00, 100.00, TRUE, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('495878', 'AHORROS', 0.00, 0.00, TRUE, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('496825', 'AHORROS', 540.00, 540.00, TRUE, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('585545', 'CORRIENTE', 1000.00, 1000.00, TRUE, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insertar movimientos
INSERT INTO MOVIMIENTOS (cuenta_id, tipo_movimiento, valor, eliminado, created_at, updated_at)
VALUES
(1, 'RETIRO', 575.00, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE CUENTAS SET saldo_disponible = 1425.00 WHERE cuenta_id = 1;

INSERT INTO MOVIMIENTOS (cuenta_id, tipo_movimiento, valor, eliminado, created_at, updated_at)
VALUES
(2, 'DEPOSITO', 600.00, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE CUENTAS SET saldo_disponible = 700.00 WHERE cuenta_id = 2;

INSERT INTO MOVIMIENTOS (cuenta_id, tipo_movimiento, valor, eliminado, created_at, updated_at)
VALUES
(3, 'DEPOSITO', 150.00, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE CUENTAS SET saldo_disponible = 150.00 WHERE cuenta_id = 3;

INSERT INTO MOVIMIENTOS (cuenta_id, tipo_movimiento, valor, eliminado, created_at, updated_at)
VALUES
(4, 'RETIRO', 540.00, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

UPDATE CUENTAS SET saldo_disponible = 0.00 WHERE cuenta_id = 4;

