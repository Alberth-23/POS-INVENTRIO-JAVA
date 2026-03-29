package com.pos.controller;

import com.pos.dao.UsuarioDAO;
import com.pos.model.Usuario;
import com.pos.view.LoginView;
import com.pos.view.MainView;
import javax.swing.JOptionPane;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginController implements ActionListener {
    
    private Usuario model;
    private UsuarioDAO dao;
    private LoginView view;

    public LoginController(Usuario model, UsuarioDAO dao, LoginView view) {
        this.model = model;
        this.dao = dao;
        this.view = view;
        
        this.view.btnLogin.addActionListener(this);
        this.view.btnExit.addActionListener(this);
    }

    public void start() {
        view.setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.btnLogin) {
            String username = view.txtUsername.getText();
            String password = new String(view.txtPassword.getPassword());
            
            if (username.trim().isEmpty() || password.trim().isEmpty()) {
                JOptionPane.showMessageDialog(view, "Por favor ingrese usuario y contraseña.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Usuario usuario = dao.login(username, password);
            
            if (usuario != null) {
                // JOptionPane.showMessageDialog(view, "Bienvenido " + usuario.getNombre() + " (" + usuario.getRol() + ")", "Ingreso Exitoso", JOptionPane.INFORMATION_MESSAGE);
                
                // Redirigir al panel principal
                MainView mainView = new MainView(usuario);
                MainController mainController = new MainController(mainView, usuario);
                mainController.start();
                
                view.dispose(); // Cerrar ventana de login
            } else {
                JOptionPane.showMessageDialog(view, "Credenciales incorrectas.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == view.btnExit) {
            System.exit(0);
        }
    }
}
