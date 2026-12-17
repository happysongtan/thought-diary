package com.soonja.thought_diary.record.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.record.entity.ThoughtRecord;
import com.soonja.thought_diary.user.entity.User;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.Set;

public record RecordCreateRequest(
        @NotNull(message="기록 날짜는 필수입니다.")
        @PastOrPresent(message = "미래 시각으로 기록을 할 수 없습니다.")
        LocalDateTime recordedAt,

        @NotNull(message = "오늘 기분은 필수입니다")
        @Min(value = 1,message = "기분은 1 이상이어야 합니다.")
        @Max(value=5,message = "기분은 5 이하여야 합니다.")
        Integer moodBefore,

        @NotEmpty(message="감정을 하나 이상 선택해야 합니다.")
        Set<Emotion> emotions,

        Set<Activity> activities,

        @Size(max = 100,message = "제목은 100자 이하여야 합니다")
        String title,
        @Size(max = 2000, message = "내용은 2,000자 이하여야 합니다.")
        String description,

        // ===== 생각 분석 (선택) =====

        @Size(max = 2000, message = "생각은 2,000자 이하여야 합니다.")
        String negativeThought,

        Set<CognitiveDistortion> distortions,

        @Size(max = 2000, message = "반박 근거는 2,000자 이하여야 합니다.")
        String evidence,

        @Size(max = 2000, message = "다른 관점은 2,000자 이하여야 합니다.")
        String alternativeThought,

        @Min(value = 1, message = "기분은 1 이상이어야 합니다.")
        @Max(value = 5, message = "기분은 5 이하여야 합니다.")
        Integer moodAfter
) {

        //분석 필드를 하나라도 보냈는지 (분석 검증 규칙에 사용)
        public boolean hasAnalysis(){
                return negativeThought !=null
                        || ( distortions != null && !distortions.isEmpty())
                        || evidence !=null
                        || alternativeThought !=null
                        || moodAfter !=null;
        }

        //분석을 했다면 꼭 있어야 하는 값이 다 있는지
        @JsonIgnore
        public boolean isAnalysisComplete(){
                return negativeThought !=null&&moodAfter!=null;
        }

        //DTO -> 엔티티 변환, 회원은 서비스에서 조회해서 넘겨줌
        public ThoughtRecord toEntity(User user){
                return ThoughtRecord.builder()
                        .user(user)
                        .recordedAt(recordedAt)
                        .moodBefore(moodBefore)
                        .emotions(emotions)
                        .activities(activities)
                        .title(title)
                        .description(description)
                        .negativeThought(negativeThought)
                        .distortions(distortions)
                        .evidence(evidence)
                        .alternativeThought(alternativeThought)
                        .moodAfter(moodAfter)
                        .build();
        }




}
