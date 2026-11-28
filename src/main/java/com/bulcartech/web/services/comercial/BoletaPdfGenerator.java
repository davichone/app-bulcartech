package com.bulcartech.web.services.comercial;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
public class BoletaPdfGenerator {
    private static final float PAGE_WIDTH = PDRectangle.A4.getWidth();
    private static final float PAGE_HEIGHT = PDRectangle.A4.getHeight();
    private static final float LEFT = 42;
    private static final float RIGHT = PAGE_WIDTH - LEFT;
    private static final float DESC_X = LEFT + 12;
    private static final float DESC_WIDTH = 223;
    private static final float QTY_RIGHT = 350;
    private static final float PRICE_RIGHT = 445;
    private static final float TOTAL_RIGHT = RIGHT - 12;
    private static final float FOOTER_LIMIT = 66;
    private static final Color NAVY = new Color(16, 48, 81);
    private static final Color INK = new Color(25, 43, 63);
    private static final Color MUTED = new Color(69, 88, 111);
    private static final Color TINT = new Color(231, 240, 250);
    private static final Color STRIPE = new Color(246, 249, 253);
    private static final PDFont REGULAR = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private static final PDFont BOLD = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] generar(DatosBoleta datos) throws IOException {
        return generar(datos, "BOLETA DE VENTA");
    }

    byte[] generar(DatosBoleta datos, String tituloDocumento) throws IOException {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            document.getDocumentInformation().setTitle("Comprobante de venta " + safe(datos.codigoInterno()));
            document.getDocumentInformation().setAuthor("Bulcar Tech");

            Page page = firstPage(document, datos, 1, tituloDocumento);
            drawTableHeader(page);
            boolean stripe = false;
            for (Linea linea : datos.lineas()) {
                String description = safe(linea.descripcion());
                if (linea.codigo() != null && !linea.codigo().isBlank()) {
                    description += " (" + safe(linea.codigo()) + ")";
                }
                List<String> wrapped = wrap(description, REGULAR, 9, DESC_WIDTH);
                float rowHeight = Math.max(28, wrapped.size() * 12 + 13);
                if (page.y - rowHeight < FOOTER_LIMIT + 18) {
                    finishPage(page);
                    page = continuationPage(document, datos, page.number + 1, tituloDocumento);
                    drawTableHeader(page);
                }
                if (stripe) fillRect(page.stream, LEFT, page.y - rowHeight, RIGHT - LEFT, rowHeight, STRIPE);
                stripe = !stripe;
                float textY = page.y - 18;
                for (String line : wrapped) {
                    drawText(page.stream, REGULAR, 9, DESC_X, textY, line);
                    textY -= 12;
                }
                drawRight(page.stream, REGULAR, 9, QTY_RIGHT,
                        quantity(linea.cantidad()) + " " + safe(linea.unidad()), page.y - 18);
                drawRight(page.stream, REGULAR, 9, PRICE_RIGHT, money(linea.precioUnitario()), page.y - 18);
                drawRight(page.stream, BOLD, 9, TOTAL_RIGHT, money(linea.importe()), page.y - 18);
                page.y -= rowHeight;
                drawRule(page.stream, LEFT, page.y, RIGHT, 0.55f, 0.88f);
            }

            if (page.y - 112 < FOOTER_LIMIT) {
                finishPage(page);
                page = continuationPage(document, datos, page.number + 1, tituloDocumento);
            }
            drawTotals(page, datos);
            if (datos.observaciones() != null && !datos.observaciones().isBlank()) {
                List<String> notes = wrap(datos.observaciones(), REGULAR, 9, RIGHT - LEFT);
                if (page.y - 28 - notes.size() * 12 < FOOTER_LIMIT) {
                    finishPage(page);
                    page = continuationPage(document, datos, page.number + 1, tituloDocumento);
                }
                drawText(page.stream, BOLD, 8, LEFT, page.y - 12, "OBSERVACIONES", MUTED);
                drawLines(page.stream, notes, REGULAR, 9, LEFT, page.y - 28, 12);
            }
            finishPage(page);

            document.save(output);
            return output.toByteArray();
        }
    }

    private Page firstPage(PDDocument document, DatosBoleta datos, int number, String tituloDocumento) throws IOException {
        Page page = newPage(document, number);
        drawLogo(document, page.stream);

        float companyX = 134;
        float panelX = RIGHT - 177;
        float companyWidth = panelX - companyX - 16;
        float companyY = drawLines(page.stream, wrap(datos.empresaNombre(), BOLD, 13, companyWidth),
                BOLD, 13, companyX, 784, 16);
        drawText(page.stream, BOLD, 9, companyX, companyY - 3, "RUC " + placeholder(datos.empresaRuc()), NAVY);
        companyY = drawLines(page.stream, wrap("Domicilio: " + placeholder(datos.empresaDireccion()), REGULAR, 9, companyWidth),
                REGULAR, 9, companyX, companyY - 19, 12);
        if (datos.empresaTelefono() != null && !datos.empresaTelefono().isBlank()) {
            companyY = drawLines(page.stream, wrap("Teléfono: " + datos.empresaTelefono(), REGULAR, 9, companyWidth),
                    REGULAR, 9, companyX, companyY, 12);
        }

        List<String> numberLines = wrap(joinDocument(datos.serie(), datos.numero()), BOLD, 15, 151);
        List<String> referenceLines = wrap(safe(datos.codigoInterno()), REGULAR, 8, 151);
        float dateY = 754 - numberLines.size() * 17 - 3;
        float panelBottom = dateY - 34 - referenceLines.size() * 10;
        fillRect(page.stream, panelX, panelBottom, RIGHT - panelX, 801 - panelBottom, TINT);
        drawText(page.stream, BOLD, 11, panelX + 13, 780, tituloDocumento, NAVY);
        drawLines(page.stream, numberLines, BOLD, 15, panelX + 13, 754, 17);
        drawText(page.stream, REGULAR, 9, panelX + 13, dateY, "Fecha: " + date(datos.fecha()));
        drawText(page.stream, BOLD, 7, panelX + 13, dateY - 17, "CÓDIGO INTERNO", MUTED);
        drawLines(page.stream, referenceLines, REGULAR, 8, panelX + 13, dateY - 29, 10);

        float customerTop = Math.min(companyY, panelBottom) - 19;
        float customerNameY = customerTop - 36;
        List<String> customerName = wrap(datos.clienteNombre(), BOLD, 12, panelX - DESC_X - 12);
        float customerDocumentY = customerNameY - customerName.size() * 15 - 2;
        String address = datos.clienteDireccion();
        List<String> customerAddress = address == null || address.isBlank() ? List.of()
                : wrap("Dirección: " + address, REGULAR, 9, RIGHT - DESC_X - 12);
        float customerBottom = customerDocumentY - 13 - customerAddress.size() * 12;
        fillRect(page.stream, LEFT, customerBottom, RIGHT - LEFT, customerTop - customerBottom, STRIPE);
        drawRule(page.stream, LEFT, customerTop, RIGHT, 0.7f, 0.78f);
        drawText(page.stream, BOLD, 8, DESC_X, customerTop - 18, "CLIENTE", MUTED);
        drawLines(page.stream, customerName, BOLD, 12, DESC_X, customerNameY, 15);
        drawText(page.stream, REGULAR, 9, DESC_X, customerDocumentY,
                "Documento: " + joinDocument(datos.clienteTipoDocumento(), datos.clienteNumeroDocumento()));
        drawText(page.stream, BOLD, 8, panelX + 13, customerTop - 18, "FORMA DE PAGO", MUTED);
        drawText(page.stream, REGULAR, 10, panelX + 13, customerNameY, placeholder(datos.formaPago()));
        drawLines(page.stream, customerAddress, REGULAR, 9, DESC_X, customerDocumentY - 13, 12);
        page.y = customerBottom - 20;
        return page;
    }

    private Page continuationPage(PDDocument document, DatosBoleta datos, int number, String tituloDocumento) throws IOException {
        Page page = newPage(document, number);
        drawText(page.stream, BOLD, 11, LEFT, 790, tituloDocumento + " - CONTINUACIÓN", NAVY);
        drawRight(page.stream, REGULAR, 9, RIGHT, "Código interno: " + safe(datos.codigoInterno()), 790);
        drawRule(page.stream, LEFT, 774, RIGHT, 1, 0.35f);
        page.y = 760;
        return page;
    }

    private Page newPage(PDDocument document, int number) throws IOException {
        PDPage pdfPage = new PDPage(PDRectangle.A4);
        document.addPage(pdfPage);
        var stream = new PDPageContentStream(document, pdfPage);
        fillRect(stream, 0, PAGE_HEIGHT - 8, PAGE_WIDTH, 8, NAVY);
        return new Page(number, stream);
    }

    private void drawLogo(PDDocument document, PDPageContentStream stream) {
        try {
            ClassPathResource resource = new ClassPathResource("static/img/logo.png");
            if (!resource.exists()) return;
            byte[] logoBytes;
            try (var input = resource.getInputStream()) {
                logoBytes = input.readAllBytes();
            }
            PDImageXObject logo = PDImageXObject.createFromByteArray(document, logoBytes, "bulcartech-logo");
            float maxWidth = 80;
            float maxHeight = 64;
            float scale = Math.min(maxWidth / logo.getWidth(), maxHeight / logo.getHeight());
            stream.drawImage(logo, LEFT, 801 - logo.getHeight() * scale,
                    logo.getWidth() * scale, logo.getHeight() * scale);
        } catch (IOException | RuntimeException ignored) {

        }
    }

    private void drawTableHeader(Page page) throws IOException {
        float y = page.y - 16;
        fillRect(page.stream, LEFT, page.y - 26, RIGHT - LEFT, 26, NAVY);
        drawText(page.stream, BOLD, 8, DESC_X, y, "DESCRIPCIÓN", Color.WHITE);
        drawRight(page.stream, BOLD, 8, QTY_RIGHT, "CANTIDAD", y, Color.WHITE);
        drawRight(page.stream, BOLD, 8, PRICE_RIGHT, "P. UNITARIO", y, Color.WHITE);
        drawRight(page.stream, BOLD, 8, TOTAL_RIGHT, "IMPORTE", y, Color.WHITE);
        page.y -= 26;
    }

    private void drawTotals(Page page, DatosBoleta datos) throws IOException {
        float top = page.y - 18;
        float boxLeft = RIGHT - 218;
        fillRect(page.stream, boxLeft, top - 47, RIGHT - boxLeft, 47, STRIPE);
        drawText(page.stream, REGULAR, 9, boxLeft + 12, top - 18, "Subtotal", MUTED);
        drawRight(page.stream, REGULAR, 9, TOTAL_RIGHT, money(datos.subtotal()), top - 18);
        drawText(page.stream, REGULAR, 9, boxLeft + 12, top - 35, "IGV", MUTED);
        drawRight(page.stream, REGULAR, 9, TOTAL_RIGHT, money(datos.igv()), top - 35);
        fillRect(page.stream, boxLeft, top - 82, RIGHT - boxLeft, 35, NAVY);
        drawText(page.stream, BOLD, 10, boxLeft + 12, top - 69, "TOTAL", Color.WHITE);
        drawRight(page.stream, BOLD, 15, TOTAL_RIGHT, money(datos.total()), top - 70, Color.WHITE);
        page.y = top - 94;
    }

    private void finishPage(Page page) throws IOException {
        drawRule(page.stream, LEFT, 52, RIGHT, 0.6f, 0.7f);
        drawText(page.stream, REGULAR, 7.5f, LEFT, 37,
                "Representación imprimible de la venta. No acredita emisión electrónica ante SUNAT.", MUTED);
        drawRight(page.stream, REGULAR, 8, RIGHT, "Página " + page.number, 37, MUTED);
        page.stream.close();
    }

    private void drawText(PDPageContentStream stream, PDFont font, float size,
                          float x, float y, String value) throws IOException {
        drawText(stream, font, size, x, y, value, INK);
    }

    private void drawText(PDPageContentStream stream, PDFont font, float size,
                          float x, float y, String value, Color color) throws IOException {
        stream.setNonStrokingColor(color);
        stream.beginText();
        stream.setFont(font, size);
        stream.newLineAtOffset(x, y);
        stream.showText(safe(value));
        stream.endText();
    }

    private void drawRight(PDPageContentStream stream, PDFont font, float size,
                           float rightX, String value, float y) throws IOException {
        drawRight(stream, font, size, rightX, value, y, INK);
    }

    private void drawRight(PDPageContentStream stream, PDFont font, float size,
                           float rightX, String value, float y, Color color) throws IOException {
        String text = safe(value);
        float width = font.getStringWidth(text) / 1000 * size;
        drawText(stream, font, size, rightX - width, y, text, color);
    }

    private float drawLines(PDPageContentStream stream, List<String> lines, PDFont font, float size,
                            float x, float y, float leading) throws IOException {
        for (String line : lines) {
            drawText(stream, font, size, x, y, line);
            y -= leading;
        }
        return y;
    }

    private void fillRect(PDPageContentStream stream, float x, float y, float width, float height, Color fill)
            throws IOException {
        stream.setNonStrokingColor(fill);
        stream.addRect(x, y, width, height);
        stream.fill();
    }

    private void drawRule(PDPageContentStream stream, float x1, float y,
                          float x2, float width, float gray) throws IOException {
        stream.setStrokingColor(gray);
        stream.setLineWidth(width);
        stream.moveTo(x1, y);
        stream.lineTo(x2, y);
        stream.stroke();
    }

    private List<String> wrap(String value, PDFont font, float size, float maxWidth) throws IOException {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : safe(value).split("\\s+")) {
            while (font.getStringWidth(word) / 1000 * size > maxWidth) {
                if (!current.isEmpty()) {
                    lines.add(current.toString());
                    current.setLength(0);
                }
                int end = 1;
                while (end < word.length() && font.getStringWidth(word.substring(0, end + 1)) / 1000 * size <= maxWidth) {
                    end++;
                }
                lines.add(word.substring(0, end));
                word = word.substring(end);
            }
            String candidate = current.isEmpty() ? word : current + " " + word;
            if (!current.isEmpty() && font.getStringWidth(candidate) / 1000 * size > maxWidth) {
                lines.add(current.toString());
                current = new StringBuilder(word);
            } else {
                current = new StringBuilder(candidate);
            }
        }
        if (!current.isEmpty()) lines.add(current.toString());
        return lines.isEmpty() ? List.of("") : lines;
    }

    private String safe(String value) {
        if (value == null || value.isBlank()) return "-";
        StringBuilder normalized = new StringBuilder();
        value.codePoints().forEach(codePoint -> {
            if ((codePoint >= 32 && codePoint <= 126) || (codePoint >= 160 && codePoint <= 255))
                normalized.appendCodePoint(codePoint);
            else if (codePoint == '’' || codePoint == '‘') normalized.append('\'');
            else if (codePoint == '\n' || codePoint == '\r' || codePoint == '\t') normalized.append(' ');
            else normalized.append('?');
        });
        return normalized.toString().trim();
    }

    private String placeholder(String value) {
        return value == null || value.isBlank() ? "No registrado" : safe(value);
    }

    private String joinDocument(String type, String number) {
        String left = type == null || type.isBlank() ? "" : safe(type) + " ";
        String right = number == null || number.isBlank() ? "No registrado" : safe(number);
        return left + right;
    }

    private String date(LocalDate date) {
        return date == null ? "No registrada" : DATE_FORMAT.format(date);
    }

    private String money(BigDecimal amount) {
        DecimalFormat format = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(java.util.Locale.US));
        return "S/ " + format.format(amount == null ? BigDecimal.ZERO : amount);
    }

    private String quantity(BigDecimal value) {
        DecimalFormat format = new DecimalFormat("#,##0.###", DecimalFormatSymbols.getInstance(java.util.Locale.US));
        return format.format(value == null ? BigDecimal.ZERO : value);
    }

    public record Linea(String descripcion, String codigo, String unidad,
                        BigDecimal cantidad, BigDecimal precioUnitario, BigDecimal importe) {}

    public record DatosBoleta(String codigoInterno, LocalDate fecha, String tipoDocumento,
                              String serie, String numero, String formaPago,
                              String empresaNombre, String empresaRuc, String empresaDireccion,
                              String empresaTelefono, String clienteNombre,
                              String clienteTipoDocumento, String clienteNumeroDocumento,
                              String clienteDireccion, List<Linea> lineas,
                              BigDecimal subtotal, BigDecimal igv, BigDecimal total,
                              String observaciones) {}

    private static final class Page {
        private final int number;
        private final PDPageContentStream stream;
        private float y;

        private Page(int number, PDPageContentStream stream) {
            this.number = number;
            this.stream = stream;
        }
    }
}
