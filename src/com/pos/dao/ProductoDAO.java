package com.pos.dao;

import com.pos.database.DatabaseConnection;
import com.pos.model.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public boolean registrar(Producto producto) {
        String query = "INSERT INTO productos (nombre, codigo_barras, id_categoria, precio, stock) VALUES (?, ?, ?, ?, ?)";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getCodigoBarras());
            ps.setInt(3, producto.getIdCategoria());
            ps.setDouble(4, producto.getPrecio());
            ps.setInt(5, producto.getStock());
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar producto: " + e.getMessage());
            return false;
        }
    }

    public List<Producto> listarBusqueda(String valor) {
        List<Producto> lista = new ArrayList<>();
        // Hacemos JOIN con categorías para traer el nombre de la categoría
        String query = "SELECT p.*, c.nombre AS nombre_cat FROM productos p " +
                       "INNER JOIN categorias c ON p.id_categoria = c.id " +
                       "WHERE p.nombre ILIKE ? OR p.codigo_barras ILIKE ? " +
                       "ORDER BY p.id ASC";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            String filtro = "%" + valor + "%";
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Producto p = new Producto();
                p.setId(rs.getInt("id"));
                p.setNombre(rs.getString("nombre"));
                p.setCodigoBarras(rs.getString("codigo_barras"));
                p.setIdCategoria(rs.getInt("id_categoria"));
                p.setNombreCategoria(rs.getString("nombre_cat"));
                p.setPrecio(rs.getDouble("precio"));
                p.setStock(rs.getInt("stock"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar productos: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Producto producto) {
        String query = "UPDATE productos SET nombre=?, codigo_barras=?, id_categoria=?, precio=?, stock=? WHERE id=?";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getCodigoBarras());
            ps.setInt(3, producto.getIdCategoria());
            ps.setDouble(4, producto.getPrecio());
            ps.setInt(5, producto.getStock());
            ps.setInt(6, producto.getId());
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar producto: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        String query = "DELETE FROM productos WHERE id = ?";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar producto: " + e.getMessage());
            return false;
        }
    }

    // Método especial para el Punto de Venta (Búsqueda exacta por código de barras)
    public Producto buscarPorCodigoBarras(String codigo) {
        Producto p = null;
        String query = "SELECT p.*, c.nombre AS nombre_cat FROM productos p " +
                       "INNER JOIN categorias c ON p.id_categoria = c.id " +
                       "WHERE p.codigo_barras = ?";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                p = new Producto();
                p.setId(rs.getInt("id"));
                p.setNombre(rs.getString("nombre"));
                p.setCodigoBarras(rs.getString("codigo_barras"));
                p.setIdCategoria(rs.getInt("id_categoria"));
                p.setNombreCategoria(rs.getString("nombre_cat"));
                p.setPrecio(rs.getDouble("precio"));
                p.setStock(rs.getInt("stock"));
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar producto por código de barras: " + e.getMessage());
        }
        return p;
    }
}
