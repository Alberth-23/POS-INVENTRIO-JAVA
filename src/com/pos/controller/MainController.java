package com.pos.controller;

import com.pos.model.Usuario;
import com.pos.view.LoginView;
import com.pos.view.MainView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainController implements ActionListener {
    
    private MainView mainView;
    private Usuario usuarioActual;

    public MainController(MainView mainView, Usuario usuarioActual) {
        this.mainView = mainView;
        this.usuarioActual = usuarioActual;
        
        // Asignar listeners a los botones del menú
        this.mainView.btnPOS.addActionListener(this);
        this.mainView.btnProductos.addActionListener(this);
        this.mainView.btnCategorias.addActionListener(this);
        this.mainView.btnReportes.addActionListener(this);
        this.mainView.btnDashboard.addActionListener(this);
        this.mainView.btnUsuarios.addActionListener(this);
        this.mainView.btnCerrarSesion.addActionListener(this);
    }

    public void start() {
        mainView.setVisible(true);
        // Si el usuario es administrador, mostramos el dashboard por defecto
        if ("administrador".equalsIgnoreCase(usuarioActual.getRol())) {
            mainView.btnDashboard.doClick();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == mainView.btnPOS) {
            com.pos.view.PosView viewPos = new com.pos.view.PosView();
            com.pos.controller.PosController ctrlPos = new com.pos.controller.PosController(viewPos, usuarioActual);
            
            mainView.contentPanel.add(viewPos, "POS");
            mainView.cardLayout.show(mainView.contentPanel, "POS");
        } else if (e.getSource() == mainView.btnProductos) {
            // Instanciar MVC de productos
            com.pos.model.Producto modPro = new com.pos.model.Producto();
            com.pos.dao.ProductoDAO daoPro = new com.pos.dao.ProductoDAO();
            com.pos.view.ProductoView viewPro = new com.pos.view.ProductoView();
            com.pos.controller.ProductoController ctrlPro = new com.pos.controller.ProductoController(modPro, daoPro, viewPro);
            
            mainView.contentPanel.add(viewPro, "Productos");
            mainView.cardLayout.show(mainView.contentPanel, "Productos");
        } else if (e.getSource() == mainView.btnCategorias) {
            // Instanciar MVC de categorías
            com.pos.model.Categoria modCat = new com.pos.model.Categoria();
            com.pos.dao.CategoriaDAO daoCat = new com.pos.dao.CategoriaDAO();
            com.pos.view.CategoriaView viewCat = new com.pos.view.CategoriaView();
            com.pos.controller.CategoriaController ctrlCat = new com.pos.controller.CategoriaController(modCat, daoCat, viewCat);
            
            mainView.contentPanel.add(viewCat, "Categorias");
            mainView.cardLayout.show(mainView.contentPanel, "Categorias");
        } else if (e.getSource() == mainView.btnReportes) {
            com.pos.dao.ReporteDAO daoRep = new com.pos.dao.ReporteDAO();
            com.pos.view.ReporteView viewRep = new com.pos.view.ReporteView();
            com.pos.controller.ReporteController ctrlRep = new com.pos.controller.ReporteController(viewRep, daoRep);
            
            mainView.contentPanel.add(viewRep, "Reportes");
            mainView.cardLayout.show(mainView.contentPanel, "Reportes");
        } else if (e.getSource() == mainView.btnUsuarios) {
            com.pos.model.Usuario modUs = new com.pos.model.Usuario();
            com.pos.dao.UsuarioDAO daoUs = new com.pos.dao.UsuarioDAO();
            com.pos.view.UsuarioView viewUs = new com.pos.view.UsuarioView();
            com.pos.controller.UsuarioController ctrlUs = new com.pos.controller.UsuarioController(modUs, daoUs, viewUs);
            
            mainView.contentPanel.add(viewUs, "Usuarios");
            mainView.cardLayout.show(mainView.contentPanel, "Usuarios");
        } else if (e.getSource() == mainView.btnDashboard) {
            com.pos.dao.ReporteDAO daoDash = new com.pos.dao.ReporteDAO();
            com.pos.view.DashboardView viewDash = new com.pos.view.DashboardView();
            com.pos.controller.DashboardController ctrlDash = new com.pos.controller.DashboardController(viewDash, daoDash);
            
            mainView.contentPanel.add(viewDash, "Dashboard");
            mainView.cardLayout.show(mainView.contentPanel, "Dashboard");
        } else if (e.getSource() == mainView.btnCerrarSesion) {
            cerrarSesion();
        }
    }

    private void cerrarSesion() {
        int confirm = JOptionPane.showConfirmDialog(mainView, 
                "¿Está seguro que desea cerrar sesión?", 
                "Cerrar Sesión", 
                JOptionPane.YES_NO_OPTION);
                
        if (confirm == JOptionPane.YES_OPTION) {
            mainView.dispose();
            
            // Volver a lanzar el Login
            com.pos.model.Usuario model = new com.pos.model.Usuario();
            com.pos.dao.UsuarioDAO dao = new com.pos.dao.UsuarioDAO();
            com.pos.view.LoginView view = new com.pos.view.LoginView();
            com.pos.controller.LoginController controller = new com.pos.controller.LoginController(model, dao, view);
            controller.start();
        }
    }
}
