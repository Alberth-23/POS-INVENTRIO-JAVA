package com.pos.dao;

import com.pos.database.DatabaseConnection;
import com.pos.model.Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public boolean registrar(Categoria categoria) {
        String query = "INSERT INTO categorias (nombre) VALUES (?)";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setString(1, categoria.getNombre());
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.err.println("Error al registrar categoría: " + e.getMessage());
            return false;
        }
    }

    public List<Categoria> listarBusqueda(String valor) {
        List<Categoria> lista = new ArrayList<>();
        String query = "SELECT * FROM categorias WHERE nombre ILIKE ? ORDER BY id ASC";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setString(1, "%" + valor + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Categoria c = new Categoria();
                c.setId(rs.getInt("id"));
                c.setNombre(rs.getString("nombre"));
                lista.add(c);
            }
        } catch (SQLException e) {
            System.err.println("Error al listar categorías: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Categoria categoria) {
        String query = "UPDATE categorias SET nombre = ? WHERE id = ?";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setString(1, categoria.getNombre());
            ps.setInt(2, categoria.getId());
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar categoría: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int id) {
        // Fallará si la categoría está en uso por algún producto gracias a RESTRICT en la DB.
        String query = "DELETE FROM categorias WHERE id = ?";
        Connection con = DatabaseConnection.getConnection();
        try (PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setInt(1, id);
            int filasAfectadas = ps.executeUpdate();
            return filasAfectadas > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar categoría (puede estar en uso): " + e.getMessage());
            return false;
        }
    }
}
