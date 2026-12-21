package com.soonja.thought_diary.option.dto;

import com.soonja.thought_diary.option.Activity;

public record ActivityOption(String code, String label) {
    public static ActivityOption from (Activity activity) {
        return new ActivityOption(activity.name(), activity.getLabel());
    }
}
