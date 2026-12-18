package com.soonja.thought_diary.record.dto;

import com.soonja.thought_diary.option.CognitiveDistortion;
import jakarta.validation.constraints.*;

import java.util.Set;

public record RecordAnalysisRequest(

        @NotBlank(message = "생각은 필수입니다.")
        @Size(max=2000,message = "생각은 2,000자 이하여야 합니다.")
        String negativeThought,

        Set<CognitiveDistortion> distortions,

        @Size(max = 2000, message = "반박 근거는 2,000자 이하여야 합니다.")
        String evidence,

        @Size(max = 2000, message = "다른 관점은 2,000자 이하여야 합니다.")
        String alternativeThought,

        @NotNull(message = "작성 후 기분은 필수입니다.")
        @Min(value = 1,message = "기분은 1 이상이어야 합니다.")
        @Max(value = 5, message = "기분은 5 이하여야 합니다.")
        Integer moodAfter

) {
}
