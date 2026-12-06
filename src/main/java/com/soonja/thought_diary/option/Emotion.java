package com.soonja.thought_diary.option;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Emotion {
    // 부정
    ANXIOUS("불안함", EmotionCategory.NEGATIVE),
    WORRIED("걱정됨", EmotionCategory.NEGATIVE),
    NERVOUS("긴장됨", EmotionCategory.NEGATIVE),
    GUILTY("죄책감", EmotionCategory.NEGATIVE),
    DISAPPOINTED("실망함", EmotionCategory.NEGATIVE),
    ANNOYED("짜증남", EmotionCategory.NEGATIVE),
    DISSATISFIED("불만스러움", EmotionCategory.NEGATIVE),
    SAD("슬픔", EmotionCategory.NEGATIVE),
    ANGRY("화남", EmotionCategory.NEGATIVE),
    LONELY("외로움", EmotionCategory.NEGATIVE),
    ASHAMED("부끄러움", EmotionCategory.NEGATIVE),
    OVERWHELMED("버거움", EmotionCategory.NEGATIVE),
    TIRED("지침", EmotionCategory.NEGATIVE),

    // 긍정
    CALM("차분함", EmotionCategory.POSITIVE),
    PEACEFUL("평온함", EmotionCategory.POSITIVE),
    HAPPY("행복함", EmotionCategory.POSITIVE),
    EXCITED("신남", EmotionCategory.POSITIVE),
    CONTENT("만족스러움", EmotionCategory.POSITIVE),
    CONFIDENT("자신감", EmotionCategory.POSITIVE),
    ACCOMPLISHED("뿌듯함", EmotionCategory.POSITIVE),
    PROUD("자랑스러움", EmotionCategory.POSITIVE),
    GRATEFUL("고마움", EmotionCategory.POSITIVE),
    HOPEFUL("기대됨", EmotionCategory.POSITIVE),
    MOTIVATED("의욕이 생김", EmotionCategory.POSITIVE),
    MOVED("감동받음", EmotionCategory.POSITIVE),
    LOVED("사랑받는 느낌", EmotionCategory.POSITIVE),
    RELIEVED("안심됨", EmotionCategory.POSITIVE);


    private final String label;
    private final EmotionCategory category;
}
