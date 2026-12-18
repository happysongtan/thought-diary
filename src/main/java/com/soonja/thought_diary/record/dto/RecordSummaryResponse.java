package com.soonja.thought_diary.record.dto;

import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.record.entity.ThoughtRecord;

import java.time.LocalDateTime;
import java.util.Set;

public record RecordSummaryResponse(
        Long id,
        LocalDateTime recordedAt,
        int moodBefore,
        String title,
        Set<Emotion> emotions,
        boolean analyzed

) {
    public static RecordSummaryResponse from(ThoughtRecord record){
        return new RecordSummaryResponse(
                record.getId(),
                record.getRecordedAt(),
                record.getMoodBefore(),
                record.getTitle(),
                Set.copyOf(record.getEmotions()),
                record.isAnalyzed()
        );
    }

}
