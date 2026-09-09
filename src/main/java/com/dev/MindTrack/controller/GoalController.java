package com.dev.MindTrack.controller;


import com.dev.MindTrack.service.GoalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/goals")
public class GoalController {

    private final GoalService goalService;


    @GetMapping
    public ResponseEntity<?> getGoal(Authentication authentication){

        return ResponseEntity.ok(goalService.getGoal(authentication.getName()));

    }



}
