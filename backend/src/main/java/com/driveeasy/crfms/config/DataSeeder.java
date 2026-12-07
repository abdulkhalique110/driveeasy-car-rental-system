package com.driveeasy.crfms.config;

import com.driveeasy.crfms.module.booking.model.*;
import com.driveeasy.crfms.module.booking.repository.BookingRepository;
import com.driveeasy.crfms.module.booking.repository.DriverAssignmentRepository;
import com.driveeasy.crfms.module.booking.repository.RentalRepository;
import com.driveeasy.crfms.module.branch.model.Branch;
import com.driveeasy.crfms.module.branch.repository.BranchRepository;
import com.driveeasy.crfms.module.maintenance.model.*;
import com.driveeasy.crfms.module.maintenance.repository.InspectionRepository;
import com.driveeasy.crfms.module.maintenance.repository.MaintenanceRecordRepository;
import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.notification.model.Complaint;
import com.driveeasy.crfms.module.notification.model.ComplaintStatus;
import com.driveeasy.crfms.module.notification.model.Feedback;
import com.driveeasy.crfms.module.notification.repository.ComplaintRepository;
import com.driveeasy.crfms.module.notification.repository.FeedbackRepository;
import com.driveeasy.crfms.module.payment.model.*;
import com.driveeasy.crfms.module.payment.repository.InvoiceRepository;
import com.driveeasy.crfms.module.payment.repository.PaymentRepository;
import com.driveeasy.crfms.module.payment.service.AgreementRepository;
import com.driveeasy.crfms.module.user.model.*;
import com.driveeasy.crfms.module.user.repository.UserRepository;
import com.driveeasy.crfms.module.vehicle.model.*;
import com.driveeasy.crfms.module.vehicle.repository.GPSDeviceRepository;
import com.driveeasy.crfms.module.vehicle.repository.VehicleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BranchRepository branchRepository;
    private final VehicleRepository vehicleRepository;
    private final GPSDeviceRepository gpsDeviceRepository;
    private final BookingRepository bookingRepository;
    private final RentalRepository rentalRepository;
    private final DriverAssignmentRepository driverAssignmentRepository;
    private final InspectionRepository inspectionRepository;
    private final MaintenanceRecordRepository maintenanceRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final AgreementRepository agreementRepository;
    private final FeedbackRepository feedbackRepository;
    private final ComplaintRepository complaintRepository;
    private final PasswordEncoder passwordEncoder;
    private final INotifier notifier;

    public DataSeeder(
            UserRepository userRepository,
            BranchRepository branchRepository,
            VehicleRepository vehicleRepository,
            GPSDeviceRepository gpsDeviceRepository,
            BookingRepository bookingRepository,
            RentalRepository rentalRepository,
            DriverAssignmentRepository driverAssignmentRepository,
            InspectionRepository inspectionRepository,
            MaintenanceRecordRepository maintenanceRepository,
            InvoiceRepository invoiceRepository,
            PaymentRepository paymentRepository,
            AgreementRepository agreementRepository,
            FeedbackRepository feedbackRepository,
            ComplaintRepository complaintRepository,
            PasswordEncoder passwordEncoder,
            INotifier notifier
    ) {
        this.userRepository = userRepository;
        this.branchRepository = branchRepository;
        this.vehicleRepository = vehicleRepository;
        this.gpsDeviceRepository = gpsDeviceRepository;
        this.bookingRepository = bookingRepository;
        this.rentalRepository = rentalRepository;
        this.driverAssignmentRepository = driverAssignmentRepository;
        this.inspectionRepository = inspectionRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.agreementRepository = agreementRepository;
        this.feedbackRepository = feedbackRepository;
        this.complaintRepository = complaintRepository;
        this.passwordEncoder = passwordEncoder;
        this.notifier = notifier;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        // 1. Seed 8 Branches across Lahore, Karachi, Islamabad
        List<Branch> branches = branchRepository.saveAll(List.of(
                new Branch("Gulberg Main Hub", "Lahore", "45-B MM Alam Road, Gulberg III", "042-35751100"),
                new Branch("DHA Phase 5 Branch", "Lahore", "Plot 12, Sector C, DHA Phase 5", "042-37182200"),
                new Branch("Allama Iqbal Airport Desk", "Lahore", "Arrivals Concourse, LHE Airport", "042-99031300"),
                new Branch("Clifton Block 4 Hub", "Karachi", "Marine Drive, Block 4, Clifton", "021-35864400"),
                new Branch("Shahrah-e-Faisal Branch", "Karachi", "Progressive Plaza, Shahrah-e-Faisal", "021-34535500"),
                new Branch("Jinnah Airport Desk", "Karachi", "Jinnah International Arrivals", "021-99076600"),
                new Branch("Blue Area F-7 Hub", "Islamabad", "Jinnah Avenue, Blue Area F-7", "051-2807700"),
                new Branch("F-10 Markaz Branch", "Islamabad", "Plot 8, F-10 Markaz", "051-2298800")
        ));

        Long lhrGulberg = branches.get(0).getBranchId();
        Long lhrDha = branches.get(1).getBranchId();
        Long lhrAirport = branches.get(2).getBranchId();
        Long khiClifton = branches.get(3).getBranchId();
        Long khiFaisal = branches.get(4).getBranchId();
        Long khiAirport = branches.get(5).getBranchId();
        Long isbBlue = branches.get(6).getBranchId();
        Long isbF10 = branches.get(7).getBranchId();

        String pass = passwordEncoder.encode("Pass@123");

        // 2. Seed Demo Users
        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPasswordHash(pass);
        admin.setFullName("Abdul Khalique (Admin)");
        admin.setEmail("admin@driveeasy.pk");
        admin.setPhone("0300-1110001");
        admin.setClearanceLevel("SUPER_ADMIN");
        userRepository.save(admin);

        FleetManager manager = new FleetManager();
        manager.setUsername("manager");
        manager.setPasswordHash(pass);
        manager.setFullName("Tariq Mahmood (Fleet Manager)");
        manager.setEmail("fleet@driveeasy.pk");
        manager.setPhone("0300-2220002");
        manager.setDepartment("National Fleet Logistics");
        userRepository.save(manager);

        BranchStaff staffLhr = new BranchStaff();
        staffLhr.setUsername("staff_lhr");
        staffLhr.setPasswordHash(pass);
        staffLhr.setFullName("Usman Raza (Gulberg Counter)");
        staffLhr.setEmail("gulberg@driveeasy.pk");
        staffLhr.setPhone("0300-3330003");
        staffLhr.setBranchId(lhrGulberg);
        staffLhr.setEmployeeCode("EMP-LHR-01");
        userRepository.save(staffLhr);

        Driver driverAli = new Driver();
        driverAli.setUsername("driver_ali");
        driverAli.setPasswordHash(pass);
        driverAli.setFullName("Muhammad Ali");
        driverAli.setEmail("ali.driver@driveeasy.pk");
        driverAli.setPhone("0321-4440004");
        driverAli.setLicenseNo("LHR-HTV-9910");
        driverAli.setAvailability(DriverAvailability.AVAILABLE);
        driverAli.setTripCount(14);
        driverAli = userRepository.save(driverAli);

        Driver driverHamza = new Driver();
        driverHamza.setUsername("driver_hamza");
        driverHamza.setPasswordHash(pass);
        driverHamza.setFullName("Hamza Siddiqui");
        driverHamza.setEmail("hamza.driver@driveeasy.pk");
        driverHamza.setPhone("0322-4440005");
        driverHamza.setLicenseNo("KHI-HTV-5520");
        driverHamza.setAvailability(DriverAvailability.AVAILABLE);
        driverHamza.setTripCount(9);
        userRepository.save(driverHamza);

        // Customer Sara: Age 26, APPROVED
        Customer sara = new Customer();
        sara.setUsername("customer_sara");
        sara.setPasswordHash(pass);
        sara.setFullName("Sara Khan");
        sara.setEmail("sara.khan@gmail.com");
        sara.setPhone("0333-5550005");
        sara.setCnic("35202-4455667-2");
        sara.setLicenseNo("DL-LHR-88210");
        sara.setLicenseExpiry(LocalDate.now().plusYears(3));
        sara.setDateOfBirth(LocalDate.now().minusYears(26));
        sara.setAddress("House 18-B, Gulberg III, Lahore");
        sara.setVerificationStatus(VerificationStatus.APPROVED);
        sara.setCnicFrontUrl("https://placehold.co/400x240/e2e8f0/1e293b?text=CNIC+Front+Verified");
        sara.setCnicBackUrl("https://placehold.co/400x240/e2e8f0/1e293b?text=CNIC+Back+Verified");
        sara.setLicenseImageUrl("https://placehold.co/400x240/dbeafe/1e40af?text=Driving+License+Valid");
        sara = userRepository.save(sara);

        // Customer Bilal: Age 19, APPROVED (Under-21 Self-Drive Block demo!)
        Customer bilal = new Customer();
        bilal.setUsername("customer_bilal");
        bilal.setPasswordHash(pass);
        bilal.setFullName("Bilal Ahmed");
        bilal.setEmail("bilal.ahmed@gmail.com");
        bilal.setPhone("0345-6660006");
        bilal.setCnic("35201-7788990-1");
        bilal.setLicenseNo("DL-LHR-19002");
        bilal.setLicenseExpiry(LocalDate.now().plusYears(2));
        bilal.setDateOfBirth(LocalDate.now().minusYears(19));
        bilal.setAddress("24-K Model Town, Lahore");
        bilal.setVerificationStatus(VerificationStatus.APPROVED);
        bilal.setCnicFrontUrl("https://placehold.co/400x240/e2e8f0/1e293b?text=CNIC+Front+Bilal");
        bilal.setCnicBackUrl("https://placehold.co/400x240/e2e8f0/1e293b?text=CNIC+Back+Bilal");
        bilal.setLicenseImageUrl("https://placehold.co/400x240/dbeafe/1e40af?text=License+Age+19");
        userRepository.save(bilal);

        // Pending Customer for Verification Queue demo
        Customer zara = new Customer();
        zara.setUsername("customer_zara");
        zara.setPasswordHash(pass);
        zara.setFullName("Zara Malik");
        zara.setEmail("zara.malik@gmail.com");
        zara.setPhone("0301-7770007");
        zara.setCnic("61101-1234567-8");
        zara.setLicenseNo("DL-ISB-44109");
        zara.setLicenseExpiry(LocalDate.now().plusYears(2));
        zara.setDateOfBirth(LocalDate.now().minusYears(24));
        zara.setAddress("Street 14, F-7/2, Islamabad");
        zara.setVerificationStatus(VerificationStatus.PENDING);
        zara.setCnicFrontUrl("https://placehold.co/400x240/fef3c7/92400e?text=CNIC+Front+Pending");
        zara.setCnicBackUrl("https://placehold.co/400x240/fef3c7/92400e?text=CNIC+Back+Pending");
        zara.setLicenseImageUrl("https://placehold.co/400x240/fef3c7/92400e?text=License+Pending");
        userRepository.save(zara);

        // 3. Seed 16 Vehicles across all 5 Categories
        Vehicle v1 = saveVehicle(new Economy(), "LEA-24-101", "Suzuki", "Alto VXL", 2024, 4, "Petrol", TransmissionType.AUTOMATIC, 12400, 4500, lhrGulberg, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?auto=format&fit=crop&w=800&q=80", 31.5204, 74.3587);
        Vehicle v2 = saveVehicle(new Economy(), "LEA-23-102", "Suzuki", "Cultus VXR", 2023, 5, "Petrol", TransmissionType.MANUAL, 28500, 4800, lhrDha, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1590362891991-f776e747a588?auto=format&fit=crop&w=800&q=80", 31.4697, 74.4060);
        Vehicle v3 = saveVehicle(new Economy(), "KHI-24-103", "Kia", "Picanto", 2024, 4, "Petrol", TransmissionType.AUTOMATIC, 9800, 5200, khiClifton, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1503376780353-7e6692767b70?auto=format&fit=crop&w=800&q=80", 24.8138, 67.0299);
        Vehicle v4 = saveVehicle(new Economy(), "ICT-24-104", "Toyota", "Yaris 1.3", 2024, 5, "Petrol", TransmissionType.MANUAL, 15200, 6000, isbBlue, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1541899481282-d53bffe3c35d?auto=format&fit=crop&w=800&q=80", 33.7077, 73.0498);

        Vehicle v5 = saveVehicle(new Sedan(), "LEA-24-201", "Toyota", "Corolla Altis 1.6", 2024, 5, "Petrol", TransmissionType.AUTOMATIC, 18900, 7500, lhrGulberg, VehicleStatus.BOOKED,
                "https://images.unsplash.com/photo-1621007947382-bb3c3994e3fb?auto=format&fit=crop&w=800&q=80", 31.5150, 74.3450);
        Vehicle v6 = saveVehicle(new Sedan(), "LEA-23-202", "Honda", "Civic RS Turbo", 2023, 5, "Petrol", TransmissionType.AUTOMATIC, 24100, 9500, lhrAirport, VehicleStatus.RENTED,
                "https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=800&q=80", 31.5216, 74.4036);
        Vehicle v7 = saveVehicle(new Sedan(), "KHI-24-203", "Hyundai", "Elantra GLS", 2024, 5, "Petrol", TransmissionType.AUTOMATIC, 11300, 8800, khiFaisal, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=800&q=80", 24.8607, 67.0694);
        Vehicle v8 = saveVehicle(new Sedan(), "ICT-23-204", "Honda", "City Aspire", 2023, 5, "Petrol", TransmissionType.MANUAL, 31000, 6800, isbF10, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1552519507-da3b142c6e3d?auto=format&fit=crop&w=800&q=80", 33.6940, 73.0125);

        Vehicle v9 = saveVehicle(new SUV(), "LEA-24-301", "Toyota", "Fortuner Sigma 4", 2024, 7, "Diesel", TransmissionType.AUTOMATIC, 14500, 15000, lhrDha, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1519641471654-76ce0107ad1b?auto=format&fit=crop&w=800&q=80", 31.4720, 74.4100);
        Vehicle v10 = saveVehicle(new SUV(), "ICT-24-302", "Kia", "Sportage AWD", 2024, 5, "Petrol", TransmissionType.AUTOMATIC, 16200, 12000, isbBlue, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1533473359331-0135ef1b58bf?auto=format&fit=crop&w=800&q=80", 33.7100, 73.0550);
        Vehicle v11 = saveVehicle(new SUV(), "KHI-23-303", "Hyundai", "Tucson AWD", 2023, 5, "Petrol", TransmissionType.AUTOMATIC, 29400, 11500, khiAirport, VehicleStatus.UNDER_MAINTENANCE,
                "https://images.unsplash.com/photo-1502877338535-766e1452684a?auto=format&fit=crop&w=800&q=80", 24.9065, 67.1608);

        Vehicle v12 = saveVehicle(new LuxuryCar(), "ICT-24-401", "Mercedes-Benz", "S-Class S500", 2024, 4, "Hybrid", TransmissionType.AUTOMATIC, 6200, 25000, isbBlue, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1618843479313-40f8afb4b4d8?auto=format&fit=crop&w=800&q=80", 33.7180, 73.0600);
        Vehicle v13 = saveVehicle(new LuxuryCar(), "LEA-24-402", "BMW", "7 Series 740i", 2024, 4, "Petrol", TransmissionType.AUTOMATIC, 8100, 24000, lhrGulberg, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1555215695-3004980ad54e?auto=format&fit=crop&w=800&q=80", 31.5190, 74.3560);
        Vehicle v14 = saveVehicle(new LuxuryCar(), "KHI-24-403", "Audi", "A8 L Quattro", 2024, 4, "Hybrid", TransmissionType.AUTOMATIC, 7400, 23000, khiClifton, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1606664515524-ed2f786a0bd6?auto=format&fit=crop&w=800&q=80", 24.8150, 67.0320);

        Vehicle v15 = saveVehicle(new Van(), "LEA-23-501", "Toyota", "HiAce Grand Cabin", 2023, 14, "Diesel", TransmissionType.MANUAL, 42000, 11000, lhrAirport, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1570125909232-eb263c188f7e?auto=format&fit=crop&w=800&q=80", 31.5220, 74.4050);
        Vehicle v16 = saveVehicle(new Van(), "KHI-24-502", "Hyundai", "Staria Business", 2024, 9, "Diesel", TransmissionType.AUTOMATIC, 13800, 13500, khiFaisal, VehicleStatus.AVAILABLE,
                "https://images.unsplash.com/photo-1565043666747-69f6646db940?auto=format&fit=crop&w=800&q=80", 24.8620, 67.0710);

        // 4. Seed 2 Completed Rentals + Closed Invoices + Feedback
        seedCompletedRental(sara.getUserId(), v1, lhrGulberg, lhrGulberg, 10, 8, 90, 80, 11500, 12050, 5, "Smooth Alto pickup and fast deposit refund!");
        seedCompletedRental(sara.getUserId(), v9, lhrDha, lhrGulberg, 6, 4, 100, 75, 14000, 14550, 4, "Great Fortuner for family trip, inter-branch drop-off was super convenient.");

        // 5. Seed 1 Active Rental ready for immediate Return-Inspection demo
        Booking activeBooking = new Booking();
        activeBooking.setBookingNumber("DE-ACT-1003");
        activeBooking.setCustomerId(sara.getUserId());
        activeBooking.setVehicleId(v6.getVehicleId());
        activeBooking.setPickupDate(LocalDate.now().minusDays(2));
        activeBooking.setReturnDate(LocalDate.now());
        activeBooking.setPickupBranchId(lhrAirport);
        activeBooking.setReturnBranchId(lhrGulberg);
        activeBooking.setWithDriver(false);
        activeBooking.setRentalCost(v6.calculateRent(2, false));
        activeBooking.setStatus(BookingStatus.ACTIVE);
        activeBooking = bookingRepository.save(activeBooking);

        Rental activeRental = new Rental();
        activeRental.setBookingId(activeBooking.getBookingId());
        activeRental.setActualPickupTime(LocalDateTime.now().minusDays(2));
        activeRental.setPickupOdometer(23600);
        activeRental.setPickupFuelLevel(100);
        activeRental.setStatus(RentalStatus.ACTIVE);
        activeRental = rentalRepository.save(activeRental);

        Inspection activePickup = new Inspection();
        activePickup.setRentalId(activeRental.getRentalId());
        activePickup.setType(InspectionType.PICKUP);
        activePickup.setOdometer(23600);
        activePickup.setFuelLevel(100);
        activePickup.setChecklistJson("{\"exterior\":\"Clean\",\"interior\":\"Clean\",\"tires\":\"Good\"}");
        inspectionRepository.save(activePickup);

        // 6. Seed 1 Confirmed Booking awaiting Pickup Inspection + Driver Assignment
        Booking confirmedBooking = new Booking();
        confirmedBooking.setBookingNumber("DE-CNF-1004");
        confirmedBooking.setCustomerId(sara.getUserId());
        confirmedBooking.setVehicleId(v5.getVehicleId());
        confirmedBooking.setPickupDate(LocalDate.now());
        confirmedBooking.setReturnDate(LocalDate.now().plusDays(3));
        confirmedBooking.setPickupBranchId(lhrGulberg);
        confirmedBooking.setReturnBranchId(lhrGulberg);
        confirmedBooking.setWithDriver(true);
        confirmedBooking.setRentalCost(v5.calculateRent(3, true));
        confirmedBooking.setStatus(BookingStatus.CONFIRMED);
        confirmedBooking = bookingRepository.save(confirmedBooking);

        RentalAgreement pendingAg = new RentalAgreement();
        pendingAg.setBookingId(confirmedBooking.getBookingId());
        pendingAg.setTermsContent("Standard DriveEasy Rentals Terms & Conditions for Corolla Altis 1.6.");
        pendingAg.generateOTP();
        agreementRepository.save(pendingAg);

        DriverAssignment da = new DriverAssignment();
        da.setBookingId(confirmedBooking.getBookingId());
        da.setDriverId(driverAli.getUserId());
        da.setStatus(AssignmentStatus.ASSIGNED);
        driverAssignmentRepository.save(da);

        // 7. Seed Maintenance Alerts (1 Scheduled, 1 Overdue)
        MaintenanceRecord m1 = new MaintenanceRecord();
        m1.setVehicleId(v11.getVehicleId());
        m1.setType("Brake Pad & 30,000 km Major Service");
        m1.setDueDate(LocalDate.now().minusDays(2));
        m1.setDueMileage(29000);
        m1.setStatus(MaintenanceStatus.OVERDUE);
        m1.setNotes("Blocked automatically until brake inspection completes.");
        maintenanceRepository.save(m1);

        MaintenanceRecord m2 = new MaintenanceRecord();
        m2.setVehicleId(v15.getVehicleId());
        m2.setType("Oil & Filter Change");
        m2.setDueDate(LocalDate.now().plusDays(4));
        m2.setDueMileage(45000);
        m2.setStatus(MaintenanceStatus.SCHEDULED);
        m2.setNotes("Scheduled preventative maintenance at Airport workshop.");
        maintenanceRepository.save(m2);

        // 8. Seed 1 Open Complaint
        Complaint complaint = new Complaint();
        complaint.setCustomerId(sara.getUserId());
        complaint.setRentalId(activeRental.getRentalId());
        complaint.setSubject("AC Cooling Issue on Highway");
        complaint.setDescription("The cabin AC took 15 minutes to cool during afternoon drive on M2.");
        complaint.setStatus(ComplaintStatus.OPEN);
        complaintRepository.save(complaint);

        // 9. Seed Welcome & OTP Notifications
        notifier.send(sara.getUserId(), "Digital Rental Agreement OTP",
                "Your 6-digit OTP to digitally sign Booking #" + confirmedBooking.getBookingNumber() + " is: " + pendingAg.getOtpCode(),
                "AGREEMENT_OTP");
        notifier.send(driverAli.getUserId(), "New Chauffeur Assignment",
                "You are assigned to Booking #" + confirmedBooking.getBookingNumber() + " (Corolla Altis 1.6).",
                "DRIVER_ASSIGNED");
        notifier.send(manager.getUserId(), "Overdue Maintenance Alert",
                "Hyundai Tucson (KHI-23-303) is OVERDUE for brake service and blocked from bookings.",
                "MAINTENANCE_ALERT");
    }

    private Vehicle saveVehicle(
            Vehicle v, String reg, String make, String model, int year, int seats, String fuel,
            TransmissionType trans, double mileage, double rate, Long branchId, VehicleStatus status,
            String imageUrl, double lat, double lng
    ) {
        v.setRegistrationNo(reg);
        v.setMake(make);
        v.setModel(model);
        v.setYear(year);
        v.setSeats(seats);
        v.setFuelType(fuel);
        v.setTransmission(trans);
        v.setMileage(mileage);
        v.setRatePerDay(rate);
        v.setBranchId(branchId);
        v.setStatus(status);
        v.setImageUrl(imageUrl);
        Vehicle saved = vehicleRepository.save(v);
        gpsDeviceRepository.save(new GPSDevice(saved.getVehicleId(), lat, lng, status == VehicleStatus.RENTED ? 62.5 : 0.0));
        return saved;
    }

    private void seedCompletedRental(
            Long customerId, Vehicle v, Long pickupBranch, Long returnBranch,
            int daysAgoStart, int daysAgoEnd, double pickupFuel, double returnFuel,
            double odoStart, double odoEnd, int rating, String feedbackComment
    ) {
        Booking b = new Booking();
        b.setBookingNumber("DE-HIST-" + v.getVehicleId());
        b.setCustomerId(customerId);
        b.setVehicleId(v.getVehicleId());
        b.setPickupDate(LocalDate.now().minusDays(daysAgoStart));
        b.setReturnDate(LocalDate.now().minusDays(daysAgoEnd));
        b.setPickupBranchId(pickupBranch);
        b.setReturnBranchId(returnBranch);
        b.setWithDriver(false);
        b.setRentalCost(v.calculateRent(Math.max(1, daysAgoStart - daysAgoEnd), false));
        b.setStatus(BookingStatus.COMPLETED);
        b = bookingRepository.save(b);

        Rental r = new Rental();
        r.setBookingId(b.getBookingId());
        r.setActualPickupTime(LocalDateTime.now().minusDays(daysAgoStart));
        r.setActualReturnTime(LocalDateTime.now().minusDays(daysAgoEnd));
        r.setPickupOdometer(odoStart);
        r.setReturnOdometer(odoEnd);
        r.setPickupFuelLevel(pickupFuel);
        r.setReturnFuelLevel(returnFuel);
        r.setStatus(RentalStatus.CLOSED);
        r = rentalRepository.save(r);

        Invoice inv = new Invoice();
        inv.setRentalId(r.getRentalId());
        inv.setBaseRentalCost(b.getRentalCost());
        inv.setSecurityDepositApplied(b.getSecurityDeposit());
        inv.getCharges().add(new FuelCharge(r.getRentalId(), pickupFuel, returnFuel));
        if (!pickupBranch.equals(returnBranch)) {
            inv.getCharges().add(new InterBranchReturnCharge(r.getRentalId(), pickupBranch, returnBranch));
        }
        inv.calculateGrandTotal();
        invoiceRepository.save(inv);

        Payment p = new Payment();
        p.setBookingId(b.getBookingId());
        p.setAmount(b.getRentalCost() + b.getSecurityDeposit());
        p.setMethod(PaymentMethod.CREDIT_CARD);
        p.setPaymentType(PaymentType.BOOKING_DEPOSIT);
        p.setStatus("PAID");
        p.setReceiptNo("RCP-SEED-" + v.getVehicleId());
        paymentRepository.save(p);

        Feedback fb = new Feedback();
        fb.setRentalId(r.getRentalId());
        fb.setCustomerId(customerId);
        fb.setRating(rating);
        fb.setComment(feedbackComment);
        feedbackRepository.save(fb);
    }
}
