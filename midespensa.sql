DROP DATABASE IF EXISTS midespensa;
CREATE DATABASE midespensa;
USE midespensa;

-- 1. CREACIÓN DE TABLAS (Mantenemos tu estructura perfecta)
CREATE TABLE owner (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_name VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    surname VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    creation_date DATE NOT NULL
);

CREATE TABLE pantry (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    owner_id INT NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES owner(id) ON DELETE CASCADE
);

CREATE TABLE product (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    purchase_date DATE NOT NULL,
    pantry_id INT NOT NULL,
    FOREIGN KEY (pantry_id) REFERENCES pantry(id) ON DELETE CASCADE
);

-- 2. INSERTAR USUARIOS
-- Admin (para la parte de gestión) y Juan (para la demo de usuario)
INSERT INTO owner (user_name, name, surname, password, creation_date) VALUES 
('admin', 'Administrador', 'Sistema', 'admin123', CURDATE()),
('jperez', 'Juan', 'Pérez', '1234', '2024-01-10');

-- 3. INSERTAR DESPENSAS PARA JUAN (id 2)
INSERT INTO pantry (name, owner_id) VALUES 
('Cocina Principal', 2),
('Bodega y Trastero', 2);

-- 4. INSERTAR PRODUCTOS (Estrategia para la DEMO)
-- Despensa 1: Cocina (Para enseñar colores y buscador)
INSERT INTO product (name, quantity, purchase_date, pantry_id) VALUES 
('Arroz Bomba', 5, CURDATE(), 1),        -- VERDE (Stock alto)
('Aceite de Oliva', 1, CURDATE(), 1),    -- NARANJA (Queda poco)
('Leche Entera', 0, CURDATE(), 1),       -- ROJO (Agotado)
('Pasta Macarrones', 4, CURDATE(), 1),   -- VERDE
('Tomate Frito', 2, CURDATE(), 1),       -- NARANJA
('Cerveza Mahou', 12, CURDATE(), 1),     -- VERDE (Para buscar "Cerveza")
('Detergente Platos', 0, CURDATE(), 1);  -- ROJO

-- Despensa 2: Bodega (Para enseñar que hay diferentes espacios)
INSERT INTO product (name, quantity, purchase_date, pantry_id) VALUES 
('Vino Tinto Rioja', 3, CURDATE(), 2),
('Agua Mineral 5L', 6, CURDATE(), 2),
('Patatas Saco', 1, CURDATE(), 2);