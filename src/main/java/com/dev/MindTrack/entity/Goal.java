package com.dev.MindTrack.entity;


import com.dev.MindTrack.entity.Enums.GoalCategory;
import com.dev.MindTrack.entity.Enums.GoalStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Data
public class Goal {

    @Id
    @GeneratedValue
    private UUID id;

    private String title;

    @Enumerated(EnumType.STRING)
    private GoalCategory category;

    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    private GoalStatus status;

    private Integer progress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}