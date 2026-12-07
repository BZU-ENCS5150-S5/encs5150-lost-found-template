package edu.birzeit.encs5150.lostfound.api.report;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
    Optional<Report> findByClientId(String clientId);

    List<Report> findAllByOrderByCreatedAtDesc();
}
