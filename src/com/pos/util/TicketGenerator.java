package com.pos.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.pos.model.DetalleVenta;
import com.pos.model.Venta;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;

public class TicketGenerator {

    // ======== DATOS DE LA EMPRESA (Configurar aquí) ========
    private static final String EMPRESA_NOMBRE = "MI EMPRESA S.A.C.";
    private static final String EMPRESA_RUC = "20XXXXXXXXX";
    private static final String EMPRESA_DIRECCION = "Av. Principal 123, Lima, Perú";
    private static final String EMPRESA_TELEFONO = "Tel: (01) 234-5678";

    public static void generarPDF(Venta venta, List<DetalleVenta> detalles) {
        // Ancho tipo ticket térmico 80mm ≈ 226 pts
        Rectangle pageSize = new Rectangle(226, 800);
        Document document = new Document(pageSize, 10, 10, 10, 10);

        try {
            String fileName = "tickets/ticket_" + venta.getId() + ".pdf";
            java.io.File directory = new java.io.File("tickets");
            if (!directory.exists()) directory.mkdir();

            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(fileName));
            document.open();

            // ===== FUENTES =====
            Font fontEmpresa = new Font(Font.HELVETICA, 11, Font.BOLD);
            Font fontTitulo = new Font(Font.HELVETICA, 10, Font.BOLD);
            Font fontNormal = new Font(Font.HELVETICA, 8, Font.NORMAL);
            Font fontSmall = new Font(Font.HELVETICA, 7, Font.NORMAL);
            Font fontBoldSmall = new Font(Font.HELVETICA, 8, Font.BOLD);
            Font fontTotal = new Font(Font.HELVETICA, 10, Font.BOLD);
            Font fontLegal = new Font(Font.HELVETICA, 6, Font.ITALIC);

            // ===== ENCABEZADO DE LA EMPRESA =====
            Paragraph pEmpresa = new Paragraph(EMPRESA_NOMBRE, fontEmpresa);
            pEmpresa.setAlignment(Element.ALIGN_CENTER);
            document.add(pEmpresa);

            Paragraph pRuc = new Paragraph("RUC: " + EMPRESA_RUC, fontNormal);
            pRuc.setAlignment(Element.ALIGN_CENTER);
            document.add(pRuc);

            Paragraph pDir = new Paragraph(EMPRESA_DIRECCION, fontSmall);
            pDir.setAlignment(Element.ALIGN_CENTER);
            document.add(pDir);

            Paragraph pTel = new Paragraph(EMPRESA_TELEFONO, fontSmall);
            pTel.setAlignment(Element.ALIGN_CENTER);
            document.add(pTel);

            addLineSeparator(document);

            // ===== TIPO DE COMPROBANTE =====
            String tipoDoc = venta.getTipoDocumento();
            String tituloDoc = tipoDoc.equals("BOLETA") ? "BOLETA DE VENTA ELECTRÓNICA" : "FACTURA ELECTRÓNICA";
            Paragraph pTituloDoc = new Paragraph(tituloDoc, fontTitulo);
            pTituloDoc.setAlignment(Element.ALIGN_CENTER);
            document.add(pTituloDoc);

            // Serie y Correlativo
            String serie = tipoDoc.equals("BOLETA") ? "B001" : "F001";
            String correlativo = String.format("%s-%06d", serie, venta.getId());
            Paragraph pCorr = new Paragraph(correlativo, fontTitulo);
            pCorr.setAlignment(Element.ALIGN_CENTER);
            document.add(pCorr);

            // Fecha
            String fechaStr = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new Date());
            Paragraph pFecha = new Paragraph("Fecha: " + fechaStr, fontNormal);
            pFecha.setAlignment(Element.ALIGN_CENTER);
            document.add(pFecha);

            addLineSeparator(document);

            // ===== DATOS DEL CLIENTE =====
            if (venta.getClienteNombre() != null && !venta.getClienteNombre().isEmpty()) {
                document.add(new Paragraph("Cliente: " + venta.getClienteNombre(), fontNormal));
                String docLabel = tipoDoc.equals("BOLETA") ? "DNI" : "RUC";
                document.add(new Paragraph(docLabel + ": " + venta.getClienteDoc(), fontNormal));
                addLineSeparator(document);
            }

