package com.soonja.thought_diary.record.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.soonja.thought_diary.record.entity.ThoughtRecord;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ThoughtRecordRepository extends JpaRepository<ThoughtRecord, Long>, JpaSpecificationExecutor<ThoughtRecord> {
    //상세 수정 삭제 : 내일기만 찾기 다른 사람 일기면 404
    Optional<ThoughtRecord> findByIdAndUserId(Long id, Long userId);


}
