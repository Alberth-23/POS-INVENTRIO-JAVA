package com.pos.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import javax.swing.border.LineBorder;

public class PosView extends JPanel {

    // Panel Superior (Búsqueda)
    public JTextField txtCodigoBarras;
    public JLabel lblNombreProducto;
    public JLabel lblPrecioProducto;
    public JLabel lblStockProducto;

    // Configuración del Carrito
    public JTextField txtCantidadInput;
    public JButton btnAgregar;

    // Panel Central (Carrito)
    public JTable tablaCarrito;
    public DefaultTableModel modeloCarrito;

    // Panel Derecho (Catálogo)
    public JComboBox<String> cbxCategoriasPos;
    public JTextField txtBuscarProductoPos;
    public JTable tablaCatalogoPos;
    public DefaultTableModel modeloCatalogoPos;

    // Panel de Totales con desglose IGV
    public JLabel lblSubtotal;
    public JLabel lblIGV;
    public JLabel lblTotal;

    // Info de Comprobante
    public JLabel lblSerieCorrelativo;
    public JLabel lblFechaEmision;

    // Controles de Facturación
    public JComboBox<String> cbxTipoDocumento;
    public JComboBox<String> cbxMetodoPago;
    public JLabel lblDocText; // Etiqueta dinámica DNI/RUC
    public JTextField txtNumReferencia;
    public JTextField txtClienteDoc;

    // Campos dinámicos de nombres
    public JPanel panelTarjetasNombres;
    public CardLayout cardLayoutNombres;
    public JTextField txtClienteRazonSocial;
    public JTextField txtClienteNombres;
    public JTextField txtClienteApellidos;
    public JTextField txtClienteDireccion; // Dirección para Factura

    // Pago y Cambio
    public JTextField txtPagaCon;
    public JLabel lblCambio;
    public JPanel panelCambio; // Referencia para cambiar color dinámicamente
    public JButton btnCobrar;
    public JButton btnCancelarVenta;

