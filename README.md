# DriveEasy Rentals — Car Rental & Fleet Management System (CRFMS)

**Course:** Software Design and Analysis (SDA) — Assignment 05 (Full-Stack Working Prototype)  
**Student:** Abdul Khalique | **Roll No:** 25P-0565 | **Section:** BCS-3A | **Instructor:** Mr. Sameed Ur Rehman  
**Demo Videos (Google Drive):** [Watch System Demo & SOLID Code Walkthrough](https://drive.google.com/drive/folders/1uWtNLbip2lRFciV4ZApfpwlYn-13VCty?usp=sharing)

---

## 1. Tech Stack

- **Backend:** Java 17, Spring Boot 3.3.5, Spring Data JPA, Spring Security (Stateless JWT + BCrypt), OpenPDF, Apache POI
- **Database:** PostgreSQL (`crfms_db`, Hibernate `ddl-auto=update`, automatic startup seeding via `DataSeeder.java`)
- **Frontend:** React 18, Vite, Tailwind CSS, Lucide Icons, Recharts, Axios

---

## 2. Ubuntu Linux Setup Instructions

### Step 1: Create PostgreSQL Database
```bash
sudo systemctl start postgresql
sudo -u postgres psql -c "ALTER USER postgres WITH PASSWORD 'postgres';"
sudo -u postgres createdb crfms_db
```

### Step 2: Start the Spring Boot Backend
```bash
cd backend
mvn clean compile
mvn spring-boot:run
```
The backend starts on `http://localhost:8080` and `DataSeeder.java` automatically seeds 8 branches, 6+ users, 16 vehicles across 5 categories, GPS devices, and sample bookings/rentals/maintenance/complaints.

### Step 3: Start the React Vite Frontend
```bash
cd frontend
npm install
npm run dev
```
Open `http://localhost:5173` in your browser.

---

## 3. Pre-Seeded Demo Credentials (Password: `Pass@123`)

| Username | Role | Purpose / Demo Scenario |
| :--- | :--- | :--- |
| `customer_sara` | `CUSTOMER` | Verified customer (Age 26, Approved CNIC & License) — ready to book immediately |
| `customer_bilal` | `CUSTOMER` | Verified customer (Age 19) — demonstrates **Under-21 Self-Drive Block** vs. Chauffeur-Driven allowance |
| `customer_zara` | `CUSTOMER` | Pending customer — appears in Branch Staff **Verification Queue** |
| `staff_lhr` | `BRANCH_STAFF` | Gulberg Main Hub counter staff — verifies customers, runs Pickup & Return inspections |
| `driver_ali` | `DRIVER` | Chauffeur Muhammad Ali — views assigned trips and updates status (`ASSIGNED` -> `EN_ROUTE` -> `COMPLETED`) |
| `manager` | `FLEET_MANAGER` | National Fleet Manager — analytics, fleet inventory, driver dispatch, maintenance blocking, GPS |
| `admin` | `ADMIN` | System Administrator — branches, users, rates/policies, PDF & Excel (`.xlsx`) report exports |

---

## 4. 5-Minute End-to-End Demo Walkthrough

1. **Under-21 Age Gate & LSP Guard (`customer_bilal`):**
   - Login as `customer_bilal` (Age 19) -> Search Vehicles -> Attempt Self-Drive booking -> Blocked with clear Under-21 error. Switch to Chauffeur-Driven -> Allowed.
   - Select a `LuxuryCar` (e.g., Mercedes-Benz S-Class) -> Self-Drive is disabled by LSP (`LuxuryCar` implements `ChauffeurDriven` only).
2. **Customer Booking & OTP Digital Agreement (`customer_sara`):**
   - Login as `customer_sara` -> Search & Book a vehicle with a different return branch (shows PKR 3,500 inter-branch fee notice) -> Confirm & Pay Deposit.
   - Open **My Bookings** -> **Digital Agreement** -> Read the 6-digit OTP from the Notification Bell (or modal) -> Verify OTP -> Download **Agreement PDF**.
3. **Branch Staff Verification & Return Inspection (`staff_lhr`):**
   - Login as `staff_lhr` -> Approve `customer_zara` in **Verification Queue**.
   - Go to **Pickup & Return** -> Select active rental (`Rental #3`) -> Enter return odometer, fuel %, toll plazas, and optional damage estimate -> Click **Settle & Generate Invoice**.
   - Observe polymorphic `Charge` breakdown (`LateReturnCharge`, `FuelCharge`, `ExtraMileageCharge`, `TollTaxCharge`, `InterBranchReturnCharge`), `15,000 PKR` deposit reconciliation, and **Download Invoice PDF**.
4. **Driver Portal (`driver_ali`) & Fleet Analytics (`manager` / `admin`):**
   - Login as `driver_ali` -> Start trip (`EN_ROUTE`) and complete (`COMPLETED`).
   - Login as `admin` or `manager` -> View Recharts analytics, Maintenance Overdue blocking, GPS Telemetry, and export **PDF / Excel (`.xlsx`)** reports.

---

## 5. Core OOP & SOLID Design Modules

- **Open/Closed Principle (OCP) — Polymorphic Billing:** Abstract `Charge` (`Charge.java`) is extended by `LateReturnCharge`, `FuelCharge`, `ExtraMileageCharge`, `TollTaxCharge`, and `InterBranchReturnCharge`. `Invoice` calculates totals polymorphically via `charge.calculate()` without modifying core billing logic.
- **Liskov Substitution & Interface Segregation (LSP / ISP) — Vehicle Capabilities:** Abstract `Vehicle` (`Vehicle.java`) separates drive modes into `SelfDrivable` and `ChauffeurDriven` interfaces so `LuxuryCar` implements only `ChauffeurDriven`, safely excluding self-drive bookings.
- **Dependency Inversion Principle (DIP) — Decoupled Notifications:** `BookingService` injects the `INotifier` interface via its constructor rather than coupling directly to concrete notification channels.
