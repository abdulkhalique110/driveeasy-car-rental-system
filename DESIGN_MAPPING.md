# Design & Architecture Traceability Mapping (`DESIGN_MAPPING.md`)

This document maps every Object-Oriented Design concept and SOLID refactoring from **Assignments 1–4** directly to the implemented Java packages, interfaces, classes, and methods under `backend/src/main/java/com/driveeasy/crfms/`.

---

## 1. Core OO Principles

| Concept | Implementation in Codebase |
| :--- | :--- |
| **Abstraction** | Abstract superclasses `User` (`module.user.model.User`), `Vehicle` (`module.vehicle.model.Vehicle` with `abstract double calculateRent(int days, boolean withDriver)`), and `Charge` (`module.payment.model.Charge` with `abstract double calculate()`). |
| **Modularity (7 Packages)** | Clean domain separation under `com.driveeasy.crfms.module`: `user`, `vehicle`, `branch`, `booking`, `payment`, `maintenance`, `notification`. |
| **Inheritance (`JOINED`)** | All 3 hierarchies use `@Inheritance(strategy = InheritanceType.JOINED)` in PostgreSQL: `User` -> `{Customer, BranchStaff, Driver, FleetManager, Admin}`; `Vehicle` -> `{Economy, Sedan, SUV, LuxuryCar, Van}`; `Charge` -> `{LateReturnCharge, FuelCharge, DamageCharge, ExtraMileageCharge, TollTaxCharge, InterBranchReturnCharge, DriverAllowanceCharge}`. |
| **Polymorphism** | `Vehicle.calculateRent(days, withDriver)` applies category-specific pricing rules (`Economy` 10% 7-day eco discount, `LuxuryCar` 1.5x multiplier + VIP concierge + protection waiver). `Invoice.calculateGrandTotal()` invokes `charge.calculate()` polymorphically across `List<Charge>`. |
| **High Cohesion & Low Coupling** | Controllers delegate strictly to focused Services/Interfaces; cross-module side effects (notifications, maintenance checks) go through abstractions (`INotifier`, `IMaintenanceScheduling`). |

---

## 2. SOLID Principles Traceability

| Principle | Problem Solved (Assignment 4) | Exact Java Classes & Interfaces |
| :--- | :--- | :--- |
| **SRP (Single Responsibility Principle)** | Split monolithic `RentalAgreement` responsibilities into 5 focused classes. | 1. `module.payment.model.RentalAgreement` (state + `generateOTP()` / `verifyOTP()`)<br>2. `module.payment.service.BillingCalculator` (base rate + deposit calculation)<br>3. `module.payment.service.AgreementPDFGenerator` (OpenPDF contract & invoice export)<br>4. `module.payment.service.AgreementRepository` (Spring Data JPA persistence)<br>5. `module.payment.service.AgreementNotificationService` (OTP & signing alerts via `INotifier`) |
| **OCP (Open/Closed Principle)** | Adding new post-rental surcharge types required modifying `Invoice` `if/else` blocks. | `module.payment.model.Invoice.calculateGrandTotal()` iterates `List<Charge>` calling `charge.calculate()`. New subclasses (`TollTaxCharge`, `InterBranchReturnCharge`, `DriverAllowanceCharge`) work with zero changes to `Invoice`. |
| **LSP (Liskov Substitution Principle)** | `LuxuryCar` cannot be rented self-drive; exposing `rentSelfDrive()` on `Vehicle` broke substitutability. | `module.vehicle.contract.SelfDrivable` & `ChauffeurDriven`. `Economy`, `Sedan`, `SUV`, `Van` implement both; `LuxuryCar` implements **`ChauffeurDriven` only**. `BookingService.createBooking()` enforces `!(vehicle instanceof SelfDrivable)` when `!withDriver`. |
| **ISP (Interface Segregation Principle)** | Replaced monolithic staff/manager interfaces with 6 role-focused contracts. | 1. `ICustomerVerification` -> `CustomerVerificationService` (`BranchStaff`)<br>2. `IVehicleInspection` -> `InspectionService` (`BranchStaff`)<br>3. `IDriverDispatch` -> `DriverDispatchService` (`FleetManager`)<br>4. `ITripExecution` -> `DriverDispatchService` (`Driver`)<br>5. `IMaintenanceScheduling` -> `MaintenanceService` (`FleetManager`)<br>6. `IBranchReporting` -> `ReportService` (`FleetManager` & `Admin`) |
| **DIP (Dependency Inversion Principle)** | High-level booking/agreement services depended directly on concrete SMS/Email classes. | `BookingService` and `AgreementNotificationService` depend solely on `module.notification.contract.INotifier`. `@Primary` `NotificationService` composes `InAppNotifier`, `SMSNotifier`, `EmailNotifier`, and `WhatsAppNotifier`. |
