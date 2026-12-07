package com.driveeasy.crfms.module.notification.service;

import com.driveeasy.crfms.exception.BusinessRuleException;
import com.driveeasy.crfms.module.booking.model.Rental;
import com.driveeasy.crfms.module.booking.model.RentalStatus;
import com.driveeasy.crfms.module.booking.repository.RentalRepository;
import com.driveeasy.crfms.module.notification.contract.INotifier;
import com.driveeasy.crfms.module.notification.model.Complaint;
import com.driveeasy.crfms.module.notification.model.ComplaintStatus;
import com.driveeasy.crfms.module.notification.model.Feedback;
import com.driveeasy.crfms.module.notification.repository.ComplaintRepository;
import com.driveeasy.crfms.module.notification.repository.FeedbackRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FeedbackComplaintService {

    private final FeedbackRepository feedbackRepository;
    private final ComplaintRepository complaintRepository;
    private final RentalRepository rentalRepository;
    private final INotifier notifier;

    public FeedbackComplaintService(
            FeedbackRepository feedbackRepository,
            ComplaintRepository complaintRepository,
            RentalRepository rentalRepository,
            INotifier notifier
    ) {
        this.feedbackRepository = feedbackRepository;
        this.complaintRepository = complaintRepository;
        this.rentalRepository = rentalRepository;
        this.notifier = notifier;
    }

    public Feedback submitFeedback(Long customerId, Long rentalId, int rating, String comment) {
        Rental rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new BusinessRuleException("Rental not found", HttpStatus.NOT_FOUND));
        if (rental.getStatus() != RentalStatus.CLOSED) {
            throw new BusinessRuleException("Feedback can only be submitted after the rental is CLOSED.");
        }
        if (rating < 1 || rating > 5) {
            throw new BusinessRuleException("Rating must be between 1 and 5.");
        }

        Feedback feedback = new Feedback();
        feedback.setCustomerId(customerId);
        feedback.setRentalId(rentalId);
        feedback.setRating(rating);
        feedback.setComment(comment);
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public Complaint fileComplaint(Long customerId, Long rentalId, String subject, String description) {
        Complaint complaint = new Complaint();
        complaint.setCustomerId(customerId);
        complaint.setRentalId(rentalId);
        complaint.setSubject(subject);
        complaint.setDescription(description);
        complaint.setStatus(ComplaintStatus.OPEN);
        return complaintRepository.save(complaint);
    }

    public List<Complaint> getComplaintsForCustomer(Long customerId) {
        return complaintRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAllByOrderByCreatedAtDesc();
    }

    public Complaint updateComplaintStatus(Long complaintId, Long staffId, ComplaintStatus status, String resolutionNotes) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new BusinessRuleException("Complaint not found", HttpStatus.NOT_FOUND));
        complaint.setStatus(status);
        complaint.setResolutionNotes(resolutionNotes);
        complaint.setResolvedByStaffId(staffId);
        if (status == ComplaintStatus.RESOLVED) {
            complaint.setResolvedAt(LocalDateTime.now());
        }
        Complaint saved = complaintRepository.save(complaint);

        notifier.send(complaint.getCustomerId(), "Complaint Update: " + status,
                "Your complaint '" + complaint.getSubject() + "' is now " + status +
                        (resolutionNotes != null && !resolutionNotes.isBlank() ? ". Note: " + resolutionNotes : ""),
                "COMPLAINT_UPDATE");

        return saved;
    }
}
