package com.pos.controller;

import com.pos.dao.ProductoDAO;
import com.pos.dao.VentaDAO;
import com.pos.dao.CategoriaDAO;
import com.pos.model.DetalleVenta;
import com.pos.model.Producto;
import com.pos.model.Usuario;
import com.pos.model.Venta;
import com.pos.view.PosView;
import com.pos.util.TicketGenerator;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PosController implements ActionListener {

    private PosView view;
    private Usuario usuarioLogueado;

    private ProductoDAO productoDAO;
    private VentaDAO ventaDAO;
    private Producto productoSeleccionadoActual;
    private List<DetalleVenta> carritoCompras;

    private double totalVentaGeneral = 0.0;
    private List<Producto> listaProductosCatalogo = new ArrayList<>();

    public PosController(PosView view, Usuario usuarioLogueado) {
        this.view = view;
        this.usuarioLogueado = usuarioLogueado;
        this.productoDAO = new ProductoDAO();
        this.ventaDAO = new VentaDAO();
        this.carritoCompras = new ArrayList<>();

        // Listeners básicos
        this.view.btnAgregar.addActionListener(this);
        this.view.btnCobrar.addActionListener(this);
        this.view.btnCancelarVenta.addActionListener(this);

        this.view.txtCodigoBarras.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    buscarProductoPorCodigo();
                }
            }
        });

        this.view.txtPagaCon.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                calcularCambio();
            }
        });

        // Catálogo listeners
        this.view.txtBuscarProductoPos.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filtrarCatalogo();
            }
        });

        this.view.tablaCatalogoPos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    seleccionarProductoDelCatalogo();
                }
            }
        });

        // Listener para método de pago (habilitar/deshabilitar campos)
        this.view.cbxMetodoPago.addActionListener(e -> {
            String metodo = view.cbxMetodoPago.getSelectedItem().toString();
            boolean esEfectivo = metodo.equals("EFECTIVO");
            view.txtPagaCon.setEnabled(esEfectivo);
            view.txtNumReferencia.setEnabled(!esEfectivo);
            if (esEfectivo)
                view.txtNumReferencia.setText("");
            else
                view.txtPagaCon.setText("");
        });

        // Lógica de Comprobantes (Boleta / Factura) - Interfaz Dinámica
        this.view.cbxTipoDocumento.addActionListener(e -> {
            String tipo = view.cbxTipoDocumento.getSelectedItem().toString();
            CardLayout cl = (CardLayout) (view.panelTarjetasNombres.getLayout());
            if (tipo.equals("BOLETA")) {
                view.lblDocText.setText("DNI:");
                view.txtClienteDoc.putClientProperty("JTextField.placeholderText", "8 dígitos...");
                cl.show(view.panelTarjetasNombres, "CARD_BOLETA");
            } else if (tipo.equals("FACTURA")) {
                view.lblDocText.setText("RUC:");
                view.txtClienteDoc.putClientProperty("JTextField.placeholderText", "11 dígitos...");
                cl.show(view.panelTarjetasNombres, "CARD_FACTURA");
            }
            view.txtClienteDoc.setText("");
            view.txtClienteDoc.setBorder(UIManager.getBorder("TextField.border"));
            view.txtClienteRazonSocial.setText("");
            view.txtClienteNombres.setText("");
            view.txtClienteApellidos.setText("");
            if (view.txtClienteDireccion != null) view.txtClienteDireccion.setText("");
            actualizarSerieCorrelativo();
        });

        this.view.txtClienteDoc.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String doc = view.txtClienteDoc.getText().trim();
                String tipo = view.cbxTipoDocumento.getSelectedItem().toString();
                if (tipo.equals("BOLETA") && doc.length() == 8) {
                    consultarAPIBackground("DNI", doc);
                } else if (tipo.equals("FACTURA") && doc.length() == 11) {
                    consultarAPIBackground("RUC", doc);
                }
            }
        });

        cargarCatalogoCompleto();
        cargarCategorias();
        this.view.cbxCategoriasPos.addActionListener(this);

        // Inicializar fecha de emisión y serie/correlativo
        actualizarFechaEmision();
        actualizarSerieCorrelativo();
    }

    private void actualizarFechaEmision() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        view.lblFechaEmision.setText(sdf.format(new Date()));
    }

    private void actualizarSerieCorrelativo() {
        String tipo = view.cbxTipoDocumento.getSelectedItem().toString();
        String serie = tipo.equals("BOLETA") ? "B001" : "F001";
        // Obtener siguiente correlativo desde la base de datos
        int siguiente = ventaDAO.obtenerSiguienteCorrelativo(tipo);
        view.lblSerieCorrelativo.setText(String.format("%s-%05d", serie, siguiente));
    }

    private void cargarCategorias() {
        CategoriaDAO catDAO = new CategoriaDAO();
        List<com.pos.model.Categoria> lista = catDAO.listarBusqueda("");

        ActionListener[] listeners = view.cbxCategoriasPos.getActionListeners();
        for (ActionListener l : listeners)
            view.cbxCategoriasPos.removeActionListener(l);

        view.cbxCategoriasPos.removeAllItems();
        view.cbxCategoriasPos.addItem("Todas las Categorías");
        for (com.pos.model.Categoria c : lista) {
            view.cbxCategoriasPos.addItem(c.getNombre());
        }

        for (ActionListener l : listeners)
            view.cbxCategoriasPos.addActionListener(l);
    }

    // Método para conectar API REST (consultasperu.com) mediante un Hilo sin bloquear la Interfaz
    private void consultarAPIBackground(String tipoDoc, String numero) {
        if (tipoDoc.equals("DNI")) {
            view.txtClienteNombres.setText("Consultando DNI...");
            view.txtClienteApellidos.setText("...");
        } else {
            view.txtClienteRazonSocial.setText("Consultando RUC...");
        }

        SwingWorker<String[], Void> worker = new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() throws Exception {
                String token = "a64cde085140d435993998bf12496204f0880ca7491ef85f7301660540c9bdea";
                String apiUrl = "https://api.consultasperu.com/api/v1/query";
                String tipoDocApi = tipoDoc.equals("DNI") ? "dni" : "ruc";

                java.net.URL url = java.net.URI.create(apiUrl).toURL();
                java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                // Construir JSON Body
                String jsonBody = "{\"token\":\"" + token + "\","
                        + "\"type_document\":\"" + tipoDocApi + "\","
                        + "\"document_number\":\"" + numero + "\"}";

                try (java.io.OutputStream os = conn.getOutputStream()) {
                    os.write(jsonBody.getBytes("utf-8"));
                }

                if (conn.getResponseCode() != 200) {
                    throw new RuntimeException("HTTP Error: " + conn.getResponseCode());
                }

                java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null)
                    sb.append(line);
                br.close();

                String json = sb.toString();

                // Verificar si la respuesta fue exitosa
                if (!json.contains("\"success\":true")) {
                    throw new RuntimeException("API respondió con error");
                }

                // Extraer campos del JSON de respuesta de consultasperu.com
                if (tipoDoc.equals("DNI")) {
                    String nombres = extractJsonField(json, "name");
                    String apellidos = extractJsonField(json, "surname");
                    return new String[] { nombres, apellidos };
                } else {
                    String razonSocial = extractJsonField(json, "name");
                    String direccion = extractJsonField(json, "address");
                    return new String[] { razonSocial, "", direccion };
                }
            }

            @Override
            protected void done() {
                try {
                    String[] result = get();
                    if (tipoDoc.equals("DNI")) {
                        view.txtClienteNombres.setText(result[0]);
                        view.txtClienteApellidos.setText(result[1]);
                    } else {
                        view.txtClienteRazonSocial.setText(result[0]);
                        if (result.length > 2 && result[2] != null) {
                            view.txtClienteDireccion.setText(result[2]);
                        }
                    }
                    // Validación visual: borde verde = éxito
                    view.txtClienteDoc.setBorder(new LineBorder(new Color(39, 174, 96), 2));
                } catch (Exception ex) {
                    // Validación visual: borde rojo = error
                    view.txtClienteDoc.setBorder(new LineBorder(new Color(231, 76, 60), 2));
                    simularConsultaReniecSunatFallBack(tipoDoc, numero);
                }
            }
        };
        worker.execute();
    }

    // Utilitario nativo sencillo para extraer campos String de un JSON
    private String extractJsonField(String json, String key) {
        String search = "\"" + key + "\":\"";
        int start = json.indexOf(search);
        if (start == -1)
            return "";
        start += search.length();
        int end = json.indexOf("\"", start);
        if (end == -1)
            return "";
        return json.substring(start, end);
    }

    private void simularConsultaReniecSunatFallBack(String tipo, String doc) {
        if (tipo.equals("DNI")) {
            view.txtClienteNombres.setText("nombre");
            view.txtClienteApellidos.setText("apellidos");
        } else if (tipo.equals("RUC")) {
            if (doc.startsWith("20")) {
                view.txtClienteRazonSocial.setText("Empresa Demo SAC (Sin Token API)");
            } else {
                view.txtClienteRazonSocial.setText("Negocio EIRL (Simulado)");
            }
        }
    }

    private void cargarCatalogoCompleto() {
        listaProductosCatalogo = productoDAO.listarBusqueda("");
        if (listaProductosCatalogo == null)
            listaProductosCatalogo = new ArrayList<>();
        actualizarVistaCatalogo(listaProductosCatalogo);
    }

    private void actualizarVistaCatalogo(List<Producto> lista) {
        view.modeloCatalogoPos.setRowCount(0);
        if (lista == null)
            return;
        for (Producto p : lista) {
            view.modeloCatalogoPos.addRow(new Object[] {
                    p.getNombre(), p.getPrecio(), p.getStock(), p.getCodigoBarras()
            });
        }
    }

    private void filtrarCatalogo() {
        if (listaProductosCatalogo == null || view.cbxCategoriasPos.getSelectedItem() == null)
            return;
        String categoria = view.cbxCategoriasPos.getSelectedItem().toString();
        String busqueda = view.txtBuscarProductoPos.getText().toLowerCase().trim();
        List<Producto> filtrada = new ArrayList<>();
        for (Producto p : listaProductosCatalogo) {
            String catProd = (p.getNombreCategoria() != null) ? p.getNombreCategoria() : "";
            boolean matchesCat = categoria.equals("Todas las Categorías") || catProd.equals(categoria);
            boolean matchesSearch = p.getNombre().toLowerCase().contains(busqueda)
                    || p.getCodigoBarras().contains(busqueda);
            if (matchesCat && matchesSearch)
                filtrada.add(p);
        }
        actualizarVistaCatalogo(filtrada);
    }

    private void seleccionarProductoDelCatalogo() {
        int fila = view.tablaCatalogoPos.getSelectedRow();
        if (fila != -1) {
            String codigo = view.modeloCatalogoPos.getValueAt(fila, 3).toString();
            view.txtCodigoBarras.setText(codigo);
            buscarProductoPorCodigo();
        }
    }

    private void buscarProductoPorCodigo() {
        String codigo = view.txtCodigoBarras.getText().trim();
        if (codigo.isEmpty())
            return;
        Producto prod = productoDAO.buscarPorCodigoBarras(codigo);
        if (prod != null) {
            productoSeleccionadoActual = prod;
            view.lblNombreProducto.setText(prod.getNombre());
            view.lblPrecioProducto.setText("$ " + prod.getPrecio());
            view.lblStockProducto.setText(String.valueOf(prod.getStock()));
            agregarAlCarrito();
        } else {
            productoSeleccionadoActual = null;
            view.lblNombreProducto.setText("No encontrado");
            JOptionPane.showMessageDialog(null, "Producto no registrado.");
        }
        view.txtCodigoBarras.setText("");
        view.txtCodigoBarras.requestFocus();
    }

    private void agregarAlCarrito() {
        if (productoSeleccionadoActual == null)
            return;
        int cantidad;
        try {
            cantidad = Integer.parseInt(view.txtCantidadInput.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Cantidad inválida.");
            return;
        }
        if (productoSeleccionadoActual.getStock() < cantidad) {
            JOptionPane.showMessageDialog(null, "Stock insuficiente.");
            return;
        }
        boolean existe = false;
        for (DetalleVenta dv : carritoCompras) {
            if (dv.getIdProducto() == productoSeleccionadoActual.getId()) {
                if ((dv.getCantidad() + cantidad) > productoSeleccionadoActual.getStock()) {
                    JOptionPane.showMessageDialog(null, "Excede el stock.");
                    return;
                }
                dv.setCantidad(dv.getCantidad() + cantidad);
                dv.setSubtotal(dv.getCantidad() * dv.getPrecioUnitario());
                existe = true;
                break;
            }
        }
        if (!existe) {
            DetalleVenta nuevoDetalle = new DetalleVenta();
            nuevoDetalle.setIdProducto(productoSeleccionadoActual.getId());
            nuevoDetalle.setCodigoBarra(productoSeleccionadoActual.getCodigoBarras());
            nuevoDetalle.setNombreProducto(productoSeleccionadoActual.getNombre());
            nuevoDetalle.setCantidad(cantidad);
            nuevoDetalle.setPrecioUnitario(productoSeleccionadoActual.getPrecio());
            nuevoDetalle.setSubtotal(cantidad * productoSeleccionadoActual.getPrecio());
            carritoCompras.add(nuevoDetalle);
        }
        actualizarTablaCarrito();
        view.txtCantidadInput.setText("1");
    }

    private void actualizarTablaCarrito() {
        view.modeloCarrito.setRowCount(0);
        totalVentaGeneral = 0.0;
        for (DetalleVenta dv : carritoCompras) {
            view.modeloCarrito.addRow(new Object[] {
                    dv.getCodigoBarra(), dv.getNombreProducto(), dv.getCantidad(), dv.getPrecioUnitario(),
                    dv.getSubtotal()
            });
            totalVentaGeneral += dv.getSubtotal();
        }
        // Desglose IGV (18%) - Los precios ya incluyen IGV
        double subtotalSinIGV = totalVentaGeneral / 1.18;
        double igv = totalVentaGeneral - subtotalSinIGV;
        view.lblSubtotal.setText(String.format("$%.2f", subtotalSinIGV));
        view.lblIGV.setText(String.format("$%.2f", igv));
        view.lblTotal.setText(String.format("$%.2f", totalVentaGeneral));
        calcularCambio();
    }

    private void calcularCambio() {
        try {
            if (!view.txtPagaCon.getText().trim().isEmpty() && totalVentaGeneral > 0) {
                double pagaCon = Double.parseDouble(view.txtPagaCon.getText().trim());
                double cambio = pagaCon - totalVentaGeneral;
                view.lblCambio.setText(String.format("$%.2f", cambio));
                // Cambiar color dinámicamente
                if (cambio >= 0) {
                    view.panelCambio.setBackground(new Color(232, 245, 233)); // Verde suave
                    view.panelCambio.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(200, 230, 201), 1, true),
                        javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10)));
                    view.lblCambio.setForeground(new Color(27, 94, 32));
                } else {
                    view.panelCambio.setBackground(new Color(255, 235, 238)); // Rojo suave
                    view.panelCambio.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(239, 154, 154), 1, true),
                        javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10)));
                    view.lblCambio.setForeground(new Color(183, 28, 28));
                }
            } else {
                view.lblCambio.setText("$0.00");
                view.panelCambio.setBackground(new Color(232, 245, 233));
                view.lblCambio.setForeground(new Color(27, 94, 32));
            }
        } catch (NumberFormatException e) {
            view.lblCambio.setText("Error");
        }
    }

    private void cobrarVenta() {
        if (carritoCompras.isEmpty()) {
            JOptionPane.showMessageDialog(null, "El carrito está vacío.");
            return;
        }

        String metodo = view.cbxMetodoPago.getSelectedItem().toString();
        String referencia = view.txtNumReferencia.getText().trim();

        if (!metodo.equals("EFECTIVO") && referencia.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Debe ingresar el número de referencia para pagos con " + metodo);
            return;
        }

        int confirmar = JOptionPane.showConfirmDialog(null, "¿Confirmar venta?", "Cobro", JOptionPane.YES_NO_OPTION);
        if (confirmar == JOptionPane.YES_OPTION) {
            Venta v = new Venta();
            v.setIdUsuario(usuarioLogueado.getId());
            v.setTotal(totalVentaGeneral);
            v.setTipoDocumento(view.cbxTipoDocumento.getSelectedItem().toString());
            v.setMetodoPago(metodo);
            v.setNumReferencia(referencia);
            v.setClienteDoc(view.txtClienteDoc.getText().trim());

            // Unificar los nombres dependiendo del documento para guardar en DB y Ticket
            String nombreClienteUnificado = "";
            if (view.cbxTipoDocumento.getSelectedItem().toString().equals("BOLETA")) {
                nombreClienteUnificado = view.txtClienteNombres.getText().trim() + " "
                        + view.txtClienteApellidos.getText().trim();
            } else {
                nombreClienteUnificado = view.txtClienteRazonSocial.getText().trim();
            }
            v.setClienteNombre(nombreClienteUnificado.trim());

            if (ventaDAO.procesarVenta(v, carritoCompras)) {
                JOptionPane.showMessageDialog(null, "Venta Exitosa. Generando comprobante...");
                TicketGenerator.generarPDF(v, carritoCompras);
                limpiarTodo();
                cargarCatalogoCompleto();
            } else {
                JOptionPane.showMessageDialog(null, "Error al procesar la venta.");
            }
        }
    }

    private void limpiarTodo() {
        carritoCompras.clear();
        actualizarTablaCarrito();
        productoSeleccionadoActual = null;
        view.lblNombreProducto.setText("------------");
        view.lblPrecioProducto.setText("$0.00");
        view.lblStockProducto.setText("0");
        view.txtPagaCon.setText("");
        view.lblCambio.setText("$0.00");
        view.txtCodigoBarras.setText("");
        view.txtNumReferencia.setText("");
        view.txtClienteDoc.setText("");
        view.txtClienteDoc.setBorder(UIManager.getBorder("TextField.border"));
        view.txtClienteRazonSocial.setText("");
        view.txtClienteNombres.setText("");
        view.txtClienteApellidos.setText("");
        if (view.txtClienteDireccion != null) view.txtClienteDireccion.setText("");
        view.cbxTipoDocumento.setSelectedIndex(0);
        view.cbxMetodoPago.setSelectedIndex(0);
        // Resetear cambio panel a verde
        view.panelCambio.setBackground(new Color(232, 245, 233));
        view.lblCambio.setForeground(new Color(27, 94, 32));
        // Actualizar fecha y serie
        actualizarFechaEmision();
        actualizarSerieCorrelativo();
        view.txtCodigoBarras.requestFocus();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == view.btnAgregar) {
            agregarAlCarrito();
        } else if (e.getSource() == view.btnCobrar) {
            cobrarVenta();
        } else if (e.getSource() == view.btnCancelarVenta) {
            limpiarTodo();
        } else if (e.getSource() == view.cbxCategoriasPos) {
            filtrarCatalogo();
        }
    }
}
