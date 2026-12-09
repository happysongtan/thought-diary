package com.soonja.thought_diary.record.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;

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
}
