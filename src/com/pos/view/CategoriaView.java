package com.pos.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CategoriaView extends JPanel {
    
    public JTextField txtId;
    public JTextField txtNombre;
    public JTextField txtBuscar;
    
    public JButton btnGuardar;
    public JButton btnActualizar;
    public JButton btnEliminar;
    public JButton btnLimpiar;
    
    public JTable tablaCategorias;
    public DefaultTableModel modeloTabla;

    public CategoriaView() {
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
            BorderFactory.createTitledBorder("Datos de la Categoría"),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel formPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        formPanel.setBackground(Color.WHITE);

        formPanel.add(new JLabel("ID:"));
        txtId = new JTextField();
        txtId.setEditable(false); // ID autoincremental
        formPanel.add(txtId);

        formPanel.add(new JLabel("Nombre Categoría:"));
        txtNombre = new JTextField();
        txtNombre.setPreferredSize(new Dimension(200, 35));
        txtNombre.putClientProperty("JTextField.placeholderText", "Ej. Bebidas");
        formPanel.add(txtNombre);

        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 8, 8)); // Más espacio entre botones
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
        panelBusqueda.add(new JLabel("Buscar:"));
        txtBuscar = new JTextField(20);
        panelBusqueda.add(txtBuscar);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabla solo lectura
            }
        };
        tablaCategorias = new JTable(modeloTabla);
        JScrollPane scrollTabla = new JScrollPane(tablaCategorias);

        panelDerecho.add(panelBusqueda, BorderLayout.NORTH);
        panelDerecho.add(scrollTabla, BorderLayout.CENTER);

        add(panelDerecho, BorderLayout.CENTER);
    }
}
