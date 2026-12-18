package com.soonja.thought_diary.record.entity;


import com.soonja.thought_diary.global.entity.BaseTimeEntity;
import com.soonja.thought_diary.option.Activity;
import com.soonja.thought_diary.option.CognitiveDistortion;
import com.soonja.thought_diary.option.Emotion;
import com.soonja.thought_diary.user.entity.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "thought_record",
        indexes = @Index(name = "idx_records_user_recorded", columnList = "user_id,recorded_at")

)
@Getter
@NoArgsConstructor
public class ThoughtRecord extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    @Column(nullable = false)
    private int moodBefore;

    @Column(length = 100)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ElementCollection
    @CollectionTable(name="record_emotions",joinColumns = @JoinColumn(name = "record_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "emotion", length = 30,nullable = false)
    private Set<Emotion> emotions=new HashSet<>();

    @ElementCollection
    @CollectionTable(name="record_activities",joinColumns = @JoinColumn(name = "record_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "activity", length = 30,nullable = false)
    private Set<Activity> activities=new HashSet<>();

    @Column(columnDefinition = "TEXT")
    private String negativeThought;

    @Column(columnDefinition = "TEXT")
    private String evidence;

    @Column(columnDefinition = "TEXT")
    private String alternativeThought;

    @ElementCollection
    @CollectionTable(name = "record_distortions", joinColumns = @JoinColumn(name = "record_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "distortion", length = 30, nullable = false)
    private Set<CognitiveDistortion> distortions = new HashSet<>();

    private Integer moodAfter;
    //기록 부분 수정 : Null이면 기본 값 유지
    public void update(LocalDateTime recordedAt, Integer moodBefore
                       ,String title,String description,
                       Set<Emotion> emotions,Set<Activity>activities
    ){
        if(recordedAt!=null) this.recordedAt=recordedAt;
        if(moodBefore!=null) this.moodBefore=moodBefore;
        if(title!=null) this.title=title;
        if(description!=null) this.description=description;
        if(emotions!=null) replace(this.emotions,emotions);
        if(activities!=null) replace(this.activities,activities);
    }
    //분석 저장/수정: 통쨰로 교체
    public void analyze(String negativeThought,Set<CognitiveDistortion> distortions
                        ,String evidence,String alternativeThought,Integer moodAfter
    ){
        this.negativeThought=negativeThought;
        replace(this.distortions,distortions != null? distortions : Set.of());
        this.evidence=evidence;
        this.alternativeThought=alternativeThought;
        this.moodAfter=moodAfter;
    }
    private static <T> void replace(Set<T> target, Set<T> source){
        target.clear();
        target.addAll(source);
    }


    @Builder
    public ThoughtRecord(User user, LocalDateTime recordedAt, int moodBefore,
                         String title, String description,
                         Set<Emotion> emotions, Set<Activity> activities,
                         String negativeThought,Set<CognitiveDistortion> distortions,
                         String evidence,String alternativeThought,Integer moodAfter) {
        this.user = user;
        this.recordedAt = recordedAt;
        this.moodBefore = moodBefore;
        this.title = title;
        this.description = description;
        this.emotions = emotions!=null?new HashSet<>(emotions):new HashSet<>();
        this.activities = activities!=null?new HashSet<>(activities):new HashSet<>();
        this.negativeThought = negativeThought;
        this.distortions=distortions!=null?new HashSet<>(distortions):new HashSet<>();
        this.evidence = evidence;
        this.alternativeThought = alternativeThought;
        this.moodAfter = moodAfter;
    }
    public boolean isAnalyzed(){
        return negativeThought!=null&&!negativeThought.isBlank();
    }
}
