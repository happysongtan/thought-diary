package com.soonja.thought_diary.option.dto;

import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.option.EmotionCategory;

public record EmotionOption(String code, String label, EmotionCategory category) {
    public static EmotionOption from (Emotion emotion) {
        return new EmotionOption(emotion.name(),emotion.getLabel(),emotion.getCategory());
    }
}
