
package com.realestate.leasetenant.util;

import com.realestate.leasetenant.dto.*;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PdfExportUtil {

    private static final Logger log = LoggerFactory.getLogger(PdfExportUtil.class);
    
    // Brand Corporate Color Swatches (Matching your Tailwind dashboard theme)
    private static final Color NAVY_PRIMARY = new Color(30, 58, 138);   // bg-blue-900
    private static final Color TEXT_DARK = new Color(30, 41, 59);       // text-slate-800
    private static final Color ZEBRA_LIGHT = new Color(248, 250, 252);  // bg-slate-50
    private static final Color BORDER_GRAY = new Color(226, 232, 240);  // border-slate-200

    // Typography Definition Tokens
    private static final Font FONT_TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, NAVY_PRIMARY);
    private static final Font FONT_META = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, Color.GRAY);
    private static final Font FONT_TH = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
    private static final Font FONT_TD = FontFactory.getFont(FontFactory.HELVETICA, 10, TEXT_DARK);
    private static final Font FONT_NUM = FontFactory.getFont(FontFactory.COURIER, 10, TEXT_DARK);

    private static void addDocumentHeader(Document doc, String title) throws DocumentException {
        Paragraph mainTitle = new Paragraph(title.toUpperCase(), FONT_TITLE);
        mainTitle.setSpacingAfter(4);
        doc.add(mainTitle);

        String stamp = "System Run Generation Executed: " + 
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + 
                " | Scope: Confidential Ledger Core Access Profile";
        Paragraph metadata = new Paragraph(stamp, FONT_META);
        metadata.setSpacingAfter(18);
        doc.add(metadata);
    }

    private static void formatCell(PdfPCell cell, Color bg, int align, int pad) {
        cell.setBackgroundColor(bg);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(pad);
        cell.setBorderColor(BORDER_GRAY);
    }

    /* ---------------- OCCUPANCY PDF ---------------- */
    public static byte[] occupancyPdf(List<OccupancyReportDTO> data) {
        log.info("Rendering styled document layout matrix grid matching Occupancy patterns.");
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            addDocumentHeader(doc, "Occupancy Rate Balance Log");

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4f, 1.5f, 1.5f, 1.5f, 2f});

            String[] headers = {"Property Asset Name", "Total Units", "Occupied", "Available", "Performance Rate"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Paragraph(h, FONT_TH));
                formatCell(cell, NAVY_PRIMARY, Element.ALIGN_CENTER, 8);
                table.addCell(cell);
            }

            boolean toggle = false;
            for (OccupancyReportDTO d : data) {
                Color rowBg = toggle ? ZEBRA_LIGHT : Color.WHITE;
                toggle = !toggle;

                PdfPCell c1 = new PdfPCell(new Paragraph(d.getPropertyName(), FONT_TD));
                formatCell(c1, rowBg, Element.ALIGN_LEFT, 6);
                table.addCell(c1);

                PdfPCell c2 = new PdfPCell(new Paragraph(String.valueOf(d.getTotalUnits()), FONT_NUM));
                formatCell(c2, rowBg, Element.ALIGN_CENTER, 6);
                table.addCell(c2);

                PdfPCell c3 = new PdfPCell(new Paragraph(String.valueOf(d.getOccupiedUnits()), FONT_NUM));
                formatCell(c3, rowBg, Element.ALIGN_CENTER, 6);
                table.addCell(c3);

                PdfPCell c4 = new PdfPCell(new Paragraph(String.valueOf(d.getAvailableUnits()), FONT_NUM));
                formatCell(c4, rowBg, Element.ALIGN_CENTER, 6);
                table.addCell(c4);

                PdfPCell c5 = new PdfPCell(new Paragraph("%.2f%%".formatted(d.getOccupancyRate()), FONT_NUM)); // Fixed: Using the correct method from OccupancyReportDTO
                formatCell(c5, rowBg, Element.ALIGN_RIGHT, 6);
                table.addCell(c5);
            }

            doc.add(table);
        } catch (Exception e) {
            log.error("Failed to generate styled PDF file stream output context.", e);
            throw new RuntimeException(e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    /* ---------------- DELINQUENCY PDF ---------------- */
    public static byte[] delinquencyPdf(List<DelinquencyAgingDTO> data) {
        log.info("Rendering styled document layout matrix grid matching Delinquency patterns.");
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            addDocumentHeader(doc, "Past Due Arrears Aging Directory");

            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{5f, 2.5f, 2.5f});

            String[] headers = {"Responsible Tenant Name", "Outstanding Amount", "Chronological Delay"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Paragraph(h, FONT_TH));
                formatCell(cell, NAVY_PRIMARY, Element.ALIGN_CENTER, 8);
                table.addCell(cell);
            }

            boolean toggle = false;
            for (DelinquencyAgingDTO d : data) {
                Color rowBg = toggle ? ZEBRA_LIGHT : Color.WHITE;
                toggle = !toggle;

                PdfPCell c1 = new PdfPCell(new Paragraph(d.getTenantName(), FONT_TD));
                formatCell(c1, rowBg, Element.ALIGN_LEFT, 6);
                table.addCell(c1);

                PdfPCell c2 = new PdfPCell(new Paragraph("$" + d.getAmountDue().toString(), FONT_NUM));
                formatCell(c2, rowBg, Element.ALIGN_RIGHT, 6);
                table.addCell(c2);

                PdfPCell c3 = new PdfPCell(new Paragraph(d.getSafeDaysOverdue() + " Days", FONT_NUM));
                formatCell(c3, rowBg, Element.ALIGN_CENTER, 6);
                table.addCell(c3);
            }

            doc.add(table);
        } catch (Exception e) {
            log.error("Failed to assemble operational aging metrics snapshot document.", e);
            throw new RuntimeException(e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    /* ---------------- MAINTENANCE KPI PDF ---------------- */
    public static byte[] maintenanceKpiPdf(MaintenanceKpiDTO kpi) {
        log.info("Rendering styled document layout matrix grid matching Maintenance metrics.");
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            addDocumentHeader(doc, "Maintenance Structural KPI Analytics");

            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);

            String[] headers = {"Open Repair Orders", "Active Work Requests", "Completed Fixes"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Paragraph(h, FONT_TH));
                formatCell(cell, NAVY_PRIMARY, Element.ALIGN_CENTER, 8);
                table.addCell(cell);
            }

            PdfPCell c1 = new PdfPCell(new Paragraph(String.valueOf(kpi.getOpenRequests()), FONT_NUM));
            formatCell(c1, Color.WHITE, Element.ALIGN_CENTER, 10);
            table.addCell(c1);

            PdfPCell c2 = new PdfPCell(new Paragraph(String.valueOf(kpi.getInProgressRequests()), FONT_NUM));
            formatCell(c2, Color.WHITE, Element.ALIGN_CENTER, 10);
            table.addCell(c2);

            PdfPCell c3 = new PdfPCell(new Paragraph(String.valueOf(kpi.getCompletedRequests()), FONT_NUM));
            formatCell(c3, Color.WHITE, Element.ALIGN_CENTER, 10);
            table.addCell(c3);

            doc.add(table);
        } catch (Exception e) {
            log.error("Failed to compile structural framework status items.", e);
            throw new RuntimeException(e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    /* ---------------- TAX PDF ---------------- */
    public static byte[] taxPdf(List<TaxReportDTO> data) {
        log.info("Rendering styled document layout matrix grid matching Tax records.");
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            addDocumentHeader(doc, "Owner Tax Statement Performance Summaries");

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);

            String[] headers = {"Owner Account Key", "Gross Rent Collection", "Operating Outlays", "Net Payout Settlement"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Paragraph(h, FONT_TH));
                formatCell(cell, NAVY_PRIMARY, Element.ALIGN_CENTER, 8);
                table.addCell(cell);
            }

            boolean toggle = false;
            for (TaxReportDTO t : data) {
                Color rowBg = toggle ? ZEBRA_LIGHT : Color.WHITE;
                toggle = !toggle;

                PdfPCell c1 = new PdfPCell(new Paragraph("#OWNER-ACC-" + t.getOwnerId(), FONT_TD));
                formatCell(c1, rowBg, Element.ALIGN_CENTER, 6);
                table.addCell(c1);

                PdfPCell c2 = new PdfPCell(new Paragraph("$" + t.getGrossRent().toString(), FONT_NUM));
                formatCell(c2, rowBg, Element.ALIGN_RIGHT, 6);
                table.addCell(c2);

                PdfPCell c3 = new PdfPCell(new Paragraph("-$" + t.getExpenses().toString(), FONT_NUM));
                formatCell(c3, rowBg, Element.ALIGN_RIGHT, 6);
                table.addCell(c3);

                PdfPCell c4 = new PdfPCell(new Paragraph("$" + t.getNetPayout().toString(), FONT_NUM));
                formatCell(c4, rowBg, Element.ALIGN_RIGHT, 6);
                table.addCell(c4);
            }

            doc.add(table);
        } catch (Exception e) {
            log.error("Failed to construct owner statement financial payload summaries.", e);
            throw new RuntimeException(e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }
}