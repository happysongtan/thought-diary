package com.soonja.thought_diary.record.repository;

import com.soonja.thought_diary.record.entity.ThoughtRecord;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public final class RecordSpecs {
    private RecordSpecs(){
    }
    //내 일기만
    public static Specification<ThoughtRecord> ownedBy(Long userId){
        return (root, query, cb) -> cb.equal(root.get("user").get("id"), userId);
    }
    //from 날짜 00:00 이후
    public static Specification<ThoughtRecord> recordedFrom(LocalDate from){
        return (root, query, cb)
                -> cb.greaterThanOrEqualTo(root.get("recordedAt"),from.atStartOfDay());
    }

    //to 날짜 하루 전체 포함 (다음 날 00:00 미만)
    public static Specification<ThoughtRecord> recordedTo(LocalDate to){
        return (root, query, cb)
                -> cb.lessThan(root.get("recordedAt"),to.plusDays(1).atStartOfDay());
    }

    //분석 여부(엔티티의 isAnalyzed()와 같은 기준: null도 아니고 공백도 아님)
    public static Specification<ThoughtRecord> analyzed(boolean analyzed){
        return (root, query, cb) ->{
            Expression<String> thought = root.get("negativeThought");
            Predicate hasThought=cb.and(cb.isNotNull(thought),cb.notEqual(cb.trim(thought),""));
            return analyzed ? hasThought : cb.not(hasThought);
        };
    }
}
