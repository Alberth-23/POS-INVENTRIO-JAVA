package com.pos.view;

import com.pos.model.Categoria;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProductoView extends JPanel {
    
    public JTextField txtId;
    public JTextField txtNombre;
    public JTextField txtCodigo;
    public JTextField txtPrecio;
    public JTextField txtStock;
    public JComboBox<Categoria> cbxCategoria;
    
    public JTextField txtBuscar;
    
    public JButton btnGuardar;
    public JButton btnActualizar;
    public JButton btnEliminar;
    public JButton btnLimpiar;
    
    public JTable tablaProductos;
    public DefaultTableModel modeloTabla;

    public ProductoView() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        // -- Panel Izquierdo: Formulario --
        JPanel panelIzquierdo = new JPanel(new BorderLayout(15, 15));
        panelIzquierdo.setPreferredSize(new Dimension(320, 0));
        panelIzquierdo.setBackground(Color.WHITE);
        panelIzquierdo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder("Datos del Producto"),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel formPanel = new JPanel(new GridLayout(12, 1, 4, 4));
        formPanel.setBackground(Color.WHITE);

        formPanel.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Abreviación/Nombre:"));
        txtNombre = new JTextField();
        txtNombre.putClientProperty("JTextField.placeholderText", "Ej. Coca Cola 3L");
        formPanel.add(txtNombre);

        formPanel.add(new JLabel("Código de Barras:"));
        txtCodigo = new JTextField();
        txtCodigo.putClientProperty("JTextField.placeholderText", "Ej. 7751234...");
        formPanel.add(txtCodigo);
        
        formPanel.add(new JLabel("Precio (0.00):"));
        txtPrecio = new JTextField();
        txtPrecio.putClientProperty("JTextField.placeholderText", "Ej. 12.50");
        formPanel.add(txtPrecio);
        
        formPanel.add(new JLabel("Stock Inicial:"));
        txtStock = new JTextField();
        txtStock.putClientProperty("JTextField.placeholderText", "Ej. 100");
        formPanel.add(txtStock);
        
        formPanel.add(new JLabel("Categoría:"));
        cbxCategoria = new JComboBox<>();
        formPanel.add(cbxCategoria);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8)); // Mayor espaciado
        btnPanel.setBackground(Color.WHITE);
        
        btnGuardar = new JButton("Guardar");
        btnGuardar.setBackground(new Color(46, 204, 113));
        btnGuardar.setForeground(Color.WHITE);
        
        btnActualizar = new JButton("Actualizar");
        btnActualizar.setBackground(new Color(52, 152, 219));
        btnActualizar.setForeground(Color.WHITE);
        
        btnEliminar = new JButton("Eliminar");
        btnEliminar.setBackground(new Color(231, 76, 60));
        btnEliminar.setForeground(Color.WHITE);
        
        btnLimpiar = new JButton("Limpiar");
        
        btnPanel.add(btnGuardar);
        btnPanel.add(btnActualizar);
        btnPanel.add(btnEliminar);
        btnPanel.add(btnLimpiar);

        panelIzquierdo.add(formPanel, BorderLayout.NORTH);
        panelIzquierdo.add(btnPanel, BorderLayout.SOUTH);

        add(panelIzquierdo, BorderLayout.WEST);

        // -- Panel Derecho: Tabla --
        JPanel panelDerecho = new JPanel(new BorderLayout(10, 10));
        panelDerecho.setBackground(Color.WHITE);
        
        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.add(new JLabel("Buscar por nombre o código:"));
        txtBuscar = new JTextField(25);
        panelBusqueda.add(txtBuscar);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Cód. Barras", "Nombre", "Categoría", "Precio", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaProductos = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaProductos);

        panelDerecho.add(panelBusqueda, BorderLayout.NORTH);
        panelDerecho.add(scrollTabla, BorderLayout.CENTER);

        add(panelDerecho, BorderLayout.CENTER);
    }
}
