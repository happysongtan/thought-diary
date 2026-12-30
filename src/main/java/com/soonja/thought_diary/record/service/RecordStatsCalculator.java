package com.soonja.thought_diary.record.service;

import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.option.EmotionCategory;
import com.soonja.thought_diary.record.dto.RecordStatsResponse;
import com.soonja.thought_diary.record.entity.ThoughtRecord;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class RecordStatsCalculator {
    private  static final int TOP_N=5;
    private RecordStatsCalculator(){}

    public static RecordStatsResponse calculate(LocalDate from, LocalDate to, List<ThoughtRecord> records){
        //분석완료 + 작성 후 기분이 있는 기록만
        List <ThoughtRecord> analyzed= records.stream()
                .filter(ThoughtRecord::isAnalyzed)
                .filter(r->r.getMoodAfter()!=null)
                .toList();
        return new RecordStatsResponse(
                from,to,
                records.size(),
                analyzed.size(),
                average(records.stream().mapToInt(ThoughtRecord::getMoodBefore)),
                average(analyzed.stream().mapToInt(ThoughtRecord::getMoodAfter)),
                average(analyzed.stream().mapToInt(r->r.getMoodAfter()-r.getMoodBefore())),
                dailyMoods(records),
                topDistortions(records),
                emotionSummary(records)
        );
    }

    //날짜별 평군 기분(날짜 오름차순)
    private static List<RecordStatsResponse.DailyMood> dailyMoods(List<ThoughtRecord> records){
        Map<LocalDate, List<ThoughtRecord>> byDate=records.stream()
                .collect(Collectors.groupingBy(r->r.getRecordedAt().toLocalDate(),
                        TreeMap::new, Collectors.toList()));
        return byDate.entrySet().stream()
                .map(e-> new RecordStatsResponse.DailyMood(
                        e.getKey(),
                        average(e.getValue().stream().mapToInt(ThoughtRecord::getMoodBefore)),
                        e.getValue().size()))
                .toList();
    }

    //자주 나온 인지 왜곡 TOP 5
    private static List<RecordStatsResponse.DistortionCount> topDistortions(List<ThoughtRecord> records){
        return countAndSort(records.stream().<CognitiveDistortion>flatMap(r-> r.getDistortions().stream()))
                .stream()
                .limit(TOP_N)
                .map(e->new RecordStatsResponse.DistortionCount(
                        e.getKey().name(),e.getKey().getLabel(),e.getValue()))
                .toList();
    }

    //감정 분포
    private static RecordStatsResponse.EmotionSummary emotionSummary(List<ThoughtRecord> records){
        List<Map.Entry<Emotion,Long>> counts= countAndSort(records.stream().<Emotion>flatMap(r->r.getEmotions().stream()));

        long positive= sumByCategory(counts,EmotionCategory.POSITIVE);
        long negative=sumByCategory(counts,EmotionCategory.NEGATIVE);
        List<RecordStatsResponse.EmotionCount>top = counts.stream()
                .limit(TOP_N)
                .map(e->new RecordStatsResponse.EmotionCount(
                        e.getKey().name(),e.getKey().getLabel(),e.getKey().getCategory(),e.getValue()))
                .toList();
        return new RecordStatsResponse.EmotionSummary(positive,negative,top);
    }

    private static long sumByCategory(List<Map.Entry<Emotion,Long>> counts, EmotionCategory category){
        return counts.stream()
                .filter(e->e.getKey().getCategory()==category)
                .mapToLong(Map.Entry::getValue)
                .sum();
    }

    //개수를 세서 많은 순으로 정렬 (개수가 같으면 enum 선언 순서)
    private static <E extends Enum<E>> List<Map.Entry<E,Long>> countAndSort (Stream<E> values){
        return values.collect(Collectors.groupingBy(Function.identity(),Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<E,Long>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .toList();
    }

    //평균 (소수점 첫째 자리 반올림, 데이터 없으면 null)
    public static Double average(IntStream values){
        OptionalDouble avg= values.average();
        return avg.isPresent()? Math.round(avg.getAsDouble()*10)/10.0:null;
    }

}
