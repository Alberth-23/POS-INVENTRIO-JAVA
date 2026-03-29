package com.pos.dao;

import com.pos.database.DatabaseConnection;
import com.pos.model.DetalleVenta;
import com.pos.model.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class VentaDAO {

    public boolean procesarVenta(Venta venta, List<DetalleVenta> detalles) {
        Connection con = DatabaseConnection.getConnection();
        boolean exito = false;
        
        try {
            // Iniciar Transacción
            con.setAutoCommit(false);
            
            // 1. Insertar Venta
            String queryVenta = "INSERT INTO ventas (id_usuario, total, tipo_documento, metodo_pago, num_referencia, cliente_doc, cliente_nombre) " +
                               "VALUES (?, ?, ?, ?, ?, ?, ?)";
            // Statement.RETURN_GENERATED_KEYS nos permite obtener el ID autoincremental que PostgreSQL acaba de crear
            PreparedStatement psVenta = con.prepareStatement(queryVenta, Statement.RETURN_GENERATED_KEYS);
            psVenta.setInt(1, venta.getIdUsuario());
            psVenta.setDouble(2, venta.getTotal());
            psVenta.setString(3, venta.getTipoDocumento());
            psVenta.setString(4, venta.getMetodoPago());
            psVenta.setString(5, venta.getNumReferencia());
            psVenta.setString(6, venta.getClienteDoc());
            psVenta.setString(7, venta.getClienteNombre());
            psVenta.executeUpdate();
            
            ResultSet rsVenta = psVenta.getGeneratedKeys();
            int idVentaGenerada = 0;
            if (rsVenta.next()) {
                // En PostgreSQL, getInt(1) devuelve la primera columna de la key generada
                idVentaGenerada = rsVenta.getInt(1); 
            }
            
            // 2. Insertar Detalles y Actualizar Stock
            String queryDetalle = "INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
            String queryStock = "UPDATE productos SET stock = stock - ? WHERE id = ?";
            
            PreparedStatement psDetalle = con.prepareStatement(queryDetalle);
            PreparedStatement psStock = con.prepareStatement(queryStock);
            
            for (DetalleVenta dv : detalles) {
                // Insertar detalle
                psDetalle.setInt(1, idVentaGenerada);
                psDetalle.setInt(2, dv.getIdProducto());
                psDetalle.setInt(3, dv.getCantidad());
                psDetalle.setDouble(4, dv.getPrecioUnitario());
                psDetalle.setDouble(5, dv.getSubtotal());
                psDetalle.executeUpdate();
                
                // Restar stock
                psStock.setInt(1, dv.getCantidad());
                psStock.setInt(2, dv.getIdProducto());
                psStock.executeUpdate();
            }
            
            // Si todo salió bien, ejecutar Commit
            con.commit();
            exito = true;
            
        } catch (SQLException e) {
            System.err.println("Error en transacción de venta: " + e.getMessage());
            try {
                // Si algo falló, deshacer todo
                con.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            try {
                con.setAutoCommit(true); // Restaurar comportamiento por defecto
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        
        return exito;
    }
    public int obtenerSiguienteCorrelativo(String tipoDocumento) {
        Connection con = DatabaseConnection.getConnection();
        int siguiente = 1;
        try {
            String query = "SELECT COUNT(*) FROM ventas WHERE tipo_documento = ?";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, tipoDocumento);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                siguiente = rs.getInt(1) + 1;
            }
        } catch (SQLException e) {
            System.err.println("Error obteniendo correlativo: " + e.getMessage());
        }
        return siguiente;
    }
}
