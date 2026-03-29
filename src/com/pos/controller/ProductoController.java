package com.pos.controller;

import com.pos.dao.CategoriaDAO;
import com.pos.dao.ProductoDAO;
import com.pos.model.Categoria;
import com.pos.model.Producto;
import com.pos.view.ProductoView;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ProductoController implements ActionListener {
    
    private Producto model;
    private ProductoDAO dao;
    private ProductoView view;

    public ProductoController(Producto model, ProductoDAO dao, ProductoView view) {
        this.model = model;
        this.dao = dao;
        this.view = view;
        
        cargarCategorias();
        
        this.view.btnGuardar.addActionListener(this);
        this.view.btnActualizar.addActionListener(this);
        this.view.btnEliminar.addActionListener(this);
        this.view.btnLimpiar.addActionListener(this);
        Listar("");

        this.view.tablaProductos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int filaAt = view.tablaProductos.rowAtPoint(e.getPoint());
                if (filaAt > -1) {
                    view.txtId.setText(view.tablaProductos.getValueAt(filaAt, 0).toString());
                    view.txtCodigo.setText(view.tablaProductos.getValueAt(filaAt, 1).toString());
                    view.txtNombre.setText(view.tablaProductos.getValueAt(filaAt, 2).toString());
                    
                    String nombreCat = view.tablaProductos.getValueAt(filaAt, 3).toString();
                    for (int i = 0; i < view.cbxCategoria.getItemCount(); i++) {
                        if (view.cbxCategoria.getItemAt(i).getNombre().equals(nombreCat)) {
                            view.cbxCategoria.setSelectedIndex(i);
                            break;
                        }
                    }
                    
                    view.txtPrecio.setText(view.tablaProductos.getValueAt(filaAt, 4).toString());
                    view.txtStock.setText(view.tablaProductos.getValueAt(filaAt, 5).toString());
                }
            }
        });

        this.view.txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { Listar(view.txtBuscar.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { Listar(view.txtBuscar.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { Listar(view.txtBuscar.getText()); }
        });
    }

    private void cargarCategorias() {
        CategoriaDAO daoCat = new CategoriaDAO();
        List<Categoria> list = daoCat.listarBusqueda("");
        view.cbxCategoria.removeAllItems();
        for (Categoria c : list) {
            view.cbxCategoria.addItem(c);
        }
    }

    public void limpiarCatalogo() {
        view.txtId.setText("");
        view.txtNombre.setText("");
        view.txtCodigo.setText("");
        view.txtPrecio.setText("");
        view.txtStock.setText("");
        view.cbxCategoria.setSelectedIndex(0);
    }

    public void Listar(String valorBusqueda) {
        List<Producto> lista = dao.listarBusqueda(valorBusqueda);
        view.modeloTabla.setRowCount(0);
        for (Producto p : lista) {
            view.modeloTabla.addRow(new Object[]{
                p.getId(), p.getCodigoBarras(), p.getNombre(), p.getNombreCategoria(), p.getPrecio(), p.getStock()
            });
        }
    }

    private boolean validarCampos() {
        if (view.txtNombre.getText().trim().isEmpty() || view.txtCodigo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Escriba un nombre y un código de barras para el producto.");
            return false;
        }
        try {
            Double.parseDouble(view.txtPrecio.getText().trim());
            Integer.parseInt(view.txtStock.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Asegúrese de escribir números válidos para Precio (ej: 0.00) y Stock (ej: 5).");
            return false;
        }
        return true;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.btnGuardar) {
            if (!validarCampos()) return;
            
            model.setNombre(view.txtNombre.getText().trim());
            model.setCodigoBarras(view.txtCodigo.getText().trim());
            model.setPrecio(Double.parseDouble(view.txtPrecio.getText().trim()));
            model.setStock(Integer.parseInt(view.txtStock.getText().trim()));
            
            Categoria catSeleccionada = (Categoria) view.cbxCategoria.getSelectedItem();
            if (catSeleccionada != null) {
                model.setIdCategoria(catSeleccionada.getId());
            }

            if (dao.registrar(model)) {
                JOptionPane.showMessageDialog(null, "Producto guardado con éxito.");
                limpiarCatalogo();
                Listar("");
            } else {
                JOptionPane.showMessageDialog(null, "Error al guardar (revise si el código de barras ya existe).");
            }
        } 
        else if (e.getSource() == view.btnActualizar) {
            if (view.txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Seleccione un producto de la tabla primero.");
                return;
            }
            if (!validarCampos()) return;
            
            model.setId(Integer.parseInt(view.txtId.getText()));
            model.setNombre(view.txtNombre.getText().trim());
            model.setCodigoBarras(view.txtCodigo.getText().trim());
            model.setPrecio(Double.parseDouble(view.txtPrecio.getText().trim()));
            model.setStock(Integer.parseInt(view.txtStock.getText().trim()));
            
            Categoria catSeleccionada = (Categoria) view.cbxCategoria.getSelectedItem();
            if (catSeleccionada != null) {
                model.setIdCategoria(catSeleccionada.getId());
            }
            
            if (dao.actualizar(model)) {
                JOptionPane.showMessageDialog(null, "Producto actualizado con éxito.");
                limpiarCatalogo();
                Listar("");
            }
        } 
        else if (e.getSource() == view.btnEliminar) {
            if (view.txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Seleccione un producto para eliminar.");
                return;
            }
            int id = Integer.parseInt(view.txtId.getText());
            int confirmar = JOptionPane.showConfirmDialog(null, "¿Está seguro de eliminar este producto?");
            
            if (confirmar == JOptionPane.YES_OPTION) {
                if (dao.eliminar(id)) {
                    JOptionPane.showMessageDialog(null, "Producto eliminado.");
                    limpiarCatalogo();
                    Listar("");
                } else {
                    JOptionPane.showMessageDialog(null, "No se puede eliminar (el producto puede estar en uso en ventas previas).");
                }
            }
        } 
        else if (e.getSource() == view.btnLimpiar) {
            limpiarCatalogo();
        }
    }
}
