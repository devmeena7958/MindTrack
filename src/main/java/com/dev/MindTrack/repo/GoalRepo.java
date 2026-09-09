package com.dev.MindTrack.repo;
import com.dev.MindTrack.entity.Enums.GoalStatus;
import com.dev.MindTrack.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface GoalRepo extends JpaRepository<Goal, UUID> {


    List<Goal> findByUser_UserName(String userName);


    List<Goal> findByUser_UserNameAndCreatedAtBetween(
            String userName,
            Instant start,
            Instant end
    );


    boolean existsByTitleIgnoreCaseAndUser_UserName(String title, String userName);

    List<Goal> findByUser_UserNameAndStatus(String userName, GoalStatus goalStatus);
}
