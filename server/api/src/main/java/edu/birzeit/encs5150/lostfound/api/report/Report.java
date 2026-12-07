package edu.birzeit.encs5150.lostfound.api.report;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Report {

    public enum Type { LOST, FOUND }

    public enum Status { PENDING, ACTIVE, REJECTED, RESOLVED, WITHDRAWN }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // A UUID made by the app before the first send. Sending the same report
    // twice (a retry after a timeout) returns the first copy instead of a duplicate.
    @Column(nullable = false, unique = true, length = 36)
    private String clientId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Type type;

    @Column(nullable = false)
    private String title;

    @Column(length = 2000)
    private String description;

    private Long categoryId;
    private Long locationId;
    private LocalDate itemDate;

    // Who made the report: the student number. The server keeps no other personal data.
    @Column(nullable = false)
    private String ownerStudentNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    protected Report() {
    }

    public Report(String clientId, Type type, String title, String description, Long categoryId,
                  Long locationId, LocalDate itemDate, String ownerStudentNumber) {
        this.clientId = clientId;
        this.type = type;
        this.title = title;
        this.description = description;
        this.categoryId = categoryId;
        this.locationId = locationId;
        this.itemDate = itemDate;
        this.ownerStudentNumber = ownerStudentNumber;
    }

    public void setStatus(Status status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getClientId() { return clientId; }
    public Type getType() { return type; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Long getCategoryId() { return categoryId; }
    public Long getLocationId() { return locationId; }
    public LocalDate getItemDate() { return itemDate; }
    public String getOwnerStudentNumber() { return ownerStudentNumber; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
