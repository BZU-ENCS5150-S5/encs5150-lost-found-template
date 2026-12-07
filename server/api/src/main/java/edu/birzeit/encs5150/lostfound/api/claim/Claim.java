package edu.birzeit.encs5150.lostfound.api.claim;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Claim {

    public enum Status {
        PENDING, UNDER_REVIEW, APPROVED, REJECTED, CLOSED;

        /** A claim in one of these states blocks a second claim by the same student. */
        public boolean isActive() {
            return this == PENDING || this == UNDER_REVIEW;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long reportId;

    @Column(nullable = false)
    private String claimantStudentNumber;

    @Column(nullable = false, length = 1000)
    private String explanation;

    // Proof of ownership. Accepted from the app but never sent back in a response.
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false, length = 500)
    private String privateDetail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    private Instant submittedAt = Instant.now();

    private String decisionNote;

    protected Claim() {
    }

    public Claim(Long reportId, String claimantStudentNumber, String explanation, String privateDetail) {
        this.reportId = reportId;
        this.claimantStudentNumber = claimantStudentNumber;
        this.explanation = explanation;
        this.privateDetail = privateDetail;
    }

    public void decide(Status status, String decisionNote) {
        this.status = status;
        this.decisionNote = decisionNote;
    }

    public Long getId() { return id; }
    public Long getReportId() { return reportId; }
    public String getClaimantStudentNumber() { return claimantStudentNumber; }
    public String getExplanation() { return explanation; }
    public String getPrivateDetail() { return privateDetail; }
    public Status getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
    public String getDecisionNote() { return decisionNote; }
}
