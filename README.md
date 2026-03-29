# Sistema POS - Gestión de Ventas e Inventario

Este es un sistema de Punto de Venta (POS) e Inventario desarrollado en Java. Permite gestionar de manera eficiente las ventas diarias, el catálogo de productos, el control de stock y ofrece reportes detallados del rendimiento del negocio.

## Características Principales

*   **Punto de Venta (POS):** Interfaz ágil para cajeros con soporte para escáner de código de barras, búsqueda en catálogo y facturación (Boleta/Factura).
*   **Gestión de Productos:** Creación, edición, eliminación y búsqueda de productos con su respectivo control de stock y categorías.
*   **Dashboard Ejecutivo:** Resumen visual de la tendencia de ventas del día, distribución por categorías, top de productos más vendidos y alertas críticas de stock.
*   **Reportes:** Historial detallado de todas las transacciones recientes y monitoreo continuo de inventario que está por agotarse.
*   **Gestión de Usuarios:** Sistema de inicio de sesión con diferentes niveles de acceso.

---

## Vistas del Sistema

### 1. Iniciar Sesión
Validación segura de credenciales para acceder al sistema.
![Login](screenshots/login.png)

### 2. Dashboard - Resumen Ejecutivo
Vista general e indicadores clave de rendimiento (KPIs) en tiempo real, incluyendo gráficas y alertas de stock.
![Dashboard](screenshots/dashboard.png)

### 3. Punto de Venta (POS)
Módulo rápido de ventas con búsqueda, escáner, carrito de compras y generación de comprobantes.
![Punto de Venta](screenshots/pos.png)

### 4. Gestión de Productos
Administración completa del catálogo, precios iniciales y control de stock.
![Productos](screenshots/productos.png)

### 5. Reportes y Alertas
Historial de ventas y tickets generados junto con estado visual de los productos con bajo nivel de inventario.
![Reportes](screenshots/reportes.png)

### 6. USUARIOS Y ROLES
Gestion de usuarios y roles en el negocio
![Usuarios](screenshots/usuarios.png)

---

## Tecnologías Utilizadas

*   **Lenguaje:** Java 
*   **Base de Datos:** PostgreSQL
*   **Interfaz Gráfica:** Java Swing 

## Cómo Ejecutar el Proyecto

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Alberth-23/POS-INVENTRIO-JAVA.git
   ```
2. Configurar la base de datos (importar el script `database/full_export.sql`).
3. Ejecutar el proyecto mediante el archivo `run.sh` o compilando en tu IDE favorito.
