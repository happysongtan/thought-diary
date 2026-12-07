package com.soonja.thought_diary.option;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Activity {
    FAMILY("가족"),
    FRIENDS("친구"),
    RELATIONSHIP("연애"),
    WORK("일"),
    STUDY("공부"),
    SLEEP("잠"),
    EXERCISE("운동"),
    FOOD("음식"),
    REST("휴식"),
    MEDIA("영상 시청"),
    TRAVEL("여행"),
    HOBBY("취미"),
    GAME("게임"),
    SHOPPING("쇼핑");

    private final String label;
}
