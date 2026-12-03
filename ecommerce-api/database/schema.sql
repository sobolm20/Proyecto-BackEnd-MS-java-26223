CREATE DATABASE IF NOT EXISTS ecommerce CHARACTER SET utf8mb4;
USE ecommerce;

CREATE TABLE IF NOT EXISTS productos (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    tipo              VARCHAR(20)  NOT NULL,
    nombre            VARCHAR(100) NOT NULL,
    precio            DOUBLE       NOT NULL,
    stock             INT          NOT NULL,
    activo            BIT          NOT NULL,
    volumen_litros    DOUBLE       NULL,
    fecha_vencimiento DATE         NULL,
    CONSTRAINT chk_producto_precio CHECK (precio > 0),
    CONSTRAINT chk_producto_stock  CHECK (stock >= 0)
);

CREATE TABLE IF NOT EXISTS pedidos (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    cliente VARCHAR(100) NOT NULL,
    fecha   DATETIME(6)  NOT NULL,
    estado  VARCHAR(20)  NOT NULL
);

CREATE TABLE IF NOT EXISTS lineas_pedido (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id       INT          NOT NULL,
    producto_id     INT          NOT NULL,
    nombre_producto VARCHAR(100) NOT NULL,
    precio_unitario DOUBLE       NOT NULL,
    cantidad        INT          NOT NULL,
    CONSTRAINT fk_linea_pedido   FOREIGN KEY (pedido_id)   REFERENCES pedidos(id),
    CONSTRAINT fk_linea_producto FOREIGN KEY (producto_id) REFERENCES productos(id),
    CONSTRAINT chk_linea_cantidad CHECK (cantidad > 0)
);