            // ===== TABLA DE PRODUCTOS =====
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{3.5f, 0.8f, 1.2f, 1.5f});
            table.setSpacingBefore(3);

            // Cabeceras con fondo gris
            addCellHeader(table, "Producto", fontBoldSmall);
            addCellHeader(table, "Cant", fontBoldSmall);
            addCellHeader(table, "P.U.", fontBoldSmall);
            addCellHeader(table, "Importe", fontBoldSmall);

            for (DetalleVenta dv : detalles) {
                addCellBody(table, dv.getNombreProducto(), fontSmall, Element.ALIGN_LEFT);
                addCellBody(table, String.valueOf(dv.getCantidad()), fontSmall, Element.ALIGN_CENTER);
                addCellBody(table, String.format("%.2f", dv.getPrecioUnitario()), fontSmall, Element.ALIGN_RIGHT);
                addCellBody(table, String.format("%.2f", dv.getSubtotal()), fontSmall, Element.ALIGN_RIGHT);
            }
            document.add(table);

            addLineSeparator(document);

            // ===== DESGLOSE IGV =====
            double total = venta.getTotal();
            double subtotal = total / 1.18;
            double igv = total - subtotal;

            PdfPTable tableTotals = new PdfPTable(2);
            tableTotals.setWidthPercentage(100);
            tableTotals.setWidths(new float[]{3, 2});

            addTotalRow(tableTotals, "Op. Gravada:", String.format("S/ %.2f", subtotal), fontNormal);
            addTotalRow(tableTotals, "IGV (18%):", String.format("S/ %.2f", igv), fontNormal);
            addTotalRow(tableTotals, "TOTAL:", String.format("S/ %.2f", total), fontTotal);

            document.add(tableTotals);

            addLineSeparator(document);

            // ===== INFORMACIÓN DE PAGO =====
            document.add(new Paragraph("Método de Pago: " + venta.getMetodoPago(), fontNormal));
            if (venta.getNumReferencia() != null && !venta.getNumReferencia().isEmpty()) {
                document.add(new Paragraph("Nro. Referencia: " + venta.getNumReferencia(), fontNormal));
            }

            addLineSeparator(document);

            // ===== CÓDIGO QR =====
            // Formato SUNAT: RUC|TIPO_DOC|SERIE|CORRELATIVO|IGV|TOTAL|FECHA|DOC_CLIENTE
            String qrContent = String.join("|",
                    EMPRESA_RUC,
                    tipoDoc.equals("BOLETA") ? "03" : "01",
                    serie,
                    String.format("%06d", venta.getId()),
                    String.format("%.2f", igv),
                    String.format("%.2f", total),
                    fechaStr,
                    venta.getClienteDoc() != null ? venta.getClienteDoc() : ""
            );

            Image qrImage = generarQRImage(qrContent, writer);
            if (qrImage != null) {
                qrImage.setAlignment(Element.ALIGN_CENTER);
                qrImage.scaleToFit(120, 120);
                document.add(qrImage);
            }

            // ===== PIE DE PÁGINA =====
            Paragraph pLegal = new Paragraph("Representación impresa de la " +
                    (tipoDoc.equals("BOLETA") ? "boleta" : "factura") +
                    " electrónica.", fontLegal);
            pLegal.setAlignment(Element.ALIGN_CENTER);
            pLegal.setSpacingBefore(3);
            document.add(pLegal);

            Paragraph pGracias = new Paragraph("¡Gracias por su compra!", fontBoldSmall);
            pGracias.setAlignment(Element.ALIGN_CENTER);
            pGracias.setSpacingBefore(5);
            document.add(pGracias);

            Paragraph pConsulta = new Paragraph("Consulte su comprobante en: www.sunat.gob.pe", fontLegal);
            pConsulta.setAlignment(Element.ALIGN_CENTER);
            document.add(pConsulta);

            System.out.println("✅ Comprobante PDF generado: " + fileName);
        } catch (Exception e) {
            System.err.println("❌ Error generando comprobante: " + e.getMessage());
            e.printStackTrace();
        } finally {
            document.close();
        }
    }

    // ===== MÉTODOS AUXILIARES =====

    private static void addLineSeparator(Document doc) throws DocumentException {
        Paragraph line = new Paragraph("─────────────────────────────────",
                new Font(Font.HELVETICA, 6, Font.NORMAL, new Color(180, 180, 180)));
        line.setAlignment(Element.ALIGN_CENTER);
        line.setSpacingBefore(3);
        line.setSpacingAfter(3);
        doc.add(line);
    }

    private static void addCellHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new Color(230, 230, 230));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(3);
        cell.setBorderWidth(0.5f);
        cell.setBorderColor(new Color(200, 200, 200));
        table.addCell(cell);
    }

    private static void addCellBody(PdfPTable table, String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(alignment);
        cell.setPadding(2);
        cell.setBorderWidth(0.3f);
        cell.setBorderColor(new Color(220, 220, 220));
        table.addCell(cell);
    }

    private static void addTotalRow(PdfPTable table, String label, String value, Font font) {
        PdfPCell cellLabel = new PdfPCell(new Phrase(label, font));
        cellLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cellLabel.setBorderWidth(0);
        cellLabel.setPadding(2);
        table.addCell(cellLabel);

        PdfPCell cellValue = new PdfPCell(new Phrase(value, font));
        cellValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
        cellValue.setBorderWidth(0);
        cellValue.setPadding(2);
        table.addCell(cellValue);
    }

    private static Image generarQRImage(String content, PdfWriter writer) {
        try {
            QRCodeWriter qrWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrWriter.encode(content, BarcodeFormat.QR_CODE, 200, 200);

            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            BufferedImage buffImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    buffImage.setRGB(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(buffImage, "png", baos);
            Image qrImg = Image.getInstance(baos.toByteArray());
            return qrImg;
        } catch (WriterException | java.io.IOException e) {
            System.err.println("⚠️ Error generando QR: " + e.getMessage());
            return null;
        }
    }
}
