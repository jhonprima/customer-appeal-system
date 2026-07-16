package com.council.appeals.internet.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * internet_db.appeal - the raw appeal exactly as the customer submitted it.
 * This table is the source of truth for NEW appeals. Nothing about staff
 * workflow (status, response, etc.) belongs here - that lives in
 * intranet_db.IntranetAppeal instead.
 */
@Entity
@Table(name = "appeal")
public class InternetAppeal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerName;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, length = 4000)
    private String message;

    @Column(nullable = false)
    private LocalDateTime submittedAt;

    public InternetAppeal() {
    }

    public InternetAppeal(String customerName, String subject, String message, LocalDateTime submittedAt) {
        this.customerName = customerName;
        this.subject = subject;
        this.message = message;
        this.submittedAt = submittedAt;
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
}
