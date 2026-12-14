package com.soonja.thought_diary.record.dto;

import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.record.entity.ThoughtRecord;

import java.time.LocalDateTime;
import java.util.Set;

public record RecordResponse(
        Long id,
        LocalDateTime recordedAt,
        int moodBefore,
        Set<Emotion> emotions,
        Set<Activity> activities,
        String title,
        String description,
        boolean analyzed,
        String negativeThought,
        Set<CognitiveDistortion> distortions,
        String evidence,
        String alternativeThought,
        Integer moodAfter,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static RecordResponse from(ThoughtRecord record) {
        return new RecordResponse(
                record.getId(),
                record.getRecordedAt(),
                record.getMoodBefore(),
                Set.copyOf(record.getEmotions()),
                Set.copyOf(record.getActivities()),
                record.getTitle(),
                record.getDescription(),
                record.isAnalyzed(),
                record.getNegativeThought(),
                Set.copyOf(record.getDistortions()),
                record.getEvidence(),
                record.getAlternativeThought(),
                record.getMoodAfter(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }
}
