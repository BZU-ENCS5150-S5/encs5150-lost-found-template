package edu.birzeit.encs5150.lostfound.api.report;

import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    public record NewReport(
            @NotBlank @Size(min = 36, max = 36) String clientId,
            @NotNull Report.Type type,
            @NotBlank @Size(max = 120) String title,
            @Size(max = 2000) String description,
            Long categoryId,
            Long locationId,
            LocalDate itemDate,
            @NotBlank String ownerStudentNumber) {
    }

    public record StatusChange(@NotNull Report.Status status) {
    }

    private final ReportRepository reports;
    private final AdminAuth admin;

    public ReportController(ReportRepository reports, AdminAuth admin) {
        this.reports = reports;
        this.admin = admin;
    }

    /** GET /api/reports?type=FOUND&status=ACTIVE, newest first. Both filters are optional. */
    @GetMapping
    public List<Report> list(@RequestParam(required = false) Report.Type type,
                             @RequestParam(required = false) Report.Status status) {
        return reports.findAllByOrderByCreatedAtDesc().stream()
                .filter(r -> type == null || r.getType() == type)
                .filter(r -> status == null || r.getStatus() == status)
                .toList();
    }

    @GetMapping("/{id}")
    public Report one(@PathVariable Long id) {
        return reports.findById(id).orElseThrow(() -> ApiException.notFound("Report " + id));
    }

    /**
     * 201 Created with the new report, or 200 OK with the existing one when this
     * clientId was already sent. A retry after a timeout never makes a duplicate.
     */
    @PostMapping
    public ResponseEntity<Report> create(@Valid @RequestBody NewReport body) {
        var existing = reports.findByClientId(body.clientId());
        if (existing.isPresent()) {
            return ResponseEntity.ok(existing.get());
        }
        Report saved = reports.save(new Report(body.clientId(), body.type(), body.title(), body.description(),
                body.categoryId(), body.locationId(), body.itemDate(), body.ownerStudentNumber()));
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** Admin only: approve (ACTIVE), reject, or resolve a report. */
    @PutMapping("/{id}/status")
    public Report changeStatus(@PathVariable Long id, @Valid @RequestBody StatusChange body,
                               @RequestHeader(value = "Authorization", required = false) String auth) {
        admin.require(auth);
        Report report = one(id);
        report.setStatus(body.status());
        return reports.save(report);
    }
}