    public PosView() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        // ==========================================
        // PANEL IZQUIERDO: Búsqueda y Catálogo
        // ==========================================
        JPanel panelIzquierdo = new JPanel(new BorderLayout(0, 10));
        panelIzquierdo.setBackground(Color.WHITE);
        panelIzquierdo.setPreferredSize(new Dimension(360, 0));
        panelIzquierdo.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        // 1. Zona Top del Panel Izquierdo: Escaneo y Cantidad
        JPanel panelEscaneo = new JPanel(new BorderLayout(5, 10));
        panelEscaneo.setBackground(Color.WHITE);
        panelEscaneo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)),
                        "Escaneo Rápido"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        JPanel panelBusqueda = new JPanel(new BorderLayout(5, 5));
        panelBusqueda.setBackground(Color.WHITE);
        JLabel lblEscaner = new JLabel("Código de Barras:");
        lblEscaner.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtCodigoBarras = new JTextField();
        txtCodigoBarras.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtCodigoBarras.putClientProperty("JTextField.placeholderText", "Escanee aquí...");
        txtCodigoBarras.setPreferredSize(new Dimension(0, 35));
        panelBusqueda.add(lblEscaner, BorderLayout.NORTH);
        panelBusqueda.add(txtCodigoBarras, BorderLayout.CENTER);

        // Subpanel info producto escaneado
        JPanel panelInfoProd = new JPanel(new GridLayout(3, 2, 5, 5));
        panelInfoProd.setBackground(new Color(240, 248, 255));
        panelInfoProd.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panelInfoProd.add(new JLabel("Producto: "));
        lblNombreProducto = new JLabel("---");
        panelInfoProd.add(lblNombreProducto);
        panelInfoProd.add(new JLabel("Precio: "));
        lblPrecioProducto = new JLabel("$0.00");
        panelInfoProd.add(lblPrecioProducto);
        panelInfoProd.add(new JLabel("Stock: "));
        lblStockProducto = new JLabel("0");
        panelInfoProd.add(lblStockProducto);

        // Subpanel cantidad manual
        JPanel panelCantidad = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        panelCantidad.setBackground(Color.WHITE);
        panelCantidad.add(new JLabel("Cant: "));
        txtCantidadInput = new JTextField("1", 3);
        txtCantidadInput.setHorizontalAlignment(JTextField.CENTER);
        btnAgregar = new JButton("Agregar Manual");
        btnAgregar.setBackground(new Color(46, 204, 113));
        btnAgregar.setForeground(Color.WHITE);
        panelCantidad.add(txtCantidadInput);
        panelCantidad.add(btnAgregar);

        panelEscaneo.add(panelBusqueda, BorderLayout.NORTH);
        panelEscaneo.add(panelInfoProd, BorderLayout.CENTER);
        panelEscaneo.add(panelCantidad, BorderLayout.SOUTH);

        // 2. Zona Inferior del Panel Izquierdo: Catálogo
        JPanel panelCatalogo = new JPanel(new BorderLayout(5, 5));
        panelCatalogo.setBackground(Color.WHITE);
        panelCatalogo.setBorder(BorderFactory.createTitledBorder("Búsqueda en Catálogo"));

        JPanel panelFiltros = new JPanel(new GridLayout(2, 2, 5, 5));
        panelFiltros.setBackground(Color.WHITE);
        panelFiltros.add(new JLabel("Categoría:"));
        cbxCategoriasPos = new JComboBox<>();
        panelFiltros.add(cbxCategoriasPos);
        panelFiltros.add(new JLabel("Buscar:"));
        txtBuscarProductoPos = new JTextField();
        panelFiltros.add(txtBuscarProductoPos);
        panelCatalogo.add(panelFiltros, BorderLayout.NORTH);

        modeloCatalogoPos = new DefaultTableModel(new Object[] { "Producto", "Precio", "Stock", "Cod" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaCatalogoPos = new JTable(modeloCatalogoPos);
        tablaCatalogoPos.setRowHeight(25);
        tablaCatalogoPos.getColumnModel().getColumn(3).setMinWidth(0);
        tablaCatalogoPos.getColumnModel().getColumn(3).setMaxWidth(0);
        tablaCatalogoPos.getColumnModel().getColumn(3).setWidth(0);

        JScrollPane scrollCatalogo = new JScrollPane(tablaCatalogoPos);
        panelCatalogo.add(scrollCatalogo, BorderLayout.CENTER);

        // Ensamblar Panel Izquierdo
        panelIzquierdo.add(panelEscaneo, BorderLayout.NORTH);
        panelIzquierdo.add(panelCatalogo, BorderLayout.CENTER);

        add(panelIzquierdo, BorderLayout.WEST);

        // ==========================================
        // PANEL CENTRAL: Carrito de Compras
        // ==========================================
        JPanel panelCentralCarrito = new JPanel(new BorderLayout());
        panelCentralCarrito.setBackground(Color.WHITE);
        panelCentralCarrito.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Carrito de Compras (Detalle de Venta)"),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        modeloCarrito = new DefaultTableModel(new Object[] { "Cód", "Producto", "Cant.", "Precio U.", "Subtotal" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaCarrito = new JTable(modeloCarrito);
        tablaCarrito.setRowHeight(30);
        tablaCarrito.setFont(new Font("Arial", Font.PLAIN, 15));
        tablaCarrito.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));

        JScrollPane scrollCarrito = new JScrollPane(tablaCarrito);
        panelCentralCarrito.add(scrollCarrito, BorderLayout.CENTER);

        add(panelCentralCarrito, BorderLayout.CENTER);

        // ==========================================================
        // PANEL DERECHO: Módulo de Facturación (Mejorado)
        // ==========================================================
        JPanel panelRightSide = new JPanel(new BorderLayout(0, 8));
        panelRightSide.setBackground(Color.WHITE);
        panelRightSide.setPreferredSize(new Dimension(400, 0));
        panelRightSide.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Módulo de Facturación"),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        // --- Sección Superior: Serie, Fecha, y Desglose de Totales ---
        JPanel panelHeaderFactura = new JPanel(new BorderLayout(0, 5));
        panelHeaderFactura.setBackground(Color.WHITE);

        // Fila info: Serie/Correlativo y Fecha
        JPanel panelInfoComprobante = new JPanel(new GridLayout(1, 2, 10, 0));
        panelInfoComprobante.setBackground(new Color(240, 248, 255));
        panelInfoComprobante.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
        lblSerieCorrelativo = new JLabel("B001-00001", SwingConstants.LEFT);
        lblSerieCorrelativo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSerieCorrelativo.setForeground(new Color(41, 128, 185));
        lblFechaEmision = new JLabel("", SwingConstants.RIGHT);
        lblFechaEmision.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFechaEmision.setForeground(new Color(127, 140, 141));
        panelInfoComprobante.add(lblSerieCorrelativo);
        panelInfoComprobante.add(lblFechaEmision);
        panelHeaderFactura.add(panelInfoComprobante, BorderLayout.NORTH);

        // Desglose IGV: Subtotal, IGV, Total
        JPanel panelDesglose = new JPanel(new GridLayout(3, 2, 5, 2));
        panelDesglose.setBackground(Color.WHITE);
        panelDesglose.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel lblSubtotalTxt = new JLabel("Subtotal:", SwingConstants.RIGHT);
        lblSubtotalTxt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtotal = new JLabel("S/. 0.00", SwingConstants.RIGHT);
        lblSubtotal.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelDesglose.add(lblSubtotalTxt);
        panelDesglose.add(lblSubtotal);

        JLabel lblIGVTxt = new JLabel("IGV (18%):", SwingConstants.RIGHT);
        lblIGVTxt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblIGV = new JLabel("S/. 0.00", SwingConstants.RIGHT);
        lblIGV.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panelDesglose.add(lblIGVTxt);
        panelDesglose.add(lblIGV);

        JLabel lblTotalTxt = new JLabel("Total:", SwingConstants.RIGHT);
        lblTotalTxt.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotalTxt.setForeground(new Color(44, 62, 80));
        lblTotal = new JLabel("S/. 0.00", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTotal.setForeground(new Color(192, 57, 43));
        panelDesglose.add(lblTotalTxt);
        panelDesglose.add(lblTotal);

        panelHeaderFactura.add(panelDesglose, BorderLayout.CENTER);
        panelRightSide.add(panelHeaderFactura, BorderLayout.NORTH);

        // --- Sección Central: Controles de Facturación ---
        JPanel panelControlesWrapper = new JPanel();
        panelControlesWrapper.setLayout(new BoxLayout(panelControlesWrapper, BoxLayout.Y_AXIS));
        panelControlesWrapper.setBackground(Color.WHITE);

        // Fila 1: Tipo Documento y Número de Doc
        JPanel panelDoc = new JPanel(new GridLayout(2, 2, 8, 4));
        panelDoc.setBackground(Color.WHITE);
        panelDoc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        panelDoc.add(new JLabel("Tipo Documento:", SwingConstants.RIGHT));
        cbxTipoDocumento = new JComboBox<>(new String[] { "BOLETA", "FACTURA" });
        panelDoc.add(cbxTipoDocumento);

        lblDocText = new JLabel("DNI:", SwingConstants.RIGHT);
        panelDoc.add(lblDocText);
        txtClienteDoc = new JTextField();
        txtClienteDoc.putClientProperty("JTextField.placeholderText", "Ingrese Nro...");
        panelDoc.add(txtClienteDoc);
        panelControlesWrapper.add(panelDoc);
        panelControlesWrapper.add(Box.createVerticalStrut(4));

        // Fila 2: Tarjetas Dinámicas (Razón Social + Dirección vs Nombres/Apellidos)
        cardLayoutNombres = new CardLayout();
        panelTarjetasNombres = new JPanel(cardLayoutNombres);

        // Tarjeta Factura (Razón Social + Dirección)
        JPanel cardFactura = new JPanel(new GridLayout(2, 2, 8, 4));
        cardFactura.setBackground(Color.WHITE);
        cardFactura.add(new JLabel("Razón Soc:", SwingConstants.RIGHT));
        txtClienteRazonSocial = new JTextField();
        txtClienteRazonSocial.setEditable(false);
        txtClienteRazonSocial.setBackground(new Color(245, 245, 245));
        cardFactura.add(txtClienteRazonSocial);
        cardFactura.add(new JLabel("Dirección:", SwingConstants.RIGHT));
        txtClienteDireccion = new JTextField();
        txtClienteDireccion.setEditable(false);
        txtClienteDireccion.setBackground(new Color(245, 245, 245));
        cardFactura.add(txtClienteDireccion);

        // Tarjeta Boleta (Nombres y Apellidos)
        JPanel cardBoleta = new JPanel(new GridLayout(2, 2, 8, 4));
        cardBoleta.setBackground(Color.WHITE);
        cardBoleta.add(new JLabel("Nombres:", SwingConstants.RIGHT));
        txtClienteNombres = new JTextField();
        txtClienteNombres.setEditable(false);
        txtClienteNombres.setBackground(new Color(245, 245, 245));
        cardBoleta.add(txtClienteNombres);
        cardBoleta.add(new JLabel("Apellidos:", SwingConstants.RIGHT));
        txtClienteApellidos = new JTextField();
        txtClienteApellidos.setEditable(false);
        txtClienteApellidos.setBackground(new Color(245, 245, 245));
        cardBoleta.add(txtClienteApellidos);

        panelTarjetasNombres.add(cardBoleta, "CARD_BOLETA");
        panelTarjetasNombres.add(cardFactura, "CARD_FACTURA");
        panelTarjetasNombres.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        panelControlesWrapper.add(panelTarjetasNombres);
        panelControlesWrapper.add(Box.createVerticalStrut(4));

        // Fila 3: Pagos
        JPanel panelPagos = new JPanel(new GridLayout(3, 2, 8, 4));
        panelPagos.setBackground(Color.WHITE);
        panelPagos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        panelPagos.add(new JLabel("Método Pago:", SwingConstants.RIGHT));
        cbxMetodoPago = new JComboBox<>(new String[] { "EFECTIVO", "TARJETA", "YAPE" });
        panelPagos.add(cbxMetodoPago);
        panelPagos.add(new JLabel("Num. Referencia:", SwingConstants.RIGHT));
        txtNumReferencia = new JTextField();
        panelPagos.add(txtNumReferencia);
        panelPagos.add(new JLabel("Pago (Efvo):", SwingConstants.RIGHT));
        txtPagaCon = new JTextField();
        txtPagaCon.setFont(new Font("Arial", Font.BOLD, 14));
        panelPagos.add(txtPagaCon);
        panelControlesWrapper.add(panelPagos);
        panelControlesWrapper.add(Box.createVerticalStrut(6));

        // Fila 4: Cambio (con fondo dinámico)
        panelCambio = new JPanel(new BorderLayout());
        panelCambio.setBackground(new Color(232, 245, 233)); // Verde suave por defecto
        panelCambio.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 230, 201), 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        panelCambio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        JLabel lblLblCambio = new JLabel("Cambio a devolver:");
        lblLblCambio.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblCambio = new JLabel("$0.00", SwingConstants.RIGHT);
        lblCambio.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblCambio.setForeground(new Color(27, 94, 32));
        panelCambio.add(lblLblCambio, BorderLayout.WEST);
        panelCambio.add(lblCambio, BorderLayout.EAST);
        panelControlesWrapper.add(panelCambio);

        JScrollPane scrollControles = new JScrollPane(panelControlesWrapper);
        scrollControles.setBorder(null);
        scrollControles.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        panelRightSide.add(scrollControles, BorderLayout.CENTER);

        // --- Sección Inferior: Botones ---
        JPanel panelBottonesFinal = new JPanel(new GridLayout(1, 2, 10, 0));
        panelBottonesFinal.setBackground(Color.WHITE);
        panelBottonesFinal.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        btnCobrar = new JButton("COBRAR E IMPRIMIR");
        btnCobrar.setBackground(new Color(41, 128, 185));
        btnCobrar.setForeground(Color.WHITE);
        btnCobrar.setFont(new Font("Segoe UI", Font.BOLD, 15));

        btnCancelarVenta = new JButton("Cancelar Venta");
        btnCancelarVenta.setBackground(new Color(231, 76, 60));
        btnCancelarVenta.setForeground(Color.WHITE);
        btnCancelarVenta.setFont(new Font("Segoe UI", Font.BOLD, 14));

        panelBottonesFinal.add(btnCobrar);
        panelBottonesFinal.add(btnCancelarVenta);

        panelRightSide.add(panelBottonesFinal, BorderLayout.SOUTH);

        add(panelRightSide, BorderLayout.EAST);
    }
}
