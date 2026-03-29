package com.pos.dao;

import com.pos.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReporteDAO {

    // 1. Obtener suma total de las ventas de hoy
    public double obtenerVentasDelDia() {
        double total = 0.0;
        // PostgreSQL: DATE(fecha) = CURRENT_DATE
        String query = "SELECT COALESCE(SUM(total), 0) AS ventas_hoy FROM ventas WHERE DATE(fecha) = CURRENT_DATE";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            
            if (rs.next()) {
                total = rs.getDouble("ventas_hoy");
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener ventas del día: " + e.getMessage());
        }
        return total;
    }

    // 2. Historial de las transacciones (Todas) ordenadas de la más reciente a la más vieja
    public List<Map<String, Object>> listarHistorialVentas() {
        List<Map<String, Object>> historial = new ArrayList<>();
        String query = "SELECT v.id, u.nombre AS vendedor, v.total, v.fecha " +
                       "FROM ventas v INNER JOIN usuarios u ON v.id_usuario = u.id " +
                       "ORDER BY v.fecha DESC";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
             
            while (rs.next()) {
                Map<String, Object> venta = new HashMap<>();
                venta.put("id", rs.getInt("id"));
                venta.put("vendedor", rs.getString("vendedor"));
                venta.put("total", rs.getDouble("total"));
                venta.put("fecha", rs.getTimestamp("fecha"));
                historial.add(venta);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar historial de ventas: " + e.getMessage());
        }
        return historial;
    }

    // 3. Productos que están a punto de agotarse
    public List<Map<String, Object>> listarProductosBajoStock(int limite) {
        List<Map<String, Object>> productos = new ArrayList<>();
        String query = "SELECT codigo_barras, nombre, stock FROM productos WHERE stock <= ? ORDER BY stock ASC";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setInt(1, limite);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Map<String, Object> prod = new HashMap<>();
                prod.put("codigo_barras", rs.getString("codigo_barras"));
                prod.put("nombre", rs.getString("nombre"));
                prod.put("stock", rs.getInt("stock"));
                productos.add(prod);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener productos bajo stock: " + e.getMessage());
        }
        return productos;
    }
    // 4. Ventas por hora (Hoy) - Para gráfico de líneas
    public Map<Integer, Double> obtenerVentasPorHora() {
        Map<Integer, Double> datos = new HashMap<>();
        String query = "SELECT EXTRACT(HOUR FROM fecha) as hora, SUM(total) as total_ventas " +
                       "FROM ventas WHERE DATE(fecha) = CURRENT_DATE " +
                       "GROUP BY hora ORDER BY hora ASC";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                datos.put(rs.getInt("hora"), rs.getDouble("total_ventas"));
            }
        } catch (SQLException e) {
            System.err.println("Error en ventas por hora: " + e.getMessage());
        }
        return datos;
    }

    // 5. Ventas por categoría - Para gráfico de pastel
    public Map<String, Double> obtenerVentasPorCategoria() {
        Map<String, Double> datos = new HashMap<>();
        String query = "SELECT c.nombre, SUM(dv.subtotal) as total " +
                       "FROM detalle_ventas dv " +
                       "INNER JOIN productos p ON dv.id_producto = p.id " +
                       "INNER JOIN categorias c ON p.id_categoria = c.id " +
                       "GROUP BY c.nombre";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                datos.put(rs.getString("nombre"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            System.err.println("Error en ventas por categoría: " + e.getMessage());
        }
        return datos;
    }

    // 6. Top 5 productos más vendidos - Para gráfico de barras
    public Map<String, Integer> obtenerTopProductos(int top) {
        Map<String, Integer> datos = new HashMap<>();
        String query = "SELECT p.nombre, SUM(dv.cantidad) as total_vendido " +
                       "FROM detalle_ventas dv " +
                       "INNER JOIN productos p ON dv.id_producto = p.id " +
                       "GROUP BY p.nombre ORDER BY total_vendido DESC LIMIT ?";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, top);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                datos.put(rs.getString("nombre"), rs.getInt("total_vendido"));
            }
        } catch (SQLException e) {
            System.err.println("Error en top productos: " + e.getMessage());
        }
        return datos;
    }
}
