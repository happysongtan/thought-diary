package com.soonja.thought_diary.record.service;

import com.soonja.thought_diary.record.dto.RecordStatsResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


class RecordStatusCalculatorTest {
    private static final LocalDate FROM = LocalDate.of(2026,12,1);
    private static final LocalDate TO = LocalDate.of(2026,12,31);

    @Test
    @DisplayName("기록이 없으면 개수는 0, 평군은 null, 목록은 비어 있다")
    void 빈기록(){
        //when
        RecordStatsResponse stats = RecordStatusCalculator.calculate(FROM,TO, List.of());
        //then
        assertThat(stats.totalCount()).isZero();
        assertThat(stats.averageMoodBefore()).isNull();
        assertThat(stats.averageMoodChange()).isNull();
        assertThat(stats.dailyMoods()).isEmpty();
        assertThat(stats.topDistortions()).isEmpty();
    }

}