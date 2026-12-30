package com.soonja.thought_diary.record.service;

import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.record.dto.RecordStatsResponse;
import com.soonja.thought_diary.record.entity.ThoughtRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static com.soonja.thought_diary.record.repository.RecordSpecs.analyzed;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;


class RecordStatsCalculatorTest {
    private static final LocalDate FROM = LocalDate.of(2026,12,1);
    private static final LocalDate TO = LocalDate.of(2026,12,31);

    @Test
    @DisplayName("기록이 없으면 개수는 0, 평군은 null, 목록은 비어 있다")
    void 빈기록(){
        //when
        RecordStatsResponse stats = RecordStatsCalculator.calculate(FROM,TO, List.of());
        //then
        assertThat(stats.totalCount()).isZero();
        assertThat(stats.averageMoodBefore()).isNull();
        assertThat(stats.averageMoodChange()).isNull();
        assertThat(stats.dailyMoods()).isEmpty();
        assertThat(stats.topDistortions()).isEmpty();
    }

    @Test
    @DisplayName("작성 후 기분과 변화량은 분석한 기록만으로 계산한다")
    void 기본평균(){
        //given : 분석 2개(2->4, 3->4), 분석 안 함 1개(1)
        List<ThoughtRecord> records=List.of(
                analyzed(day(1),2,4, Set.of()),
                analyzed(day(2),3,4,Set.of()),
                checkIn(day(3),1,Set.of())
        );
        //when
        RecordStatsResponse stats = RecordStatsCalculator.calculate(FROM,TO, records);
        //then
        assertThat(stats.totalCount()).isEqualTo(3);
        assertThat(stats.analyzedCount()).isEqualTo(2);
        assertThat(stats.averageMoodBefore()).isEqualTo(2.0);  // (2+3+1)/3
        assertThat(stats.averageMoodAfter()).isEqualTo(4.0); // (4+4)/2
        assertThat(stats.averageMoodChange()).isEqualTo(1.5); // (2+1)/2
    }

    @Test
    @DisplayName("날짜별 평균 기분은 날짜 순서대로 나온다")
    void 날짜별추이(){
        //given: 12/2에, 12/1에 1개 (일부러 순서 섞음)
        List<ThoughtRecord> records=List.of(
                checkIn(day(2).withHour(9),2,Set.of()),
                checkIn(day(1),5,Set.of()),
                checkIn(day(2).withHour(20),3,Set.of())

        );
        //when
        RecordStatsResponse stats = RecordStatsCalculator.calculate(FROM,TO, records);
        //then
        assertThat(stats.dailyMoods())
                .extracting(RecordStatsResponse.DailyMood:: date, RecordStatsResponse.DailyMood:: averageMoodBefore,
                        RecordStatsResponse.DailyMood:: count)
                .containsExactly(
                        tuple(LocalDate.of(2026,12,1),5.0,1L),
                        tuple(LocalDate.of(2026,12,2),2.5,2L));
    }

    @Test
    @DisplayName("인지 왜곡은 많이 나온 순으로 최대 5개까지 나온다")
    void 인지왜곡TOP5(){
        //given
        List<ThoughtRecord> records=List.of(
                analyzed(day(1),2,3,Set.of(CognitiveDistortion.MIND_READING,CognitiveDistortion.CATASTROPHIZING)),
                analyzed(day(2),2,3,Set.of(CognitiveDistortion.MIND_READING,CognitiveDistortion.CATASTROPHIZING)),
                analyzed(day(3),2,3,Set.of(CognitiveDistortion.MIND_READING,CognitiveDistortion.LABELING,CognitiveDistortion.SELF_BLAME,
                        CognitiveDistortion.FORTUNE_TELLING,CognitiveDistortion.OVERGENERALIZATION))
        );
        //when
        RecordStatsResponse stats = RecordStatsCalculator.calculate(FROM,TO, records);
        //then
        assertThat(stats.topDistortions()).hasSize(5);
        assertThat(stats.topDistortions().get(0).code()).isEqualTo("MIND_READING");
        assertThat(stats.topDistortions().get(0).count()).isEqualTo(3);
        assertThat(stats.topDistortions().get(1).code()).isEqualTo("CATASTROPHIZING");
    }

    @Test
    @DisplayName("감정을 긍정/부정으로 나눠 센다")
    void 감정분포(){
        //given
        List<ThoughtRecord> records=List.of(
                checkIn(day(1),2,Set.of(Emotion.ANXIOUS,Emotion.SAD)),
                checkIn(day(2),4,Set.of(Emotion.HAPPY,Emotion.ANXIOUS))
        );
        //when
        RecordStatsResponse stats = RecordStatsCalculator.calculate(FROM,TO, records);
        //then
        assertThat(stats.emotionSummary().negativeCount()).isEqualTo(3);  // 불안 2 + 슬픔 1
        assertThat(stats.emotionSummary().positiveCount()).isEqualTo(1);
        assertThat(stats.emotionSummary().topEmotions().get(0).code()).isEqualTo("ANXIOUS");
    }

    private LocalDateTime day(int dayOfMonth){
        return LocalDate.of(2026,12,dayOfMonth).atTime(12,0);
    }


    private ThoughtRecord checkIn(LocalDateTime at, int moodBefore, Set<Emotion> emotions){
        return ThoughtRecord.builder()
                .recordedAt(at).moodBefore(moodBefore).emotions(emotions)
                .build();
    }

    private ThoughtRecord analyzed(LocalDateTime at, int moodBefore, int moodAfter, Set<CognitiveDistortion> distortions){
        return ThoughtRecord.builder()
                .recordedAt(at).moodBefore(moodBefore).emotions(Set.of(Emotion.ANXIOUS))
                .negativeThought("생각").distortions(distortions).moodAfter(moodAfter)
                .build();
    }



}