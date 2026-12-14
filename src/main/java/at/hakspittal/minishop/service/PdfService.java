package at.hakspittal.minishop.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import at.hakspittal.minishop.view.OrderConfirmationView;
import at.hakspittal.minishop.view.OrderItemView;

@Service
public class PdfService {

    public ResponseEntity<byte[]> downloadInvoice(OrderConfirmationView order) throws IOException {
        String number = String.format(Locale.ROOT, "RE-%04d-%05d", order.getOrderDate().getYear(), order.getOrderId());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"Rechnung-" + number + ".pdf\"")
                .cacheControl(CacheControl.noStore())
                .body(createInvoice(order, number));
    }

    private byte[] createInvoice(OrderConfirmationView order, String number) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        BaseFont base = BaseFont.createFont("font-fallback/LiberationSans-Regular.ttf",
                BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        Color accent = new Color(22, 76, 91);
        Font text = new Font(base, 11);
        Font bold = new Font(base, 11, Font.BOLD);
        NumberFormat euros = NumberFormat.getCurrencyInstance(Locale.GERMANY);

        try (Document document = new Document(PageSize.A4, 45, 45, 48, 48)) {
            PdfWriter.getInstance(document, output);
            document.open();
            document.add(new Paragraph("MiniShop", new Font(base, 22, Font.BOLD, accent)));
            Paragraph title = new Paragraph("Rechnung " + number, new Font(base, 17, Font.BOLD));
            title.setSpacingBefore(14);
            document.add(title);
            String date = order.getOrderDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            document.add(new Paragraph("Rechnungsdatum: " + date, text));
            Paragraph recipient = new Paragraph("Rechnungsempfänger", new Font(base, 10, Font.BOLD, accent));
            recipient.setSpacingBefore(22);
            document.add(recipient);
            document.add(new Paragraph(order.getRecipientName(), bold));
            document.add(new Paragraph(order.getAddress(), text));

            PdfPTable table = new PdfPTable(new float[] { 46, 12, 21, 21 });
            table.setWidthPercentage(100);
            table.setSpacingBefore(24);
            table.getDefaultCell().setPadding(6);
            table.getDefaultCell().setBorderColor(Color.LIGHT_GRAY);
            table.getDefaultCell().setBackgroundColor(new Color(226, 239, 241));
            addRow(table, bold, "Produkt", "Anzahl", "Einzelpreis", "Summe");
            table.setHeaderRows(1);
            table.getDefaultCell().setBackgroundColor(Color.WHITE);
            // Letzte Position und Gesamtbetrag beim Seitenwechsel zusammenhalten.
            PdfPTable summary = PdfPTable.shallowCopy(table);
            summary.setHeaderRows(0);
            summary.setSpacingBefore(0);
            var items = order.getItems().iterator();
            while (items.hasNext()) {
                OrderItemView item = items.next();
                PdfPTable target = items.hasNext() ? table : summary;
                addRow(target, text, item.getName(), Integer.toString(item.getQuantity()),
                        euros.format(item.getUnitPrice()), euros.format(item.getLineTotal()));
            }
            summary.getDefaultCell().setBackgroundColor(new Color(226, 239, 241));
            summary.getDefaultCell().setColspan(3);
            summary.addCell(new Phrase("Gesamtbetrag", bold));
            summary.getDefaultCell().setColspan(1);
            summary.addCell(new Phrase(euros.format(new BigDecimal(order.getTotal())), bold));
            PdfPCell lastRows = new PdfPCell();
            lastRows.setPadding(0);
            lastRows.addElement(summary);
            lastRows.setColspan(4);
            lastRows.setBorder(0);
            table.addCell(lastRows);
            document.add(table);
        }
        return output.toByteArray();
    }

    private void addRow(PdfPTable table, Font font, String name, String quantity, String price, String sum) {
        table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(new Phrase(name, font));
        table.getDefaultCell().setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(new Phrase(quantity, font));
        table.addCell(new Phrase(price, font));
        table.addCell(new Phrase(sum, font));
    }
}
