package com.pos.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReporteView extends JPanel {
    
    // Panel KPIs (Key Performance Indicators)
    public JLabel lblVentasHoy;
    
    // Tabla Historial Ventas
    public JTable tablaVentas;
    public DefaultTableModel modeloVentas;
    
    // Tabla Productos con Bajo Stock
    public JTable tablaBajoStock;
    public DefaultTableModel modeloBajoStock;
    
    public JButton btnActualizarReportes;

    public ReporteView() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setBackground(Color.WHITE);

        // -- Area Top: KPIs y Botón Update --
        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBackground(Color.WHITE);
        
        JPanel panelKpi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelKpi.setBackground(new Color(41, 128, 185)); // Azul
        panelKpi.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTituloKpi = new JLabel("TOTAL VENDIDO HOY: ");
        lblTituloKpi.setForeground(Color.WHITE);
        lblTituloKpi.setFont(new Font("Arial", Font.BOLD, 16));
        
        lblVentasHoy = new JLabel("$ 0.00");
        lblVentasHoy.setForeground(new Color(241, 196, 15)); // Amarillo
        lblVentasHoy.setFont(new Font("Arial", Font.BOLD, 24));
        
        panelKpi.add(lblTituloKpi);
        panelKpi.add(lblVentasHoy);
        
        btnActualizarReportes = new JButton("Actualizar Datos");
        btnActualizarReportes.setBackground(new Color(39, 174, 96));
        btnActualizarReportes.setForeground(Color.WHITE);
        
        panelTop.add(panelKpi, BorderLayout.WEST);
        panelTop.add(btnActualizarReportes, BorderLayout.EAST);
        
        add(panelTop, BorderLayout.NORTH);

        // -- Area Central: Tablas Split Pane --
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.5); // 50% / 50%
        splitPane.setDividerSize(10);
        
        // Tabla Historial Ventas
        JPanel panelVentas = new JPanel(new BorderLayout());
        panelVentas.setBackground(Color.WHITE);
        panelVentas.setBorder(BorderFactory.createTitledBorder("Historial de Transacciones (Recientes)"));
        
        modeloVentas = new DefaultTableModel(new Object[]{"N° Ticket", "Vendedor", "Total", "Fecha y Hora"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaVentas = new JTable(modeloVentas);
        panelVentas.add(new JScrollPane(tablaVentas), BorderLayout.CENTER);
        
        // Tabla Alerta Stock
        JPanel panelStock = new JPanel(new BorderLayout());
        panelStock.setBackground(Color.WHITE);
        panelStock.setBorder(BorderFactory.createTitledBorder("¡Alerta! Productos por agotarse (Stock <= 10)"));
        
        modeloBajoStock = new DefaultTableModel(new Object[]{"Cód. Barras", "Producto", "Stock Actual"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaBajoStock = new JTable(modeloBajoStock);
        tablaBajoStock.setForeground(Color.RED);
        panelStock.add(new JScrollPane(tablaBajoStock), BorderLayout.CENTER);

        splitPane.setLeftComponent(panelVentas);
        splitPane.setRightComponent(panelStock);
        
        add(splitPane, BorderLayout.CENTER);
    }
}
