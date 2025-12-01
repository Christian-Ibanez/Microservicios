-- Script SQL para insertar datos de prueba en la base de datos
-- Ejecutar este script en phpMyAdmin después de que la aplicación haya creado las tablas

-- DESCUENTOS
INSERT INTO descuentos_codigo (id, codigo, porcentaje, descripcion, activo, fecha_creacion) VALUES 
('1', 'DUOC2024', 10, 'Descuento para estudiantes DUOC', true, NOW()),
('2', 'NAVIDAD2024', 15, 'Descuento especial Navidad 2024', true, NOW()),
('3', 'BIENVENIDA', 5, 'Bienvenida para nuevos clientes', true, NOW());

-- PRODUCTOS
INSERT INTO productos (id, codigo, nombre, descripcion, precio, categoria, stock, es_personalizable, imagen, fecha_creacion, ultima_actualizacion) VALUES 
('PROD-TC001', 'TC001', 'Torta Cuadrada de Chocolate', 'Deliciosa torta cuadrada de chocolate con capas de ganache y decoración especial', 45000, 'Tortas Cuadradas', 10, true, 'tc001.jpg', NOW(), NOW()),
('PROD-TC002', 'TC002', 'Torta Cuadrada de Vainilla', 'Torta cuadrada de vainilla con frutos rojos y crema chantilly', 40000, 'Tortas Cuadradas', 8, true, 'tc002.jpg', NOW(), NOW()),
('PROD-CIRC001', 'CIRC001', 'Torta Circular de Chocolate', 'Torta redonda de chocolate con cobertura de ganache', 50000, 'Tortas Circulares', 5, true, 'circ001.jpg', NOW(), NOW()),
('PROD-CIRC002', 'CIRC002', 'Torta Circular de Fresa', 'Torta redonda con fresas frescas y crema pastelera', 55000, 'Tortas Circulares', 6, true, 'circ002.jpg', NOW(), NOW()),
('PROD-PI001', 'PI001', 'Brownie de Chocolate', 'Brownie casero de chocolate oscuro con nueces', 8000, 'Postres Individuales', 30, false, 'pi001.jpg', NOW(), NOW()),
('PROD-PI002', 'PI002', 'Tarta de Limón', 'Postre individual de limón con merengue', 7500, 'Postres Individuales', 25, false, 'pi002.jpg', NOW(), NOW()),
('PROD-SA001', 'SA001', 'Torta Sin Azúcar de Chocolate', 'Torta apta para diabéticos, sin azúcar añadido', 52000, 'Productos Sin Azúcar', 4, true, 'sa001.jpg', NOW(), NOW()),
('PROD-SG001', 'SG001', 'Torta Sin Gluten', 'Torta celiaca de chocolate sin gluten', 48000, 'Productos Sin Gluten', 3, true, 'sg001.jpg', NOW(), NOW()),
('PROD-VEG001', 'VEG001', 'Torta Vegana de Chocolate', 'Torta 100% vegana con ingredientes naturales', 50000, 'Productos Vegana', 5, true, 'veg001.jpg', NOW(), NOW()),
('PROD-ESP001', 'ESP001', 'Torta Promoción Especial', 'Torta especial con decoraciones elaboradas', 65000, 'Tortas Especiales', 2, true, 'esp001.jpg', NOW(), NOW());

-- USUARIOS (contraseñas con bcrypt - 'password123')
INSERT INTO usuarios (id, email, password, nombre, telefono, direccion, rol, descuento_especial, es_duoc, fecha_registro, ultima_actualizacion) VALUES 
('USER-001', 'admin@pasteleria.com', '$2a$10$dXj3SW6G7P50eS3BQOiQ7OJVZ0vRXlFN2xaJ8.C1.0vQ7zZnJJAzC', 'Administrador', '912345678', 'Calle Principal 1', 'ADMIN', 0, false, NOW(), NOW()),
('USER-002', 'cliente@example.com', '$2a$10$dXj3SW6G7P50eS3BQOiQ7OJVZ0vRXlFN2xaJ8.C1.0vQ7zZnJJAzC', 'Juan Pérez', '987654321', 'Calle Principal 123', 'USER', 0, false, NOW(), NOW()),
('USER-003', 'duoc@example.com', '$2a$10$dXj3SW6G7P50eS3BQOiQ7OJVZ0vRXlFN2xaJ8.C1.0vQ7zZnJJAzC', 'María García', '988776655', 'Avenida Central 456', 'USER', 10, true, NOW(), NOW());

-- DIRECCIONES DE ENTREGA
INSERT INTO direcciones_entrega (id, usuario_id, direccion) VALUES 
('DIR-001', 'USER-002', 'Calle Principal 123, Depto 5'),
('DIR-002', 'USER-002', 'Calle Secundaria 456'),
('DIR-003', 'USER-003', 'Avenida Central 456, Casa 10');

-- NOTAS IMPORTANTES:
-- 1. La contraseña es 'password123' (encriptada con BCrypt)
-- 2. Cambiar IDs por UUIDs reales si es necesario
-- 3. Los emails deben ser únicos
-- 4. El usuario 'admin@pasteleria.com' tiene rol ADMIN
