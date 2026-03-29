package com.pos.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardView extends JPanel {

    public JPanel panelVentasHora;
    public JPanel panelVentasCategoria;
    public JPanel panelTopProductos;
    public JList<String> listAlertasStock;
    public JButton btnRefrescar;

    public DashboardView() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 25, 20, 25));
        setBackground(new Color(245, 246, 250));

        // --- Título y controles Superiores ---
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(245, 246, 250));
        
        JLabel lblTitulo = new JLabel("Resumen Ejecutivo");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitulo.setForeground(new Color(44, 62, 80));
        panelHeader.add(lblTitulo, BorderLayout.WEST);

        btnRefrescar = new JButton("Actualizar Datos");
        btnRefrescar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnRefrescar.setBackground(new Color(52, 152, 219));
        btnRefrescar.setForeground(Color.WHITE);
        btnRefrescar.setFocusPainted(false);
        panelHeader.add(btnRefrescar, BorderLayout.EAST);

        add(panelHeader, BorderLayout.NORTH);

        // --- Contenedor Principal ---
        JPanel panelContenido = new JPanel(new BorderLayout(15, 15));
        panelContenido.setBackground(new Color(245, 246, 250));

        // Gráficos Centrales
        JPanel panelGraficos = new JPanel(new GridLayout(2, 2, 15, 15));
        panelGraficos.setBackground(new Color(245, 246, 250));

        panelVentasHora = crearCardPanel("Tendencia de Ventas (Hora)");
        panelVentasCategoria = crearCardPanel("Distribución por Categoría");
        panelTopProductos = crearCardPanel("Top Profesiones y Productos");
        
        // Panel de Alertas de Stock (Reemplazando el panel extra)
        JPanel panelMetricas = crearCardPanel("Alertas de Stock Crítico");
        listAlertasStock = new JList<>();
        listAlertasStock.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        listAlertasStock.setForeground(new Color(192, 57, 43));
        listAlertasStock.setBackground(Color.WHITE);
        listAlertasStock.setSelectionBackground(new Color(250, 219, 216));
        
        JScrollPane scrollAlertas = new JScrollPane(listAlertasStock);
        scrollAlertas.setBorder(BorderFactory.createEmptyBorder());
        panelMetricas.add(scrollAlertas, BorderLayout.CENTER);

        panelGraficos.add(panelVentasHora);
        panelGraficos.add(panelVentasCategoria);
        panelGraficos.add(panelTopProductos);
        panelGraficos.add(panelMetricas);

        panelContenido.add(panelGraficos, BorderLayout.CENTER);
        
        add(panelContenido, BorderLayout.CENTER);
    }
    
    private JPanel crearCardPanel(String titulo) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(223, 228, 234), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblTitulo.setForeground(new Color(127, 140, 141));
        lblTitulo.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        panel.add(lblTitulo, BorderLayout.NORTH);
        return panel;
    }
}
