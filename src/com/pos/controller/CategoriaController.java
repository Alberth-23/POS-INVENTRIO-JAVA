package com.pos.controller;

import com.pos.dao.CategoriaDAO;
import com.pos.model.Categoria;
import com.pos.view.CategoriaView;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class CategoriaController implements ActionListener {
    
    private Categoria model;
    private CategoriaDAO dao;
    private CategoriaView view;

    public CategoriaController(Categoria model, CategoriaDAO dao, CategoriaView view) {
        this.model = model;
        this.dao = dao;
        this.view = view;
        
        this.view.btnGuardar.addActionListener(this);
        this.view.btnActualizar.addActionListener(this);
        this.view.btnEliminar.addActionListener(this);
        this.view.btnLimpiar.addActionListener(this);
        Listar("");

        // Activar el autocompletado de la tabla al hacer clic
        this.view.tablaCategorias.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaAt = view.tablaCategorias.rowAtPoint(e.getPoint());
                view.txtId.setText(view.tablaCategorias.getValueAt(filaAt, 0).toString());
                view.txtNombre.setText(view.tablaCategorias.getValueAt(filaAt, 1).toString());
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
    }

    public void Listar(String valorBusqueda) {
        List<Categoria> categorias = dao.listarBusqueda(valorBusqueda);
        view.modeloTabla.setRowCount(0); // Limpiar la tabla
        for (Categoria c : categorias) {
            view.modeloTabla.addRow(new Object[]{c.getId(), c.getNombre()});
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.btnGuardar) {
            if (view.txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Escriba un nombre para la categoría.");
                return;
            }
            model.setNombre(view.txtNombre.getText().trim());
            if (dao.registrar(model)) {
                JOptionPane.showMessageDialog(null, "Categoría guardada con éxito.");
                limpiarCatalogo();
                Listar("");
            } else {
                JOptionPane.showMessageDialog(null, "Error al guardar (revise si el nombre ya existe).");
            }
        } 
        else if (e.getSource() == view.btnActualizar) {
            if (view.txtId.getText().isEmpty() || view.txtNombre.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Seleccione una categoría de la tabla primero.");
                return;
            }
            model.setId(Integer.parseInt(view.txtId.getText()));
            model.setNombre(view.txtNombre.getText().trim());
            
            if (dao.actualizar(model)) {
                JOptionPane.showMessageDialog(null, "Categoría actualizada con éxito.");
                limpiarCatalogo();
                Listar("");
            }
        } 
        else if (e.getSource() == view.btnEliminar) {
            if (view.txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Seleccione una categoría para eliminar.");
                return;
            }
            int id = Integer.parseInt(view.txtId.getText());
            int confirmar = JOptionPane.showConfirmDialog(null, "¿Está seguro de eliminar esta categoría?");
            
            if (confirmar == JOptionPane.YES_OPTION) {
                if (dao.eliminar(id)) {
                    JOptionPane.showMessageDialog(null, "Categoría eliminada.");
                    limpiarCatalogo();
                    Listar("");
                } else {
                    JOptionPane.showMessageDialog(null, "No se puede eliminar (revise si no tiene productos asociados).");
                }
            }
        } 
        else if (e.getSource() == view.btnLimpiar) {
            limpiarCatalogo();
        }
    }
}
