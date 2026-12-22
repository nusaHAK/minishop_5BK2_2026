package at.hakspittal.minishop.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import org.junit.jupiter.api.Test;
import org.openpdf.text.pdf.PdfReader;
import org.openpdf.text.pdf.parser.PdfTextExtractor;

import at.hakspittal.minishop.view.OrderConfirmationView;
import at.hakspittal.minishop.view.OrderItemView;

class PdfServiceTest {

    @Test
    void createsReadableInvoiceAcrossPages() throws IOException {
        var item = new OrderItemView("Kopfhörer " + "extra lang ".repeat(10), 2,
                new BigDecimal("12.50"), new BigDecimal("25.00"));
        var order = new OrderConfirmationView(42, LocalDateTime.of(2026, 12, 14, 10, 0),
                "Anna Müller", "Teststraße 7, 9800 Spittal, Österreich", Collections.nCopies(60, item), "1500.00");

        var response = new PdfService().downloadInvoice(order);
        assertThat(response.getHeaders().getContentDisposition().getFilename()).isEqualTo("Rechnung-RE-2026-00042.pdf");
        try (PdfReader reader = new PdfReader(response.getBody())) {
            assertThat(reader.getNumberOfPages()).isGreaterThan(1);
            PdfTextExtractor extractor = new PdfTextExtractor(reader);
            String first = extractor.getTextFromPage(1);
            assertThat(first).contains("MiniShop", "RE-2026-00042", "14.12.2026", "Anna Müller",
                    "Teststraße", "Österreich", "Kopfhörer", "12,50", "25,00", "€");
            int positions = 0;
            for (int page = 1; page <= reader.getNumberOfPages(); page++) {
                String content = extractor.getTextFromPage(page);
                assertThat(content).contains("Einzelpreis");
                positions += content.split("Kopfhörer", -1).length - 1;
            }
            assertThat(positions).isEqualTo(60);
            assertThat(extractor.getTextFromPage(reader.getNumberOfPages())).contains("Kopfhörer", "Gesamtbetrag", "1.500,00");
        }
    }
}
