package com.soonja.thought_diary.option;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CognitiveDistortion {

    CATASTROPHIZING("파국화", "이번에 실수하면 다 끝장이야."),
    ALL_OR_NOTHING("흑백논리", "완벽하게 못 하면 안 한 거나 마찬가지야."),
    EMOTIONAL_REASONING("감정적 추론", "이렇게 불안한 걸 보면 뭔가 잘못됐어."),
    MAGNIFYING_NEGATIVE("부정적인 면 과장하기", "실수 하나 때문에 발표를 망쳤어."),
    MINIMIZING_POSITIVE("긍정적인 면 축소하기", "칭찬은 그냥 예의상 한 말이야."),
    DISQUALIFYING_POSITIVE("긍정적인 면 무시하기", "오늘은 잘된 게 하나도 없어."),
    JUMPING_TO_CONCLUSIONS("성급한 결론 내리기", "답장이 늦는 걸 보니 화가 난 거야."),
    FORTUNE_TELLING("미래 예언하기", "면접 봐도 어차피 떨어질 거야."),
    MIND_READING("독심술", "다들 속으로 날 한심하게 보고 있을 거야."),
    SELF_BLAME("자기 비난", "팀 일이 늦어진 건 다 내 탓이야."),
    BLAMING_OTHERS("타인 비난", "일이 꼬인 건 다 저 사람 때문이야."),
    OVERGENERALIZATION("지나친 일반화", "나는 항상 이런 식이야."),
    LABELING("낙인찍기", "나는 무능한 사람이야."),
    SHOULD_STATEMENTS("'~해야 한다'는 생각", "이 정도는 혼자 해냈어야 했어.");

    private final String label;
    private final String example;
}
