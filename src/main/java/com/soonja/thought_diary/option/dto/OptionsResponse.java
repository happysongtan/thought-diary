package com.soonja.thought_diary.option.dto;

import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;

import java.util.Arrays;
import java.util.List;

public record OptionsResponse(
        List<EmotionOption> emotions,
        List<ActivityOption> activities,
        List<DistortionOption> distortions
) {
    public static OptionsResponse create(){
        return new OptionsResponse(
                Arrays.stream(Emotion.values()).map(EmotionOption::from).toList(),
                Arrays.stream(Activity.values()).map(ActivityOption::from).toList(),
                Arrays.stream(CognitiveDistortion.values()).map(DistortionOption::from).toList()
        );
    }
}
