package com.transitpulse.repository;

import com.transitpulse.domain.CalendarDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CalendarDateRepository extends JpaRepository<CalendarDate, java.util.UUID> {
    List<CalendarDate> findByServiceId(String serviceId);
    boolean existsByServiceIdAndDateAndExceptionType(String serviceId, int date, String exceptionType);
}
