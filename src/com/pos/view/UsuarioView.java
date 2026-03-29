package com.pos.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UsuarioView extends JPanel {

    // Componentes del Formulario
    public JTextField txtId;
    public JTextField txtNombre;
    public JTextField txtUsername;
    public JPasswordField txtPassword;
    public JComboBox<String> cbxRol;
    
    // Botones de acción
    public JButton btnGuardar;
    public JButton btnActualizar;
    public JButton btnEliminar;
    public JButton btnLimpiar;
    
    // Componentes de la Tabla y Búsqueda
    public JTextField txtBuscar;
    public JTable tablaUsuarios;
    public DefaultTableModel modeloTabla;

    public UsuarioView() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        // -- Panel Lateral: Formulario --
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBackground(Color.WHITE);
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Usuario"));
        panelFormulario.setPreferredSize(new Dimension(300, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        txtId = new JTextField();
        txtId.setVisible(false); // Oculto, solo para lógica interna

        gbc.gridy = 0; panelFormulario.add(new JLabel("Nombre Completo:"), gbc);
        gbc.gridy = 1; txtNombre = new JTextField(); panelFormulario.add(txtNombre, gbc);

        gbc.gridy = 2; panelFormulario.add(new JLabel("Nombre de Usuario:"), gbc);
        gbc.gridy = 3; txtUsername = new JTextField(); panelFormulario.add(txtUsername, gbc);

        gbc.gridy = 4; panelFormulario.add(new JLabel("Contraseña:"), gbc);
        gbc.gridy = 5; txtPassword = new JPasswordField(); panelFormulario.add(txtPassword, gbc);

        gbc.gridy = 6; panelFormulario.add(new JLabel("Rol en Sistema:"), gbc);
        cbxRol = new JComboBox<>(new String[]{"seleccione", "administrador", "vendedor"});
        gbc.gridy = 7; panelFormulario.add(cbxRol, gbc);

        // Subpanel para Botones
        JPanel panelBotones = new JPanel(new GridLayout(2, 2, 10, 10));
        panelBotones.setBackground(Color.WHITE);
        
        btnGuardar = new JButton("Guardar");
        btnActualizar = new JButton("Actualizar");
        btnEliminar = new JButton("Eliminar");
        btnLimpiar = new JButton("Limpiar");

        panelBotones.add(btnGuardar);
        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);

        gbc.gridy = 8;
        gbc.insets = new Insets(20, 10, 10, 10);
        panelFormulario.add(panelBotones, gbc);

        add(panelFormulario, BorderLayout.WEST);

        // -- Panel Central: Tabla y Buscador --
        JPanel panelCentral = new JPanel(new BorderLayout(0, 10));
        panelCentral.setBackground(Color.WHITE);

        JPanel panelBuscador = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBuscador.setBackground(Color.WHITE);
        panelBuscador.add(new JLabel("Buscar Usuario: "));
        txtBuscar = new JTextField(25);
        panelBuscador.add(txtBuscar);

        panelCentral.add(panelBuscador, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Nombre", "Username", "Password", "Rol"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaUsuarios = new JTable(modeloTabla);
        // Ocultar campo de contraseña en la vista de forma segura
        tablaUsuarios.getColumnModel().getColumn(3).setMinWidth(0);
        tablaUsuarios.getColumnModel().getColumn(3).setMaxWidth(0);
        tablaUsuarios.getColumnModel().getColumn(3).setWidth(0);
        
        JScrollPane scrollTabla = new JScrollPane(tablaUsuarios);
        panelCentral.add(scrollTabla, BorderLayout.CENTER);

        add(panelCentral, BorderLayout.CENTER);
    }
}
