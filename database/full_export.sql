-- ==========================================
-- SCRIPT DE EXPORTACIÓN TOTAL (POSTGRESQL)
-- ==========================================
-- 1. CREA LA BASE DE DATOS (Ejecutar esto primero por separado)
-- CREATE DATABASE pos_inventario;

-- 2. CONFIGURACIÓN DE USUARIO Y PERMISOS
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_user WHERE usename = 'pos_user') THEN
        CREATE USER pos_user WITH PASSWORD '123456';
    ELSE
        ALTER USER pos_user WITH PASSWORD '123456';
    END IF;
END
$$;

-- 3. TABLAS BASE
CREATE TABLE IF NOT EXISTS categorias (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS productos (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(200) NOT NULL,
    codigo_barras VARCHAR(100) NOT NULL UNIQUE,
    id_categoria INT NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    FOREIGN KEY (id_categoria) REFERENCES categorias(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('administrador', 'vendedor'))
);

CREATE TABLE IF NOT EXISTS ventas (
    id SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    fecha TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    tipo_documento VARCHAR(20) DEFAULT 'BOLETA' CHECK (tipo_documento IN ('BOLETA', 'FACTURA')),
    metodo_pago VARCHAR(20) DEFAULT 'EFECTIVO' CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA', 'YAPE')),
    num_referencia VARCHAR(50),
    cliente_doc VARCHAR(20),
    cliente_nombre VARCHAR(150),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS detalle_ventas (
    id SERIAL PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_venta) REFERENCES ventas(id) ON DELETE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES productos(id) ON DELETE RESTRICT
);

-- 4. DATOS INICIALES
INSERT INTO usuarios (nombre, username, password, rol) 
VALUES ('Administrador General', 'admin', 'admin', 'administrador')
ON CONFLICT (username) DO UPDATE SET username = EXCLUDED.username;

-- 5. PERMISOS FINALES
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO pos_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO pos_user;
ALTER DATABASE pos_inventario OWNER TO pos_user;
