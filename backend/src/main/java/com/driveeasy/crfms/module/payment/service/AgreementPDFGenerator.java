package com.driveeasy.crfms.module.payment.service;

import com.driveeasy.crfms.module.booking.model.Booking;
import com.driveeasy.crfms.module.payment.model.Charge;
import com.driveeasy.crfms.module.payment.model.Invoice;
import com.driveeasy.crfms.module.payment.model.RentalAgreement;
import com.driveeasy.crfms.module.user.model.Customer;
import com.driveeasy.crfms.module.vehicle.model.Vehicle;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

/**
 * Single Responsibility Principle (SRP):
 * Generates downloadable PDF contracts (RentalAgreement) and final settlement Invoices.
 */
@Service
public class AgreementPDFGenerator {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public byte[] generateAgreementPdf(RentalAgreement agreement, Booking booking, Customer customer, Vehicle vehicle) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(15, 23, 42));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(37, 99, 235));
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);

            Paragraph header = new Paragraph("DRIVEEASY RENTALS — DIGITAL RENTAL AGREEMENT", titleFont);
            header.setSpacingAfter(8);
            doc.add(header);

            doc.add(new Paragraph("Booking Number: " + booking.getBookingNumber(), subFont));
            doc.add(new Paragraph("Agreement Status: " + (agreement.isSigned() ? "DIGITALLY SIGNED (OTP VERIFIED)" : "PENDING SIGNATURE"), bodyFont));
            if (agreement.getSignedAt() != null) {
                doc.add(new Paragraph("Signed At: " + agreement.getSignedAt().toString(), bodyFont));
            }
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            addRow(table, "Customer Name", customer != null ? customer.getFullName() : "N/A");
            addRow(table, "CNIC", customer != null ? String.valueOf(customer.getCnic()) : "N/A");
            addRow(table, "Vehicle", vehicle != null ? vehicle.getMake() + " " + vehicle.getModel() + " (" + vehicle.getRegistrationNo() + ")" : "N/A");
            addRow(table, "Category", vehicle != null ? vehicle.getCategory() : "N/A");
            addRow(table, "Service Mode", booking.isWithDriver() ? "Chauffeur-Driven" : "Self-Drive");
            addRow(table, "Pickup Date", booking.getPickupDate() != null ? booking.getPickupDate().format(DATE_FMT) : "N/A");
            addRow(table, "Return Date", booking.getReturnDate() != null ? booking.getReturnDate().format(DATE_FMT) : "N/A");
            addRow(table, "Base Rental Cost", String.format("PKR %,.2f", booking.getRentalCost()));
            addRow(table, "Security Deposit Held", String.format("PKR %,.2f", booking.getSecurityDeposit()));
            doc.add(table);

            doc.add(Chunk.NEWLINE);
            doc.add(new Paragraph("Terms & Conditions:", subFont));
            doc.add(new Paragraph(agreement.getTermsContent() != null ? agreement.getTermsContent() : "Standard DriveEasy Rentals Terms apply.", bodyFont));

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Agreement PDF", e);
        }
    }

    public byte[] generateInvoicePdf(Invoice invoice, Booking booking, Customer customer, Vehicle vehicle) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 40, 40, 40, 40);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(15, 23, 42));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, new Color(37, 99, 235));
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.BLACK);

            doc.add(new Paragraph("DRIVEEASY RENTALS — FINAL SETTLEMENT INVOICE", titleFont));
            doc.add(new Paragraph("Invoice #" + invoice.getInvoiceId() + " | Booking #" + (booking != null ? booking.getBookingNumber() : ""), subFont));
            doc.add(new Paragraph("Customer: " + (customer != null ? customer.getFullName() : "N/A") +
                    " | Vehicle: " + (vehicle != null ? vehicle.getMake() + " " + vehicle.getModel() + " (" + vehicle.getRegistrationNo() + ")" : "N/A")));
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{2f, 4f, 2f});
            addHeaderCell(table, "Charge Type");
            addHeaderCell(table, "Description");
            addHeaderCell(table, "Amount (PKR)");

            for (Charge c : invoice.getCharges()) {
                table.addCell(c.getChargeType());
                table.addCell(c.getDescription() != null ? c.getDescription() : "");
                table.addCell(String.format("%,.2f", c.getCalculatedAmount()));
            }
            doc.add(table);
            doc.add(Chunk.NEWLINE);

            doc.add(new Paragraph(String.format("Prepaid Base Rental Cost: PKR %,.2f", invoice.getBaseRentalCost()), boldFont));
            doc.add(new Paragraph(String.format("Total Post-Rental Surcharges: PKR %,.2f", invoice.getTotalChargesAmount()), boldFont));
            doc.add(new Paragraph(String.format("Security Deposit Applied: PKR %,.2f", invoice.getSecurityDepositApplied()), boldFont));

            if (invoice.getNetPayable() < 0) {
                doc.add(new Paragraph(String.format("REFUND OWED TO CUSTOMER: PKR %,.2f", Math.abs(invoice.getNetPayable())), subFont));
            } else {
                doc.add(new Paragraph(String.format("ADDITIONAL BALANCE DUE: PKR %,.2f", invoice.getNetPayable()), subFont));
            }

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate Invoice PDF", e);
        }
    }

    private void addRow(PdfPTable table, String label, String value) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10)));
        c1.setBackgroundColor(new Color(241, 245, 249));
        c1.setPadding(6);
        PdfPCell c2 = new PdfPCell(new Phrase(value, FontFactory.getFont(FontFactory.HELVETICA, 10)));
        c2.setPadding(6);
        table.addCell(c1);
        table.addCell(c2);
    }

    private void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
        cell.setBackgroundColor(new Color(30, 41, 59));
        cell.setPadding(6);
        table.addCell(cell);
    }
}
