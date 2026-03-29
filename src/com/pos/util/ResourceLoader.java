package com.pos.util;

import javax.swing.*;
import java.awt.*;
import java.net.URL;

public class ResourceLoader {
    
    public static Image getIcon() {
        try {
            // Intentar cargar desde el classpath (para el JAR final)
            URL url = ResourceLoader.class.getResource("/resources/logo.png");
            if (url != null) {
                return new ImageIcon(url).getImage();
            }
            
            // Alternativa: Cargar desde archivo físico (para desarrollo)
            return new ImageIcon("src/resources/logo.png").getImage();
        } catch (Exception e) {
            System.err.println("No se pudo cargar el icono del sistema.");
            return null;
        }
    }

    public static void setWindowIcon(JFrame frame) {
        Image icon = getIcon();
        if (icon != null) {
            frame.setIconImage(icon);
        }
    }
}
