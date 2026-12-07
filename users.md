# DriveEasy Rentals — Pre-Seeded Demo Users

All pre-seeded accounts are created automatically on first startup by `DataSeeder.java` (`backend/src/main/java/com/driveeasy/crfms/config/DataSeeder.java`).

| Full Name | Login ID (`username`) | Password | Role | Notes |
| :--- | :--- | :--- | :--- | :--- |
| Abdul Khalique (Admin)        | `admin`          | `Pass@123` | `ADMIN` | System Administrator (`SUPER_ADMIN`) |
| Tariq Mahmood (Fleet Manager) | `manager`        | `Pass@123` | `FLEET_MANAGER` | National Fleet Logistics Manager |
| Usman Raza (Gulberg Counter)  | `staff_lhr`      | `Pass@123` | `BRANCH_STAFF` | Lahore Gulberg Main Hub (`EMP-LHR-01`) |
| Muhammad Ali                  | `driver_ali`     | `Pass@123` | `DRIVER` | Available chauffeur (`LHR-HTV-9910`, 14 trips) |
| Hamza Siddiqui                | `driver_hamza`   | `Pass@123` | `DRIVER` | Available chauffeur (`KHI-HTV-5520`, 9 trips) |
| Sara Khan                     | `customer_sara`  | `Pass@123` | `CUSTOMER` | Age 26, `APPROVED` — ready for Self-Drive & Chauffeur bookings |
| Bilal Ahmed                   | `customer_bilal` | `Pass@123` | `CUSTOMER` | Age 19, `APPROVED` — blocked from Self-Drive (21+ gate), allowed Chauffeur-Driven |
| Zara Malik                    | `customer_zara`  | `Pass@123` | `CUSTOMER` | Age 24, `PENDING` — appears in Branch Staff Verification Queue |
