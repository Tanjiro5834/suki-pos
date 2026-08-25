package service;

import java.awt.print.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import model.CartItem;
import model.Sale;
import model.Staff;

public class ReceiptService {

    private static final DateTimeFormatter TIMESTAMP_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String buildReceiptText(Sale sale, List<CartItem> items, Staff cashier) {
        StringBuilder sb = new StringBuilder();
        sb.append("        SUKI POS\n");
        sb.append("------------------------\n");
        sb.append("Sale #").append(sale.getId()).append("\n");
        sb.append(LocalDateTime.now().format(TIMESTAMP_FMT)).append("\n");
        sb.append("Cashier: ").append(cashier != null ? cashier.getName() : "N/A").append("\n");
        sb.append("------------------------\n");

        for (CartItem item : items) {
            sb.append(String.format("%-16s x%-3d %8.2f%n",
                    truncate(item.getProduct().getName(), 16),
                    item.getQty(),
                    item.getSubtotal()));
        }

        sb.append("------------------------\n");
        sb.append(String.format("TOTAL: %19.2f%n", sale.getTotalAmount()));
        sb.append("Payment: ").append(sale.getPaymentType()).append("\n");
        sb.append("========================\n");
        sb.append("     Salamat po!\n");
        return sb.toString();
    }

    private String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    /** Sends the receipt text to the default system printer. */
    public void print(String receiptText) throws PrinterException {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) return Printable.NO_SUCH_PAGE;

            graphics.setFont(new java.awt.Font("Monospaced", java.awt.Font.PLAIN, 10));
            int y = (int) pageFormat.getImageableY() + 12;
            int x = (int) pageFormat.getImageableX();

            for (String line : receiptText.split("\n")) {
                graphics.drawString(line, x, y);
                y += 12;
            }
            return Printable.PAGE_EXISTS;
        });

        if (job.printDialog()) {
            job.print();
        }
    }

    public Path saveToFile(String receiptText, Sale sale) throws IOException {
        Path dir = Paths.get("receipts");
        Files.createDirectories(dir);
        Path file = dir.resolve("receipt_" + sale.getId() + ".pdf");

        String[] lines = receiptText.split("\n");
        float fontSize = 10f;
        float leading = 12f;
        float margin = 40f;
        float pageWidth = 220f;
        float pageHeight = margin * 2 + leading * (lines.length + 1);

        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(new PDRectangle(pageWidth, pageHeight));
            doc.addPage(page);

            PDFont font = new PDType1Font(Standard14Fonts.FontName.COURIER);

            try (PDPageContentStream content = new PDPageContentStream(doc, page)) {
                content.setFont(font, fontSize);
                content.beginText();
                content.newLineAtOffset(margin, pageHeight - margin);
                content.setLeading(leading);

                for (String line : lines) {
                    content.showText(sanitize(line));
                    content.newLine();
                }
                content.endText();
            }

            doc.save(file.toFile());
        }

        return file;
    }

    private String sanitize(String line) {
        return line.replace("₱", "PHP ");
    }
}