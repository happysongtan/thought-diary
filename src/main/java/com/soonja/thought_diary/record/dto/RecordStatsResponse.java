package com.soonja.thought_diary.record.dto;

import com.soonja.thought_diary.option.EmotionCategory;

import java.time.LocalDate;
import java.util.List;

public record RecordStatsResponse(
        LocalDate from,
        LocalDate to,
        long totalCount,
        long analyzedCount,
        Double averageMoodBefore,
        Double averageMoodAfter,
        Double averageMoodChange,
        List<DailyMood> dailyMoods,
        List<DistortionCount> topDistortions,
        EmotionSummary emotionSummary
) {
    public record DailyMood(LocalDate date, Double averageMoodBefore, long count) {}

    public record DistortionCount(String code, String label, long count) {}

    public record EmotionCount(String code, String label, EmotionCategory category, long count) {}

    public record EmotionSummary(long positiveCount, long negativeCount, List<EmotionCount> topEmotions) {}
}