package com.dev.MindTrack.controller;


import com.dev.MindTrack.DTO.request.JournalEntryRequest;
import com.dev.MindTrack.DTO.response.JournalEntryResponse;
import com.dev.MindTrack.service.JournalEntryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class JournalEntryController {

    private final JournalEntryService journalEntryService;

    @GetMapping("/journal-entries")
    public List<JournalEntryResponse> getJournalEntries(Authentication authentication) {
        // Implementation for retrieving journal entries
        return journalEntryService.getJournalEntries(authentication.getName());
    }

    @PostMapping("/journal-entries")
    public JournalEntryResponse createJournalEntry(@Valid @RequestBody JournalEntryRequest journalEntryRequest,
                                                                        Authentication authentication) {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        String userName = authentication.getName();
//        or we can do Directly
        return journalEntryService.createJournalEntry(journalEntryRequest, authentication.getName());
    }

    @GetMapping("/journal-entries/{id}")
    public JournalEntryResponse getJournalEntry(@PathVariable UUID id, Authentication authentication) {

        return journalEntryService.getJournalEntry(
                id,
                authentication.getName()
        );
    }


//    @DeleteMapping("/journal-entries")
//    public String deleteJournalEntry() {
//        // Implementation for deleting a journal entry
//        journalEntryService.deleteJournalEntry();
//        return "Delete journal entry";
//    }

    @DeleteMapping("/journal-entries/{id}")
    public ResponseEntity<Void> deleteJournalEntry(@PathVariable UUID id, Authentication authentication){

        journalEntryService.deleteJournalEntry(id, authentication.getName());

        return ResponseEntity.noContent().build();

    }

}
