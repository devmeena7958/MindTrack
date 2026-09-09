package com.dev.MindTrack.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_weekly_report_user_week",
                        columnNames = {"user_id", "week_start"}
                )
        })
@Data

public class WeeklyReport {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private LocalDate weekStart;

    @Column(columnDefinition = "TEXT")
    private String report;

    @CreationTimestamp
    private Instant createdAt;
}