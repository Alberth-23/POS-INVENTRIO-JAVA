package com.pos.model;

import java.util.Date;

public class Venta {
    private int id;
    private int idUsuario;
    private double total;
    private Date fecha;
    
    // Nuevos campos para facturación y pagos
    private String tipoDocumento; // BOLETA, FACTURA
    private String metodoPago;   // EFECTIVO, TARJETA, YAPE
    private String numReferencia;
    private String clienteDoc;
    private String clienteNombre;

    public Venta() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }

    public String getNumReferencia() { return numReferencia; }
    public void setNumReferencia(String numReferencia) { this.numReferencia = numReferencia; }

    public String getClienteDoc() { return clienteDoc; }
    public void setClienteDoc(String clienteDoc) { this.clienteDoc = clienteDoc; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }
}
