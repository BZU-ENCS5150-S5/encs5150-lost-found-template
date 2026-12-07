package edu.birzeit.encs5150.lostfound.api.claim;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import edu.birzeit.encs5150.lostfound.api.admin.AdminAuth;
import edu.birzeit.encs5150.lostfound.api.common.ApiException;
import edu.birzeit.encs5150.lostfound.api.report.Report;
import edu.birzeit.encs5150.lostfound.api.report.ReportRepository;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    public record NewClaim(
            @NotNull Long reportId,
            @NotBlank String claimantStudentNumber,
            @NotBlank @Size(max = 1000) String explanation,
            @NotBlank @Size(max = 500) String privateDetail) {
    }

    public record Decision(@NotNull Claim.Status status, @Size(max = 255) String decisionNote) {
    }

    private final ClaimRepository claims;
    private final ReportRepository reports;
    private final AdminAuth admin;

    public ClaimController(ClaimRepository claims, ReportRepository reports, AdminAuth admin) {
        this.claims = claims;
        this.reports = reports;
        this.admin = admin;
    }

    /** GET /api/claims?studentNumber=1220001 lists that student's claims ("My Claims"). */
    @GetMapping
    public List<Claim> mine(@RequestParam String studentNumber) {
        return claims.findByClaimantStudentNumberOrderBySubmittedAtDesc(studentNumber);
    }

    /** Admin only: every claim, newest first. */
    @GetMapping("/all")
    public List<Claim> all(@RequestHeader(value = "Authorization", required = false) String auth) {
        admin.require(auth);
        return claims.findAllByOrderBySubmittedAtDesc();
    }

    @PostMapping
    public ResponseEntity<Claim> create(@Valid @RequestBody NewClaim body) {
        Report report = reports.findById(body.reportId())
                .orElseThrow(() -> ApiException.notFound("Report " + body.reportId()));
        if (report.getType() != Report.Type.FOUND) {
            throw ApiException.badRequest("Only FOUND reports can be claimed");
        }
        if (report.getStatus() != Report.Status.ACTIVE) {
            throw ApiException.conflict("This report is " + report.getStatus() + " and takes no new claims");
        }
        if (report.getOwnerStudentNumber().equals(body.claimantStudentNumber())) {
            throw ApiException.conflict("You cannot claim your own report");
        }
        boolean hasActive = claims.findByReportId(report.getId()).stream()
                .anyMatch(c -> c.getClaimantStudentNumber().equals(body.claimantStudentNumber())
                        && c.getStatus().isActive());
        if (hasActive) {
            throw ApiException.conflict("You already have an active claim on this report");
        }
        Claim saved = claims.save(new Claim(report.getId(), body.claimantStudentNumber(),
                body.explanation(), body.privateDetail()));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Admin only. Approving a claim resolves its report and rejects the other
     * active claims on it, all in one transaction.
     */
    @PutMapping("/{id}/status")
    @Transactional
    public Claim decide(@PathVariable Long id, @Valid @RequestBody Decision body,
                        @RequestHeader(value = "Authorization", required = false) String auth) {
        admin.require(auth);
        Claim claim = claims.findById(id).orElseThrow(() -> ApiException.notFound("Claim " + id));
        claim.decide(body.status(), body.decisionNote());

        if (body.status() == Claim.Status.APPROVED) {
            Report report = reports.findById(claim.getReportId())
                    .orElseThrow(() -> ApiException.notFound("Report " + claim.getReportId()));
            report.setStatus(Report.Status.RESOLVED);
            for (Claim other : claims.findByReportId(report.getId())) {
                if (!other.getId().equals(claim.getId()) && other.getStatus().isActive()) {
                    other.decide(Claim.Status.REJECTED, "Another claim on this item was approved");
                }
            }
        }
        return claim;
    }
}
