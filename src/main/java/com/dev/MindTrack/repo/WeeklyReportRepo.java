package com.dev.MindTrack.repo;

import com.dev.MindTrack.entity.WeeklyReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface WeeklyReportRepo extends JpaRepository<WeeklyReport, UUID> {

    Optional<WeeklyReport> findByUserIdAndWeekStart(UUID userId, LocalDate weekStart
    );
}
