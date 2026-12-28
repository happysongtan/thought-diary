package com.soonja.thought_diary.record.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public record RecordSearchCondition(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)LocalDate to,
        Boolean analyzed
        ) {
    //from과 to 둘 다 있을 때만 순서 검사
    public boolean isInvalidPeriod() {
        return from != null && to != null && from.isAfter(to);
    }
}
