package com.dev.MindTrack.service;

import com.dev.MindTrack.DTO.response.GoalResponse;
import com.dev.MindTrack.entity.Goal;
import com.dev.MindTrack.repo.GoalRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepo goalRepo ;


    public List<GoalResponse> getGoal(String userName) {

        List<Goal> goals = goalRepo.findByUser_UserName(userName);

        return goals.stream()
                .map(goal -> new GoalResponse(
                        goal.getId(),
                        goal.getTitle(),
                        goal.getCategory(),
                        goal.getDeadline(),
                        goal.getStatus(),
                        goal.getProgress()
                ))
                .toList();
    }

}
