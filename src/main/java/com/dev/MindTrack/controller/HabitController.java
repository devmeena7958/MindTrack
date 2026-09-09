package com.dev.MindTrack.controller;

import com.dev.MindTrack.DTO.response.HabitResponse;
import com.dev.MindTrack.service.HabitService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/habits")
@RequiredArgsConstructor
public class HabitController {

    private final HabitService habitService;


    @GetMapping
    public ResponseEntity<List<HabitResponse>> getHabits(Authentication authentication) {

        return ResponseEntity.ok(
                habitService.getHabits(authentication.getName())
        );
    }

    @GetMapping("/{habit}")
    public ResponseEntity<HabitResponse> getHabit(@PathVariable String habit, Authentication authentication) {

        return ResponseEntity.ok(
                habitService.getHabitDetails(habit, authentication.getName())
        );
    }
}
