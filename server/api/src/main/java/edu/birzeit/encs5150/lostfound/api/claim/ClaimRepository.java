package edu.birzeit.encs5150.lostfound.api.claim;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimRepository extends JpaRepository<Claim, Long> {
    List<Claim> findByReportId(Long reportId);

    List<Claim> findByClaimantStudentNumberOrderBySubmittedAtDesc(String studentNumber);

    List<Claim> findAllByOrderBySubmittedAtDesc();
}
