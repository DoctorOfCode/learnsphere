package com.learnsphere.util;

import com.learnsphere.model.Certificate;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * Generates styled landscape PDF completion certificates using OpenPDF.
 */
public final class PdfCertificateUtil {

    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("MMMM dd, yyyy").withZone(ZoneOffset.UTC);

    private PdfCertificateUtil() {
    }

    /**
     * Renders a verifiable certificate PDF byte array for a completed course.
     */
    public static byte[] renderCertificatePdf(Certificate cert) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 56, 56, 48, 48);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            // Outer border frame
            PdfContentByte canvas = writer.getDirectContent();
            Rectangle outer = new Rectangle(24, 24, PageSize.A4.rotate().getWidth() - 24,
                    PageSize.A4.rotate().getHeight() - 24);
            outer.setBorder(Rectangle.BOX);
            outer.setBorderWidth(3f);
            outer.setBorderColor(new Color(79, 70, 229)); // LearnSphere Indigo
            canvas.rectangle(outer);

            Rectangle inner = new Rectangle(32, 32, PageSize.A4.rotate().getWidth() - 32,
                    PageSize.A4.rotate().getHeight() - 32);
            inner.setBorder(Rectangle.BOX);
            inner.setBorderWidth(1f);
            inner.setBorderColor(new Color(13, 148, 136)); // Accent Teal
            canvas.rectangle(inner);

            Font brandFont = new Font(Font.HELVETICA, 14, Font.BOLD, new Color(79, 70, 229));
            Font titleFont = new Font(Font.HELVETICA, 30, Font.BOLD, new Color(15, 23, 42));
            Font subtitleFont = new Font(Font.HELVETICA, 13, Font.NORMAL, new Color(100, 116, 139));
            Font recipientFont = new Font(Font.TIMES_ROMAN, 32, Font.BOLDITALIC, new Color(15, 23, 42));
            Font courseFont = new Font(Font.HELVETICA, 20, Font.BOLD, new Color(13, 148, 136));
            Font metaFont = new Font(Font.HELVETICA, 11, Font.NORMAL, new Color(71, 85, 105));

            Paragraph brand = new Paragraph("LEARNSPHERE · LEARN WITHOUT LIMITS", brandFont);
            brand.setAlignment(Element.ALIGN_CENTER);
            brand.setSpacingAfter(14f);
            document.add(brand);

            Paragraph heading = new Paragraph("CERTIFICATE OF COMPLETION", titleFont);
            heading.setAlignment(Element.ALIGN_CENTER);
            heading.setSpacingAfter(18f);
            document.add(heading);

            Paragraph certify = new Paragraph("This proudly certifies that", subtitleFont);
            certify.setAlignment(Element.ALIGN_CENTER);
            certify.setSpacingAfter(12f);
            document.add(certify);

            Paragraph student = new Paragraph(cert.getStudentName(), recipientFont);
            student.setAlignment(Element.ALIGN_CENTER);
            student.setSpacingAfter(14f);
            document.add(student);

            Paragraph completedLine = new Paragraph("has successfully completed 100% of the curriculum for", subtitleFont);
            completedLine.setAlignment(Element.ALIGN_CENTER);
            completedLine.setSpacingAfter(10f);
            document.add(completedLine);

            Paragraph course = new Paragraph(cert.getCourseTitle(), courseFont);
            course.setAlignment(Element.ALIGN_CENTER);
            course.setSpacingAfter(36f);
            document.add(course);

            PdfPTable footer = new PdfPTable(3);
            footer.setWidthPercentage(90);
            footer.addCell(createFooterCell("Instructor\n" + cert.getInstructorName(), metaFont, Element.ALIGN_LEFT));
            footer.addCell(createFooterCell("Issued On\n"
                    + (cert.getIssuedAt() != null ? DATE_FMT.format(cert.getIssuedAt()) : "Today"),
                    metaFont, Element.ALIGN_CENTER));
            footer.addCell(createFooterCell("Verification ID\n" + cert.getCertificateCode(),
                    metaFont, Element.ALIGN_RIGHT));
            document.add(footer);

            document.close();
            return out.toByteArray();
        } catch (DocumentException ex) {
            throw new IllegalStateException("Failed to generate certificate PDF", ex);
        }
    }

    private static PdfPCell createFooterCell(String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.TOP);
        cell.setBorderColorTop(new Color(203, 213, 225));
        cell.setPaddingTop(8f);
        cell.setHorizontalAlignment(align);
        return cell;
    }
}
