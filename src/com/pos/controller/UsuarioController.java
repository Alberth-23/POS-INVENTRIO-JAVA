package com.pos.controller;

import com.pos.dao.UsuarioDAO;
import com.pos.model.Usuario;
import com.pos.view.UsuarioView;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class UsuarioController implements ActionListener {
    
    private Usuario model;
    private UsuarioDAO dao;
    private UsuarioView view;

    public UsuarioController(Usuario model, UsuarioDAO dao, UsuarioView view) {
        this.model = model;
        this.dao = dao;
        this.view = view;
        
        this.view.btnGuardar.addActionListener(this);
        this.view.btnActualizar.addActionListener(this);
        this.view.btnEliminar.addActionListener(this);
        this.view.btnLimpiar.addActionListener(this);
        Listar("");

        // Activar el autocompletado de la tabla al hacer clic
        this.view.tablaUsuarios.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaAt = view.tablaUsuarios.rowAtPoint(e.getPoint());
                view.txtId.setText(view.tablaUsuarios.getValueAt(filaAt, 0).toString());
                view.txtNombre.setText(view.tablaUsuarios.getValueAt(filaAt, 1).toString());
                view.txtUsername.setText(view.tablaUsuarios.getValueAt(filaAt, 2).toString());
                view.txtPassword.setText(view.tablaUsuarios.getValueAt(filaAt, 3).toString());
                view.cbxRol.setSelectedItem(view.tablaUsuarios.getValueAt(filaAt, 4).toString());
            }
        });

        // Búsqueda en tiempo real
        this.view.txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { Listar(view.txtBuscar.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { Listar(view.txtBuscar.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { Listar(view.txtBuscar.getText()); }
        });
    }

    public void limpiarCatalogo() {
        view.txtId.setText("");
        view.txtNombre.setText("");
        view.txtUsername.setText("");
        view.txtPassword.setText("");
        view.cbxRol.setSelectedIndex(0);
    }

    public void Listar(String valorBusqueda) {
        List<Usuario> usuarios = dao.listarBusqueda(valorBusqueda);
        view.modeloTabla.setRowCount(0); // Limpiar la tabla
        for (Usuario u : usuarios) {
            view.modeloTabla.addRow(new Object[]{u.getId(), u.getNombre(), u.getUsername(), u.getPassword(), u.getRol()});
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.btnGuardar) {
            if (view.txtNombre.getText().trim().isEmpty() || view.txtUsername.getText().trim().isEmpty() || 
                view.txtPassword.getPassword().length == 0 || view.cbxRol.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(null, "Debe completar todos los campos.");
                return;
            }
            model.setNombre(view.txtNombre.getText().trim());
            model.setUsername(view.txtUsername.getText().trim());
            model.setPassword(String.valueOf(view.txtPassword.getPassword()));
            model.setRol(view.cbxRol.getSelectedItem().toString());

            if (dao.registrar(model)) {
                JOptionPane.showMessageDialog(null, "Usuario registrado con éxito.");
                limpiarCatalogo();
                Listar("");
            } else {
                JOptionPane.showMessageDialog(null, "Error al registrar (el nombre de usuario podría estar en uso).");
            }
        } 
        else if (e.getSource() == view.btnActualizar) {
            if (view.txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Seleccione un usuario de la tabla primero.");
                return;
            }
            model.setId(Integer.parseInt(view.txtId.getText()));
            model.setNombre(view.txtNombre.getText().trim());
            model.setUsername(view.txtUsername.getText().trim());
            model.setPassword(String.valueOf(view.txtPassword.getPassword()));
            model.setRol(view.cbxRol.getSelectedItem().toString());
            
            if (dao.actualizar(model)) {
                JOptionPane.showMessageDialog(null, "Usuario actualizado con éxito.");
                limpiarCatalogo();
                Listar("");
            }
        } 
        else if (e.getSource() == view.btnEliminar) {
            if (view.txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Seleccione un usuario para eliminar.");
                return;
            }
            int id = Integer.parseInt(view.txtId.getText());
            int confirmar = JOptionPane.showConfirmDialog(null, "¿Está seguro de eliminar este usuario?");
            
            if (confirmar == JOptionPane.YES_OPTION) {
                if (dao.eliminar(id)) {
                    JOptionPane.showMessageDialog(null, "Usuario eliminado.");
                    limpiarCatalogo();
                    Listar("");
                } else {
                    JOptionPane.showMessageDialog(null, "Error al eliminar usuario.");
                }
            }
        } 
        else if (e.getSource() == view.btnLimpiar) {
            limpiarCatalogo();
        }
    }
}
