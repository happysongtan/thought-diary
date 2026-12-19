package com.soonja.thought_diary.record.entity;

import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ThoughtRecordTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\n", "\t"})
    @DisplayName("부정적 생각이 없거나 비어있으면 분석 전 상태다")
    void 부정적_생각이_없으면_분석전_상태임(String negativeThought) {
        // given
        ThoughtRecord record = createRecord(negativeThought);

        // when
        boolean analyzed = record.isAnalyzed();

        // then
        assertThat(analyzed).isFalse();
    }

    @Test
    @DisplayName("부정적 생각이 있으면 분석된 상태다")
    void 부정적_생각이_있으면_분석된_상태임() {
        // given
        ThoughtRecord record = createRecord("이번 발표는 완전히 망했어");

        // when
        boolean analyzed = record.isAnalyzed();

        // then
        assertThat(analyzed).isTrue();
    }

    private ThoughtRecord createRecord(String negativeThought) {
        return ThoughtRecord.builder()
                .recordedAt(LocalDateTime.now())
                .moodBefore(3)
                .negativeThought(negativeThought)
                .build();
    }

    @Test
    @DisplayName("update에 null을 넘긴 필드는 기존 값이 유지된다")
    void update_null은_유지(){
        //given
        ThoughtRecord record=fullRecord();
        //when
        record.update(null,null,"새 제목", null,null,null);
        //then
        assertThat(record.getTitle()).isEqualTo("새 제목");
        assertThat(record.getMoodBefore()).isEqualTo(2);
        assertThat(record.getDescription()).isEqualTo("설명");
        assertThat(record.getEmotions()).containsExactly(Emotion.ANXIOUS);
        assertThat(record.getActivities()).containsExactly(Activity.WORK);
    }

    @Test
    @DisplayName("update로 기분을 바꿔도 작성 후 기분(moodAfter)은 바뀌지 않는다")
    void update_moodAfter_유지(){
        //given
        ThoughtRecord record=fullRecord();
        //when
        record.update(null,5,null,null,null,null);
        //then
        assertThat(record.getMoodBefore()).isEqualTo(5);
        assertThat(record.getMoodAfter()).isEqualTo(4);


    }

    @Test
    @DisplayName("update로 감정을 보내면 기존 감정이 교체된다")
    void update_감정교체(){
        //given
        ThoughtRecord record=fullRecord();

        //when
        record.update(null,null,null,null,Set.of(Emotion.HAPPY,Emotion.CALM),null);

        //then
        assertThat(record.getEmotions()).containsExactlyInAnyOrder(Emotion.HAPPY,Emotion.CALM);
    }

    @Test
    @DisplayName("analyze 하면 분석된 상태가 되고 분석 값이 저장된다")
    void analyze_분석됨(){
        //given
        ThoughtRecord record=fullRecord();

        //when
        record.analyze("다 망했어", Set.of(CognitiveDistortion.CATASTROPHIZING),"근거","대안",4);

        //then
        assertThat(record.isAnalyzed()).isTrue();
        assertThat(record.getDistortions()).containsExactly(CognitiveDistortion.CATASTROPHIZING);
        assertThat(record.getMoodAfter()).isEqualTo(4);
    }

    @Test
    @DisplayName("analyze에 인지 왜곡을 null로 넘기면 기존 인지 왜곡이 모두 지워진다")
    void analyze_인지왜곡_null이면_비움(){
        //given
        ThoughtRecord record=fullRecord();

        //when
        record.analyze("새 생각",null,null,null,3);

        //then
        assertThat(record.getDistortions()).isEmpty();
        assertThat(record.getEvidence()).isNull();
    }


    //기록+ 분석이 모두 채워진 일기
    private ThoughtRecord fullRecord(){

        return ThoughtRecord.builder()
                .recordedAt(LocalDateTime.now())
                .moodBefore(2)
                .title("제목")
                .description("설명")
                .emotions(Set.of(Emotion.ANXIOUS))
                .activities(Set.of(Activity.WORK))
                .negativeThought("다들 나를 싫어할 꺼야")
                .distortions(Set.of(CognitiveDistortion.MIND_READING))
                .evidence("근거")
                .alternativeThought("대안")
                .moodAfter(4)
                .build();

    }
}
