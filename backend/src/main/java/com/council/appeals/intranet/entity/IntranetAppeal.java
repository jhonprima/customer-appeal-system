package com.council.appeals.intranet.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * intranet_db.appeal - staff-side workflow record. The id is NOT
 * auto-generated here: SyncJob assigns it the same id as the matching
 * internet_db.appeal row, which is how the two tables are linked
 * (no foreign key across datasources is possible, so this is a
 * plain shared-id convention).
 */
@Entity
@Table(name = "appeal")
public class IntranetAppeal {

    @Id
    private Long id;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, length = 4000)
    private String message;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AppealStatus status;

    @Column(length = 4000)
    private String officerResponse;

    private LocalDateTime respondedAt;

    private LocalDateTime closedAt;

    private String closeReason;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    public IntranetAppeal() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public AppealStatus getStatus() { return status; }
    public void setStatus(AppealStatus status) { this.status = status; }
    public String getOfficerResponse() { return officerResponse; }
    public void setOfficerResponse(String officerResponse) { this.officerResponse = officerResponse; }
    public LocalDateTime getRespondedAt() { return respondedAt; }
    public void setRespondedAt(LocalDateTime respondedAt) { this.respondedAt = respondedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
    public String getCloseReason() { return closeReason; }
    public void setCloseReason(String closeReason) { this.closeReason = closeReason; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
}
