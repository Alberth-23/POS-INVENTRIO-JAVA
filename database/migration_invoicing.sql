-- Migración: Facturación y Métodos de Pago
-- Agregar columnas necesarias a la tabla de ventas

ALTER TABLE ventas ADD COLUMN IF NOT EXISTS tipo_documento VARCHAR(20) DEFAULT 'BOLETA' CHECK (tipo_documento IN ('BOLETA', 'FACTURA'));
ALTER TABLE ventas ADD COLUMN IF NOT EXISTS metodo_pago VARCHAR(20) DEFAULT 'EFECTIVO' CHECK (metodo_pago IN ('EFECTIVO', 'TARJETA', 'YAPE'));
ALTER TABLE ventas ADD COLUMN IF NOT EXISTS num_referencia VARCHAR(50);
ALTER TABLE ventas ADD COLUMN IF NOT EXISTS cliente_doc VARCHAR(20);
ALTER TABLE ventas ADD COLUMN IF NOT EXISTS cliente_nombre VARCHAR(150);

-- Comentario para saber qué hace cada una
COMMENT ON COLUMN ventas.num_referencia IS 'Número de operación de Izipay, Visa o Yape';
