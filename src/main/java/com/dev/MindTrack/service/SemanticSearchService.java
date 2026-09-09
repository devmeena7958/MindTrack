package com.dev.MindTrack.service;

import com.dev.MindTrack.DTO.response.SemanticSearchResult;
import com.dev.MindTrack.repo.JournalEmbeddingRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
@RequiredArgsConstructor
public class SemanticSearchService {

    private final JournalEmbeddingRepo journalEmbeddingRepo;


    public List<SemanticSearchResult> similarSearch(float[] queryEmbedding, String userName) {

        String array = toVectorString(queryEmbedding);

        return journalEmbeddingRepo.findSimilarJournalIds(array, userName, 5);
    }

    private String toVectorString(float[] embedding) {

        if (embedding == null || embedding.length != 768) {
            throw new IllegalArgumentException(
                    "Embedding must contain exactly 768 dimensions"
            );
        }

        StringBuilder sb = new StringBuilder("[");

        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(embedding[i]);
        }

        sb.append("]");

        return sb.toString();
    }
}
