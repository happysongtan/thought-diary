package com.soonja.thought_diary.record.dto;

import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.record.entity.ThoughtRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RecordCreateRequestTest {

    private RecordCreateRequest request(Set<Activity> activities, String negativeThought, Integer moodAfter) {
        return new RecordCreateRequest(
                LocalDateTime.now(), 2, Set.of(Emotion.ANXIOUS), activities,
                null, null,                                  // title, description
                negativeThought, null, null, null, moodAfter  // 분석 필드 5개
        );
    }

    @Test
    @DisplayName("분석 필드를 하나도 보내지 않으면 hasAnalysis는 false")
    void hasAnalysis_체크인만() {
        RecordCreateRequest request = request(Set.of(),null,null);

        //then
        assertThat(request.hasAnalysis()).isFalse();

    }

    @Test
    @DisplayName("negativeThought와 moodAfter가 둘 다 있으면 isAnalysisComplete는 true다")
    void isAnalysisComplete_모두있음(){
        RecordCreateRequest request = request(null,"다들 나를 무능하다고 생각할 거야",4);

        //then
        assertThat(request.isAnalysisComplete()).isTrue();

    }


    @Test
    @DisplayName("negativeThought만 있고 moodAfet가 없으면 isAnalysisComplete는 false다 ")
    void isAnalysisComplete_기분없음(){
        RecordCreateRequest request= request(null,"",null);
        assertThat(request.isAnalysisComplete()).isFalse();
    }


    @Test
    @DisplayName("toEntity로 만든 엔티티에 활동이 그대로 들어 있다")
    void toEntitiy_활동포함(){
        RecordCreateRequest request=request(Set.of(Activity.WORK,Activity.FRIENDS),null,null);

        ThoughtRecord record=request.toEntity(null);

        assertThat(record.getActivities()).containsExactlyInAnyOrder(Activity.WORK,Activity.FRIENDS);

    }
}