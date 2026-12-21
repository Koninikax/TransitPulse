package com.transitpulse.repository;

import com.transitpulse.domain.ReportVerification;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportVerificationRepository extends JpaRepository<ReportVerification, UUID> {
    List<ReportVerification> findByIncidentId(UUID incidentId);
    boolean existsByIncidentIdAndReporterId(UUID incidentId, UUID reporterId);
    long countByIncidentIdAndAccurateTrue(UUID incidentId);
    long countByIncidentId(UUID incidentId);
}
