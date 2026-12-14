package com.soonja.thought_diary.record.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.soonja.thought_diary.record.entity.ThoughtRecord;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import java.util.Optional;

public interface ThoughtRecordRepository extends JpaRepository<ThoughtRecord, Long> {
    //상세 수정 삭제 : 내일기만 찾기 다른 사람 일기면 404
    Optional<ThoughtRecord> findByUserIdAndUserId(Long id, Long userId);

    //목록 : 내 일기를 기록 날짜 최신순으로, 페이지 단위로
    Page<ThoughtRecord> findByUserIdOrderByRecordedAtDesc(Long userId, Pageable pageable);

}
