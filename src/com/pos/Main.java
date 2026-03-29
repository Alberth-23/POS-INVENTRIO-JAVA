package com.pos;

import com.pos.dao.UsuarioDAO;
import com.pos.model.Usuario;
import com.pos.view.LoginView;
import com.pos.controller.LoginController;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            // Setup FlatLaf
            try {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } catch (Exception ex) {
                System.err.println("Failed to initialize LaF");
            }

            SwingUtilities.invokeLater(() -> {
                try {
                    Usuario model = new Usuario();
                    UsuarioDAO dao = new UsuarioDAO();
                    LoginView view = new LoginView();
                    LoginController controller = new LoginController(model, dao, view);
                    controller.start();
                } catch (Throwable t) {
                    showErrorDialog(t);
                }
            });
        } catch (Throwable t) {
            showErrorDialog(t);
        }
    }

    private static void showErrorDialog(Throwable t) {
        t.printStackTrace();
        String message = "Ha ocurrido un error al iniciar la aplicación:\n\n" +
                         t.toString() + "\n\n";
        
        // Agregar los primeros elementos del stack trace para dar contexto
        StackTraceElement[] stack = t.getStackTrace();
        for (int i = 0; i < Math.min(stack.length, 5); i++) {
            message += "  at " + stack[i].toString() + "\n";
        }
        
        javax.swing.JOptionPane.showMessageDialog(null, message, "Error de Inicio", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}
