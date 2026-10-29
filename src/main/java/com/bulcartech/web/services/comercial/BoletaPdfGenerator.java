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
    private static final float LEFT = 42;
    private static final float RIGHT = PAGE_WIDTH - LEFT;
    private static final float DESC_X = LEFT + 4;
    private static final float DESC_WIDTH = 250;
    private static final float QTY_RIGHT = 358;
    private static final float PRICE_RIGHT = 454;
    private static final float TOTAL_RIGHT = RIGHT - 2;
    private static final float FOOTER_LIMIT = 66;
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
            for (Linea linea : datos.lineas()) {
                String description = safe(linea.descripcion());
                if (linea.codigo() != null && !linea.codigo().isBlank()) {
                    description += " (" + safe(linea.codigo()) + ")";
                }
                List<String> wrapped = wrap(description, REGULAR, 9, DESC_WIDTH);
                float rowHeight = Math.max(22, wrapped.size() * 12 + 8);
                if (page.y - rowHeight < FOOTER_LIMIT + 18) {
                    finishPage(page);
                    page = continuationPage(document, datos, page.number + 1);
                    drawTableHeader(page);
                }

                float textY = page.y - 14;
                for (String line : wrapped) {
                    drawText(page.stream, REGULAR, 9, DESC_X, textY, line);
                    textY -= 12;
                }
                drawRight(page.stream, REGULAR, 9, QTY_RIGHT,
                        quantity(linea.cantidad()) + " " + safe(linea.unidad()), page.y - 14);
                drawRight(page.stream, REGULAR, 9, PRICE_RIGHT, money(linea.precioUnitario()), page.y - 14);
                drawRight(page.stream, BOLD, 9, TOTAL_RIGHT, money(linea.importe()), page.y - 14);
                page.y -= rowHeight;
                drawRule(page.stream, LEFT, page.y, RIGHT, 0.55f, 0.88f);
            }

            float totalsHeight = datos.observaciones() == null || datos.observaciones().isBlank() ? 112 : 160;
            if (page.y - totalsHeight < FOOTER_LIMIT + 8) {
                finishPage(page);
                page = continuationPage(document, datos, page.number + 1);
            }
            drawTotals(page, datos);
            finishPage(page);

            document.save(output);
            return output.toByteArray();
        }
    }

    private Page firstPage(PDDocument document, DatosBoleta datos, int number, String tituloDocumento) throws IOException {
        Page page = newPage(document, number);
        drawLogo(document, page.stream);

        float companyY = 786;
        drawText(page.stream, BOLD, 11, 150, companyY, safe(datos.empresaNombre()));
        companyY -= 16;
        drawText(page.stream, REGULAR, 9, 150, companyY, "RUC: " + placeholder(datos.empresaRuc()));
        companyY -= 13;
        for (String line : wrap("Domicilio: " + placeholder(datos.empresaDireccion()), REGULAR, 8, 220)) {
            drawText(page.stream, REGULAR, 8, 150, companyY, line);
            companyY -= 11;
        }
        if (datos.empresaTelefono() != null && !datos.empresaTelefono().isBlank()) {
            drawText(page.stream, REGULAR, 8, 150, companyY, "Teléfono: " + safe(datos.empresaTelefono()));
        }

        drawRight(page.stream, BOLD, 11, RIGHT, tituloDocumento, 786);
        drawRight(page.stream, REGULAR, 9, RIGHT, "Tipo: " + placeholder(datos.tipoDocumento()), 768);
        String documentNumber = joinDocument(datos.serie(), datos.numero());
        drawRight(page.stream, REGULAR, 9, RIGHT, "Nro.: " + documentNumber, 753);
        drawRight(page.stream, REGULAR, 9, RIGHT, "Fecha: " + date(datos.fecha()), 738);
        drawRight(page.stream, REGULAR, 8, RIGHT, "Código interno: " + safe(datos.codigoInterno()), 723);

        drawRule(page.stream, LEFT, 704, RIGHT, 1.2f, 0.25f);
        drawText(page.stream, BOLD, 9, LEFT + 3, 688, "CLIENTE");
        drawText(page.stream, REGULAR, 9, LEFT + 62, 688, safe(datos.clienteNombre()));
        drawText(page.stream, REGULAR, 9, LEFT + 3, 671,
                "Documento: " + joinDocument(datos.clienteTipoDocumento(), datos.clienteNumeroDocumento()));
        drawText(page.stream, REGULAR, 9, 310, 671, "Forma de pago: " + placeholder(datos.formaPago()));
        if (datos.clienteDireccion() != null && !datos.clienteDireccion().isBlank()) {
            drawText(page.stream, REGULAR, 8, LEFT + 3, 656, "Dirección: " + safe(datos.clienteDireccion()));
        }
        drawRule(page.stream, LEFT, 644, RIGHT, 0.7f, 0.65f);
        page.y = 630;
        return page;
    }

    private Page continuationPage(PDDocument document, DatosBoleta datos, int number) throws IOException {
        Page page = newPage(document, number);
        drawText(page.stream, BOLD, 11, LEFT, 790, "COMPROBANTE DE VENTA - CONTINUACIÓN");
        drawRight(page.stream, REGULAR, 9, RIGHT, "Código interno: " + safe(datos.codigoInterno()), 790);
        drawRule(page.stream, LEFT, 774, RIGHT, 1, 0.35f);
        page.y = 760;
        return page;
    }

    private Page newPage(PDDocument document, int number) throws IOException {
        PDPage pdfPage = new PDPage(PDRectangle.A4);
        document.addPage(pdfPage);
        return new Page(number, new PDPageContentStream(document, pdfPage));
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
            float maxWidth = 92;
            float maxHeight = 56;
            float scale = Math.min(maxWidth / logo.getWidth(), maxHeight / logo.getHeight());
            stream.drawImage(logo, LEFT, 735, logo.getWidth() * scale, logo.getHeight() * scale);
        } catch (IOException | RuntimeException ignored) {
            // El comprobante sigue siendo legible cuando el logo no está disponible.
        }
    }

    private void drawTableHeader(Page page) throws IOException {
        float y = page.y - 5;
        drawText(page.stream, BOLD, 8, DESC_X, y, "DESCRIPCIÓN");
        drawRight(page.stream, BOLD, 8, QTY_RIGHT, "CANTIDAD", y);
        drawRight(page.stream, BOLD, 8, PRICE_RIGHT, "P. UNITARIO", y);
        drawRight(page.stream, BOLD, 8, TOTAL_RIGHT, "IMPORTE", y);
        page.y -= 15;
        drawRule(page.stream, LEFT, page.y, RIGHT, 1, 0.25f);
        page.y -= 7;
    }

    private void drawTotals(Page page, DatosBoleta datos) throws IOException {
        page.y -= 10;
        float rightLabel = RIGHT - 112;
        drawRight(page.stream, REGULAR, 9, rightLabel, "Subtotal", page.y);
        drawRight(page.stream, REGULAR, 9, TOTAL_RIGHT, money(datos.subtotal()), page.y);
        page.y -= 16;
        drawRight(page.stream, REGULAR, 9, rightLabel, "IGV", page.y);
        drawRight(page.stream, REGULAR, 9, TOTAL_RIGHT, money(datos.igv()), page.y);
        page.y -= 19;
        drawRule(page.stream, rightLabel - 15, page.y + 9, RIGHT, 0.8f, 0.55f);
        drawRight(page.stream, BOLD, 12, rightLabel, "TOTAL", page.y);
        drawRight(page.stream, BOLD, 12, TOTAL_RIGHT, money(datos.total()), page.y);
        page.y -= 24;

        if (datos.observaciones() != null && !datos.observaciones().isBlank()) {
            drawText(page.stream, BOLD, 8, LEFT + 3, page.y, "Observaciones:");
            page.y -= 12;
            for (String line : wrap(datos.observaciones(), REGULAR, 8, RIGHT - LEFT - 8)) {
                drawText(page.stream, REGULAR, 8, LEFT + 3, page.y, line);
                page.y -= 11;
            }
        }
        page.y -= 4;
        drawText(page.stream, REGULAR, 7, LEFT + 3, page.y,
                "Representación imprimible de la venta. No acredita emisión electrónica ante SUNAT.");
    }

    private void finishPage(Page page) throws IOException {
        drawRule(page.stream, LEFT, 52, RIGHT, 0.6f, 0.7f);
        drawText(page.stream, REGULAR, 7, LEFT, 39, "Bulcar Tech | Documento generado por el sistema");
        drawRight(page.stream, REGULAR, 7, RIGHT, "Página " + page.number, 39);
        page.stream.close();
    }

    private void drawText(PDPageContentStream stream, PDFont font, float size,
                          float x, float y, String value) throws IOException {
        stream.beginText();
        stream.setFont(font, size);
        stream.newLineAtOffset(x, y);
        stream.showText(safe(value));
        stream.endText();
    }

    private void drawRight(PDPageContentStream stream, PDFont font, float size,
                           float rightX, String value, float y) throws IOException {
        String text = safe(value);
        float width = font.getStringWidth(text) / 1000 * size;
        drawText(stream, font, size, rightX - width, y, text);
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
            if (codePoint >= 32 && codePoint <= 255) normalized.appendCodePoint(codePoint);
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
