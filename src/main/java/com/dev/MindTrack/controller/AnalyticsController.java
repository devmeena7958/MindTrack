package com.dev.MindTrack.controller;

import com.dev.MindTrack.DTO.response.EmotionTimeline;

import com.dev.MindTrack.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/emotions")
    public ResponseEntity<List<EmotionTimeline>> getEmotions(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.emptyList());
        }
        return ResponseEntity.ok(analyticsService.getEmotions(authentication.getName()));
    }

    @GetMapping("/overview")
    public ResponseEntity<?> getOverview(Authentication authentication) {


        System.out.println(">>> /analytics/overview HIT");
        System.out.println(">>> authentication = " + authentication);

        if (authentication == null || authentication.getName() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not authenticated");
        }


        System.out.println(">>> username = " + authentication.getName());
        System.out.println(">>> authorities = " + authentication.getAuthorities());

        return ResponseEntity.ok(analyticsService.getOverview(authentication.getName()));
    }


}