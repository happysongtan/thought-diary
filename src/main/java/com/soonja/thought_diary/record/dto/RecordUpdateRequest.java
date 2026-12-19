package com.soonja.thought_diary.record.dto;

import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.Emotion;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Set;

public record RecordUpdateRequest(
        @PastOrPresent(message = "미래 시각으로 기록을 할 수 없습니다.")
        LocalDateTime recordedAt,

        @Min(value = 1,message = "기분은 1 이상이어야 합니다.")
        @Max(value = 5,message = "기분은 5 이하여야 합니다.")
        Integer moodBefore,

        @Size(min = 1,message = "감정을 하나 이상 선택해야 합니다.")
        Set<Emotion>emotions,

        Set<Activity>activities,

        @Size(max = 100,message = "제목은 100자 이하여야 합니다.")
        String title,

        @Size(max = 2000,message = "내용은 2,000자 이하여야 합니다.")
        String description

) {
}
