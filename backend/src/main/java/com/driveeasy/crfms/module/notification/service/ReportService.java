package com.driveeasy.crfms.module.notification.service;

import com.driveeasy.crfms.module.booking.model.Booking;
import com.driveeasy.crfms.module.booking.model.BookingStatus;
import com.driveeasy.crfms.module.booking.model.Rental;
import com.driveeasy.crfms.module.booking.model.RentalStatus;
import com.driveeasy.crfms.module.booking.repository.BookingRepository;
import com.driveeasy.crfms.module.booking.repository.RentalRepository;
import com.driveeasy.crfms.module.branch.model.Branch;
import com.driveeasy.crfms.module.branch.repository.BranchRepository;
import com.driveeasy.crfms.module.maintenance.model.MaintenanceRecord;
import com.driveeasy.crfms.module.maintenance.model.MaintenanceStatus;
import com.driveeasy.crfms.module.maintenance.repository.MaintenanceRecordRepository;
import com.driveeasy.crfms.module.notification.contract.IBranchReporting;
import com.driveeasy.crfms.module.notification.model.Report;
import com.driveeasy.crfms.module.notification.repository.ReportRepository;
import com.driveeasy.crfms.module.payment.model.Invoice;
import com.driveeasy.crfms.module.payment.repository.InvoiceRepository;
import com.driveeasy.crfms.module.vehicle.model.Vehicle;
import com.driveeasy.crfms.module.vehicle.model.VehicleStatus;
import com.driveeasy.crfms.module.vehicle.repository.VehicleRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportService implements IBranchReporting {

    private final BranchRepository branchRepository;
    private final BookingRepository bookingRepository;
    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final MaintenanceRecordRepository maintenanceRepository;
    private final InvoiceRepository invoiceRepository;
    private final ReportRepository reportRepository;

    public ReportService(
            BranchRepository branchRepository,
            BookingRepository bookingRepository,
            RentalRepository rentalRepository,
            VehicleRepository vehicleRepository,
            MaintenanceRecordRepository maintenanceRepository,
            InvoiceRepository invoiceRepository,
            ReportRepository reportRepository
    ) {
        this.branchRepository = branchRepository;
        this.bookingRepository = bookingRepository;
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.invoiceRepository = invoiceRepository;
        this.reportRepository = reportRepository;
    }

    @Override
    public Map<String, Object> getAnalyticsDashboard() {
        List<Branch> branches = branchRepository.findAll();
        List<Booking> bookings = bookingRepository.findAll();
        List<Rental> rentals = rentalRepository.findAll();
        List<Vehicle> vehicles = vehicleRepository.findAll();
        List<MaintenanceRecord> maintenance = maintenanceRepository.findAll();
        List<Invoice> invoices = invoiceRepository.findAll();

        Map<Long, String> branchNames = branches.stream()
                .collect(Collectors.toMap(Branch::getBranchId, Branch::getBranchName));

        // 1. Revenue per Branch
        Map<Long, Double> revenueMap = new HashMap<>();
        for (Branch b : branches) {
            revenueMap.put(b.getBranchId(), 0.0);
        }
        for (Booking b : bookings) {
            if (b.getStatus() != BookingStatus.CANCELLED && b.getPickupBranchId() != null) {
                revenueMap.merge(b.getPickupBranchId(), b.getRentalCost(), Double::sum);
            }
        }
        List<Map<String, Object>> revenueByBranch = branches.stream().map(b -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("branchId", b.getBranchId());
            item.put("branchName", b.getBranchName());
            item.put("city", b.getCity());
            item.put("revenue", Math.round(revenueMap.getOrDefault(b.getBranchId(), 0.0)));
            return item;
        }).collect(Collectors.toList());

        // 2. Fleet Usage Breakdown
        Map<VehicleStatus, Long> statusCounts = vehicles.stream()
                .collect(Collectors.groupingBy(Vehicle::getStatus, Collectors.counting()));
        List<Map<String, Object>> fleetUsage = Arrays.stream(VehicleStatus.values()).map(st -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("status", st.name());
            item.put("count", statusCounts.getOrDefault(st, 0L));
            return item;
        }).collect(Collectors.toList());

        // 3. Active & Late Rentals
        List<Rental> activeRentals = rentals.stream()
                .filter(r -> r.getStatus() == RentalStatus.ACTIVE)
                .collect(Collectors.toList());
        Map<Long, Booking> bookingMap = bookings.stream()
                .collect(Collectors.toMap(Booking::getBookingId, b -> b));
        long lateRentalsCount = activeRentals.stream().filter(r -> {
            Booking b = bookingMap.get(r.getBookingId());
            return b != null && b.getReturnDate() != null && b.getReturnDate().isBefore(LocalDate.now());
        }).count();

        // 4. Most Rented Vehicles
        Map<Long, Long> vehicleBookingCounts = bookings.stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .collect(Collectors.groupingBy(Booking::getVehicleId, Collectors.counting()));
        List<Map<String, Object>> topVehicles = vehicles.stream()
                .map(v -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("vehicleId", v.getVehicleId());
                    m.put("name", v.getMake() + " " + v.getModel());
                    m.put("registrationNo", v.getRegistrationNo());
                    m.put("category", v.getCategory());
                    m.put("rentalsCount", vehicleBookingCounts.getOrDefault(v.getVehicleId(), 0L));
                    return m;
                })
                .sorted((a, b) -> Long.compare((Long) b.get("rentalsCount"), (Long) a.get("rentalsCount")))
                .limit(6)
                .collect(Collectors.toList());

        // 5. Maintenance Alerts
        List<MaintenanceRecord> alerts = maintenance.stream()
                .filter(m -> m.getStatus() == MaintenanceStatus.OVERDUE || m.getStatus() == MaintenanceStatus.SCHEDULED)
                .collect(Collectors.toList());

        double totalRevenue = bookings.stream()
                .filter(b -> b.getStatus() != BookingStatus.CANCELLED)
                .mapToDouble(Booking::getRentalCost).sum();
        double totalSurcharges = invoices.stream().mapToDouble(Invoice::getTotalChargesAmount).sum();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalRevenue", Math.round(totalRevenue + totalSurcharges));
        result.put("totalVehicles", vehicles.size());
        result.put("activeRentalsCount", activeRentals.size());
        result.put("lateRentalsCount", lateRentalsCount);
        result.put("maintenanceAlertsCount", alerts.size());
        result.put("revenueByBranch", revenueByBranch);
        result.put("fleetUsage", fleetUsage);
        result.put("topVehicles", topVehicles);
        result.put("maintenanceAlerts", alerts);
        result.put("branchNames", branchNames);
        return result;
    }

    @Override
    public byte[] exportReportPdf(String reportType, Long branchId) {
        reportRepository.save(new Report(reportType, branchId, "ALL_TIME"));
        List<String[]> rows = buildReportRows(reportType, branchId);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 30, 30, 30, 30);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, new Color(15, 23, 42));
            doc.add(new Paragraph("DriveEasy Rentals — " + reportType + " Report", titleFont));
            doc.add(new Paragraph("Generated: " + LocalDate.now()));
            doc.add(Chunk.NEWLINE);

            if (!rows.isEmpty()) {
                PdfPTable table = new PdfPTable(rows.get(0).length);
                table.setWidthPercentage(100);
                for (int r = 0; r < rows.size(); r++) {
                    for (String cellVal : rows.get(r)) {
                        PdfPCell cell = new PdfPCell(new Phrase(cellVal != null ? cellVal : ""));
                        if (r == 0) {
                            cell.setBackgroundColor(new Color(30, 41, 59));
                            cell.setPhrase(new Phrase(cellVal, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE)));
                        }
                        cell.setPadding(6);
                        table.addCell(cell);
                    }
                }
                doc.add(table);
            }
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export PDF report", e);
        }
    }

    @Override
    public byte[] exportReportExcel(String reportType, Long branchId) {
        reportRepository.save(new Report(reportType, branchId, "ALL_TIME"));
        List<String[]> rows = buildReportRows(reportType, branchId);

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(reportType);
            for (int r = 0; r < rows.size(); r++) {
                Row row = sheet.createRow(r);
                String[] cols = rows.get(r);
                for (int c = 0; c < cols.length; c++) {
                    row.createCell(c).setCellValue(cols[c] != null ? cols[c] : "");
                }
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to export Excel report", e);
        }
    }

    private List<String[]> buildReportRows(String reportType, Long branchId) {
        List<String[]> rows = new ArrayList<>();
        switch (reportType.toUpperCase()) {
            case "FLEET_UTILIZATION" -> {
                rows.add(new String[]{"Vehicle ID", "Reg No", "Make & Model", "Category", "Branch ID", "Status", "Mileage (km)", "Rate/Day (PKR)"});
                for (Vehicle v : vehicleRepository.findAll()) {
                    if (branchId == null || branchId.equals(v.getBranchId())) {
                        rows.add(new String[]{
                                String.valueOf(v.getVehicleId()), v.getRegistrationNo(),
                                v.getMake() + " " + v.getModel(), v.getCategory(),
                                String.valueOf(v.getBranchId()), v.getStatus().name(),
                                String.valueOf(v.getMileage()), String.valueOf(v.getRatePerDay())
                        });
                    }
                }
            }
            case "MAINTENANCE" -> {
                rows.add(new String[]{"ID", "Vehicle ID", "Type", "Due Date", "Due Mileage", "Status", "Cost (PKR)", "Notes"});
                for (MaintenanceRecord m : maintenanceRepository.findAll()) {
                    rows.add(new String[]{
                            String.valueOf(m.getMaintenanceId()), String.valueOf(m.getVehicleId()),
                            m.getType(), String.valueOf(m.getDueDate()),
                            String.valueOf(m.getDueMileage()), m.getStatus().name(),
                            String.valueOf(m.getCost()), m.getNotes()
                    });
                }
            }
            case "LATE_DAMAGES" -> {
                rows.add(new String[]{"Invoice ID", "Rental ID", "Base Rent (PKR)", "Surcharges (PKR)", "Deposit Applied", "Net Payable (PKR)"});
                for (Invoice inv : invoiceRepository.findAll()) {
                    rows.add(new String[]{
                            String.valueOf(inv.getInvoiceId()), String.valueOf(inv.getRentalId()),
                            String.valueOf(inv.getBaseRentalCost()), String.valueOf(inv.getTotalChargesAmount()),
                            String.valueOf(inv.getSecurityDepositApplied()), String.valueOf(inv.getNetPayable())
                    });
                }
            }
            default -> { // REVENUE
                rows.add(new String[]{"Booking #", "Customer ID", "Vehicle ID", "Pickup Date", "Return Date", "Status", "Rental Cost (PKR)"});
                for (Booking b : bookingRepository.findAll()) {
                    if (branchId == null || branchId.equals(b.getPickupBranchId())) {
                        rows.add(new String[]{
                                b.getBookingNumber(), String.valueOf(b.getCustomerId()),
                                String.valueOf(b.getVehicleId()), String.valueOf(b.getPickupDate()),
                                String.valueOf(b.getReturnDate()), b.getStatus().name(),
                                String.valueOf(b.getRentalCost())
                        });
                    }
                }
            }
        }
        return rows;
    }
}
