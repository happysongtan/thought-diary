package com.soonja.thought_diary.option.dto;

import com.soonja.thought_diary.option.CognitiveDistortion;

public record DistortionOption(String code, String label, String example) {
    public static DistortionOption from (CognitiveDistortion distortion) {
        return new DistortionOption(distortion.name(),distortion.getLabel(),distortion.getExample());
    }
}
