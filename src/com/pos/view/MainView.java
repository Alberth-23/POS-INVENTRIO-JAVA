package com.pos.view;

import com.pos.model.Usuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainView extends JFrame {
    
    // Panel de Menú Lateral
    public JPanel menuPanel;
    public JButton btnPOS;
    public JButton btnProductos;
    public JButton btnCategorias;
    public JButton btnReportes;
    public JButton btnDashboard;
    public JButton btnUsuarios;
    public JButton btnCerrarSesion;
    
    // Área de Contenido Principal (CardLayout)
    public JPanel contentPanel;
    public CardLayout cardLayout;
    
    // Etiquetas de información
    public JLabel lblUsuarioActivo;

    private Usuario usuarioActual;

    public MainView(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
        initComponents();
        configurarPermisos();
        com.pos.util.ResourceLoader.setWindowIcon(this);
    }

    private void initComponents() {
        setTitle("Sistema POS - Panel Principal");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // --- Panel de Navegación Superior (Header) ---
        menuPanel = new JPanel(new BorderLayout());
        menuPanel.setPreferredSize(new Dimension(0, 60)); // Altura fija para el header
        menuPanel.setBackground(new Color(33, 47, 61)); // Azul más oscuro y premium
        menuPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        // Panel izquierdo: Logo y Links de navegación
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        navPanel.setBackground(new Color(33, 47, 61));

        // Título o Logo del Menú
        JLabel tituloMenu = new JLabel("POS PRO");
        tituloMenu.setForeground(Color.WHITE);
        tituloMenu.setFont(new Font("Segoe UI", Font.BOLD, 22));
        navPanel.add(tituloMenu);
        
        navPanel.add(Box.createHorizontalStrut(20)); // Separador del logo

        // Botones del menú
        btnPOS = crearBotonMenu("Punto de Venta");
        btnProductos = crearBotonMenu("Productos");
        btnCategorias = crearBotonMenu("Categorías");
        btnReportes = crearBotonMenu("Reportes");
        btnDashboard = crearBotonMenu("Dashboard");
        btnUsuarios = crearBotonMenu("Usuarios");
        
        navPanel.add(btnPOS);
        navPanel.add(btnProductos);
        navPanel.add(btnCategorias);
        navPanel.add(btnReportes);
        navPanel.add(btnDashboard);
        navPanel.add(btnUsuarios);

        menuPanel.add(navPanel, BorderLayout.CENTER);

        // Panel derecho: Cerrar sesión
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setBackground(new Color(33, 47, 61));

        btnCerrarSesion = crearBotonMenu("Cerrar Sesión");
        btnCerrarSesion.setBackground(new Color(231, 76, 60)); // Rojo sólido
        // El hover effect para cerrar sesión lo sobreescribimos aquí
        btnCerrarSesion.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { btnCerrarSesion.setBackground(new Color(192, 57, 43)); }
            @Override
            public void mouseExited(MouseEvent e) { btnCerrarSesion.setBackground(new Color(231, 76, 60)); }
        });
        rightPanel.add(btnCerrarSesion);

        menuPanel.add(rightPanel, BorderLayout.EAST);

        add(menuPanel, BorderLayout.NORTH);

        // --- Área de Contenido Principal (CardLayout) ---
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Color.WHITE);
        
        // Panel de Bienvenida por defecto
        JPanel bienvenidaPanel = new JPanel(new GridBagLayout());
        bienvenidaPanel.setBackground(new Color(248, 249, 250)); // Fondo más limpio
        
        JPanel cardBienvenida = new JPanel(new GridLayout(2, 1));
        cardBienvenida.setBackground(new Color(248, 249, 250));
        
        JLabel lblBienvenida = new JLabel("Bienvenido al Sistema", SwingConstants.CENTER);
        lblBienvenida.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblBienvenida.setForeground(new Color(44, 62, 80));
        
        JLabel lblSubBienvenida = new JLabel("Seleccione una opción del menú superior para comenzar", SwingConstants.CENTER);
        lblSubBienvenida.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSubBienvenida.setForeground(new Color(127, 140, 141));
        
        cardBienvenida.add(lblBienvenida);
        cardBienvenida.add(lblSubBienvenida);
        bienvenidaPanel.add(cardBienvenida);
        
        contentPanel.add(bienvenidaPanel, "Bienvenida");
        
        add(contentPanel, BorderLayout.CENTER);

        // --- Barra de Estado Inferior ---
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        lblUsuarioActivo = new JLabel("Usuario: " + usuarioActual.getNombre() + " | Rol: " + usuarioActual.getRol());
        statusBar.add(lblUsuarioActivo);
        add(statusBar, BorderLayout.SOUTH);
    }

    private JButton crearBotonMenu(String texto) {
        JButton btn = new JButton(texto);
        // Para que el botón se ajuste al contenido con padding en horizontal
        btn.setBorder(new EmptyBorder(8, 15, 8, 15));
        
        // Estilos base
        Color defaultColor = new Color(44, 62, 80);
        Color hoverColor = new Color(52, 152, 219); // Azul brillante al pasar el mouse
        
        btn.setBackground(defaultColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorderPainted(false); // Quitar borde default
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Animación simple de hover
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                // No animar "Cerrar sesión" aquí si es que entra por casualidad
                if (!texto.equals("Cerrar Sesión")) {
                    btn.setBackground(hoverColor);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!texto.equals("Cerrar Sesión")) {
                    btn.setBackground(defaultColor);
                }
            }
        });
        
        return btn;
    }

    private void configurarPermisos() {
        // Ocultar botones según el rol
        if ("vendedor".equalsIgnoreCase(usuarioActual.getRol())) {
            btnProductos.setVisible(false);
            btnCategorias.setVisible(false);
            btnReportes.setVisible(false);
            btnDashboard.setVisible(false);
            btnUsuarios.setVisible(false);
        }
    }
}
