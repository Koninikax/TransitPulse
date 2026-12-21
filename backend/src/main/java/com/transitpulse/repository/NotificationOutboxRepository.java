package com.transitpulse.repository;

import com.transitpulse.domain.NotificationOutbox;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationOutboxRepository extends JpaRepository<NotificationOutbox, UUID> {
    List<NotificationOutbox> findByStatusAndAttemptsLessThan(String status, int attempts);
}
