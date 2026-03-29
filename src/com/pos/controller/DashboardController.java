package com.pos.controller;

import com.pos.dao.ReporteDAO;
import com.pos.view.DashboardView;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import javax.swing.DefaultListModel;
import javax.swing.Timer;

public class DashboardController implements ActionListener {

    private DashboardView view;
    private ReporteDAO dao;

    public DashboardController(DashboardView view, ReporteDAO dao) {
        this.view = view;
        this.dao = dao;
        this.view.btnRefrescar.addActionListener(this);
        generarGraficos();
    }

    public void generarGraficos() {
        crearGraficoVentasHora();
        crearGraficoVentasCategoria();
        crearGraficoTopProductos();
        cargarAlertasStock();
        view.revalidate();
        view.repaint();
    }

    private void crearGraficoVentasHora() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        Map<Integer, Double> datos = dao.obtenerVentasPorHora();
        
        // Inicializar con ceros
        for (int i = 0; i < 24; i++) {
            dataset.addValue(0.0, "Ventas", i + ":00");
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Tendencia de Ventas (Hoy)",
                "Hora",
                "Monto ($)",
                dataset,
                PlotOrientation.VERTICAL,
                false, true, false
        );
        
        view.panelVentasHora.removeAll();
        view.panelVentasHora.add(new ChartPanel(chart), BorderLayout.CENTER);
        
        // Animación progresiva
        Timer timer = new Timer(30, new ActionListener() {
            int step = 0;
            final int maxSteps = 20;

            @Override
            public void actionPerformed(ActionEvent e) {
                step++;
                for (int i = 0; i < 24; i++) {
                    double targetVal = datos.getOrDefault(i, 0.0);
                    double currentVal = targetVal * ((double) step / maxSteps);
                    dataset.setValue(currentVal, "Ventas", i + ":00");
                }
                if (step >= maxSteps) {
                    ((Timer) e.getSource()).stop();
                }
            }
        });
        timer.start();
    }

    private void crearGraficoVentasCategoria() {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        Map<String, Double> datos = dao.obtenerVentasPorCategoria();
        
        // Inicializar pastel en 0
        for (String key : datos.keySet()) {
            dataset.setValue(key, 0.0);
        }

        JFreeChart chart = ChartFactory.createPieChart(
                "Distribución por Categoría",
                dataset,
                true, true, false
        );

        view.panelVentasCategoria.removeAll();
        view.panelVentasCategoria.add(new ChartPanel(chart), BorderLayout.CENTER);
        
        // Animación progresiva
        Timer timer = new Timer(30, new ActionListener() {
            int step = 0;
            final int maxSteps = 20;

            @Override
            public void actionPerformed(ActionEvent e) {
                step++;
                for (Map.Entry<String, Double> entry : datos.entrySet()) {
                    double currentVal = entry.getValue() * ((double) step / maxSteps);
                    dataset.setValue(entry.getKey(), currentVal);
                }
                if (step >= maxSteps) {
                    ((Timer) e.getSource()).stop();
                }
            }
        });
        timer.start();
    }

    private void crearGraficoTopProductos() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        Map<String, Integer> datos = dao.obtenerTopProductos(5);

        // Inicializar barras en 0
        for (String key : datos.keySet()) {
            dataset.addValue(0, "Unidades", key);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Top 5 Productos",
                "Producto",
                "Unidades Vendidas",
                dataset,
                PlotOrientation.HORIZONTAL,
                false, true, false
        );

        view.panelTopProductos.removeAll();
        view.panelTopProductos.add(new ChartPanel(chart), BorderLayout.CENTER);
        
        // Animación progresiva
        Timer timer = new Timer(30, new ActionListener() {
            int step = 0;
            final int maxSteps = 20;

            @Override
            public void actionPerformed(ActionEvent e) {
                step++;
                for (Map.Entry<String, Integer> entry : datos.entrySet()) {
                    double currentVal = entry.getValue() * ((double) step / maxSteps);
                    dataset.setValue(currentVal, "Unidades", entry.getKey());
                }
                if (step >= maxSteps) {
                    ((Timer) e.getSource()).stop();
                }
            }
        });
        timer.start();
    }
    
    private void cargarAlertasStock() {
        // Usar DefaultListModel para poblar la JList de alertas
        DefaultListModel<String> listModel = new DefaultListModel<>();
        java.util.List<Map<String, Object>> bajoStock = dao.listarProductosBajoStock(10); // Límite de stock = 10
        
        if (bajoStock.isEmpty()) {
            listModel.addElement("✅ Todos los inventarios están en niveles óptimos.");
        } else {
            for (Map<String, Object> p : bajoStock) {
                String alerta = "⚠️ " + p.get("nombre") + " - Stock Ocupado: " + p.get("stock");
                listModel.addElement(alerta);
            }
        }
        
        view.listAlertasStock.setModel(listModel);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.btnRefrescar) {
            generarGraficos();
        }
    }
}
