package com.dev.MindTrack.service;


import com.dev.MindTrack.entity.JournalEmbeddings;
import com.dev.MindTrack.entity.JournalEntry;
import com.dev.MindTrack.repo.JournalEmbeddingRepo;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;
    private final JournalEmbeddingRepo journalEmbeddingRepo;


    @Transactional
    public float[] createEmbedding(@NotBlank JournalEntry entry) {

        float[] vector = embeddingModel.embed(entry.getContent());

        JournalEmbeddings journalEmbedding = new JournalEmbeddings();

        journalEmbedding.setJournalEntry(entry);
        journalEmbedding.setEmbedding(vector);

        journalEmbeddingRepo.save(journalEmbedding);

        return vector;
    }


    public float[] testEmbedding(String text) {

        return embeddingModel.embed(text);
    }
}