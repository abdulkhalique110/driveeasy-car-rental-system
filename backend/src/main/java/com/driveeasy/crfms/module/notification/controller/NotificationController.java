package com.driveeasy.crfms.module.notification.controller;

import com.driveeasy.crfms.module.notification.contract.IBranchReporting;
import com.driveeasy.crfms.module.notification.model.Complaint;
import com.driveeasy.crfms.module.notification.model.ComplaintStatus;
import com.driveeasy.crfms.module.notification.model.Feedback;
import com.driveeasy.crfms.module.notification.model.Notification;
import com.driveeasy.crfms.module.notification.service.FeedbackComplaintService;
import com.driveeasy.crfms.module.notification.service.NotificationService;
import com.driveeasy.crfms.module.user.model.User;
import com.driveeasy.crfms.module.user.service.UserService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class NotificationController {

    private final NotificationService notificationService;
    private final FeedbackComplaintService feedbackComplaintService;
    private final IBranchReporting reportService;
    private final UserService userService;

    public NotificationController(
            NotificationService notificationService,
            FeedbackComplaintService feedbackComplaintService,
            IBranchReporting reportService,
            UserService userService
    ) {
        this.notificationService = notificationService;
        this.feedbackComplaintService = feedbackComplaintService;
        this.reportService = reportService;
        this.userService = userService;
    }

    // --- Notifications ---
    @GetMapping("/notifications")
    public ResponseEntity<List<Notification>> getMyNotifications(Authentication auth) {
        User user = userService.getByUsername(auth.getName());
        return ResponseEntity.ok(notificationService.getForUser(user.getUserId()));
    }

    @GetMapping("/notifications/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(Authentication auth) {
        User user = userService.getByUsername(auth.getName());
        return ResponseEntity.ok(Map.of("count", notificationService.getUnreadCount(user.getUserId())));
    }

    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<Notification> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    @PostMapping("/notifications/read-all")
    public ResponseEntity<Void> markAllRead(Authentication auth) {
        User user = userService.getByUsername(auth.getName());
        notificationService.markAllAsRead(user.getUserId());
        return ResponseEntity.noContent().build();
    }

    // --- Feedback & Complaints ---
    @PostMapping("/feedback")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Feedback> submitFeedback(@RequestBody Map<String, Object> body, Authentication auth) {
        User user = userService.getByUsername(auth.getName());
        Long rentalId = Long.valueOf(body.get("rentalId").toString());
        int rating = Integer.parseInt(body.get("rating").toString());
        String comment = (String) body.get("comment");
        return ResponseEntity.ok(feedbackComplaintService.submitFeedback(user.getUserId(), rentalId, rating, comment));
    }

    @GetMapping("/feedback")
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackComplaintService.getAllFeedback());
    }

    @PostMapping("/complaints")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Complaint> fileComplaint(@RequestBody Map<String, Object> body, Authentication auth) {
        User user = userService.getByUsername(auth.getName());
        Long rentalId = body.get("rentalId") != null ? Long.valueOf(body.get("rentalId").toString()) : null;
        String subject = (String) body.get("subject");
        String description = (String) body.get("description");
        return ResponseEntity.ok(feedbackComplaintService.fileComplaint(user.getUserId(), rentalId, subject, description));
    }

    @GetMapping("/complaints/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<Complaint>> getMyComplaints(Authentication auth) {
        User user = userService.getByUsername(auth.getName());
        return ResponseEntity.ok(feedbackComplaintService.getComplaintsForCustomer(user.getUserId()));
    }

    @GetMapping("/complaints")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'ADMIN', 'FLEET_MANAGER')")
    public ResponseEntity<List<Complaint>> getAllComplaints() {
        return ResponseEntity.ok(feedbackComplaintService.getAllComplaints());
    }

    @PatchMapping("/complaints/{id}")
    @PreAuthorize("hasAnyRole('BRANCH_STAFF', 'ADMIN')")
    public ResponseEntity<Complaint> updateComplaint(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Authentication auth
    ) {
        User staff = userService.getByUsername(auth.getName());
        ComplaintStatus status = ComplaintStatus.valueOf(body.get("status"));
        return ResponseEntity.ok(feedbackComplaintService.updateComplaintStatus(
                id, staff.getUserId(), status, body.get("resolutionNotes")
        ));
    }

    // --- Analytics & Reports ---
    @GetMapping("/reports/analytics")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> getAnalytics() {
        return ResponseEntity.ok(reportService.getAnalyticsDashboard());
    }

    @GetMapping("/reports/export/pdf")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(defaultValue = "REVENUE") String reportType,
            @RequestParam(required = false) Long branchId
    ) {
        byte[] pdf = reportService.exportReportPdf(reportType, branchId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=driveeasy-" + reportType.toLowerCase() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/reports/export/excel")
    @PreAuthorize("hasAnyRole('FLEET_MANAGER', 'ADMIN')")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(defaultValue = "REVENUE") String reportType,
            @RequestParam(required = false) Long branchId
    ) {
        byte[] xlsx = reportService.exportReportExcel(reportType, branchId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=driveeasy-" + reportType.toLowerCase() + ".xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(xlsx);
    }
}
