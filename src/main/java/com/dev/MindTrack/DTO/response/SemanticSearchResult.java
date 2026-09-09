package com.dev.MindTrack.DTO.response;

import java.util.UUID;

public interface SemanticSearchResult {

    UUID getJournalEntryId();

    String getContent();

    Double getDistance();
}
