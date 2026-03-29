package com.pos.controller;

import com.pos.dao.ReporteDAO;
import com.pos.view.ReporteView;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

public class ReporteController implements ActionListener {
    
    private ReporteView view;
    private ReporteDAO dao;

    public ReporteController(ReporteView view, ReporteDAO dao) {
        this.view = view;
        this.dao = dao;
        
        this.view.btnActualizarReportes.addActionListener(this);
        cargarReportes();
    }

    private void cargarReportes() {
        // 1. Cargar KPI de ventas del día
        double ventasHoy = dao.obtenerVentasDelDia();
        view.lblVentasHoy.setText(String.format("$%.2f", ventasHoy));
        
        // 2. Cargar Historial de Ventas
        List<Map<String, Object>> historial = dao.listarHistorialVentas();
        view.modeloVentas.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        for (Map<String, Object> venta : historial) {
            view.modeloVentas.addRow(new Object[]{
                venta.get("id"),
                venta.get("vendedor"),
                String.format("$%.2f", (Double) venta.get("total")),
                sdf.format(venta.get("fecha"))
            });
        }
        
        // 3. Cargar Alertas de Stock (límite 10)
        List<Map<String, Object>> bajoStock = dao.listarProductosBajoStock(10);
        view.modeloBajoStock.setRowCount(0);
        for (Map<String, Object> prod : bajoStock) {
            view.modeloBajoStock.addRow(new Object[]{
                prod.get("codigo_barras"),
                prod.get("nombre"),
                prod.get("stock")
            });
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.btnActualizarReportes) {
            cargarReportes();
        }
    }
}
